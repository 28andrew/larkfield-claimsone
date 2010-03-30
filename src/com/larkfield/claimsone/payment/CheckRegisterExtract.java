package com.larkfield.claimsone.payment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.apache.log4j.Logger;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.util.FileCopyUtils;

/**
 * Nightly check register extract for Finance.
 * <p>
 * Writes CHKREG_yyyyMMdd.dat (pipe delimited) to the outbound share. Finance
 * loads it into the GL tie-out workbook and it is the source for claim payout
 * figures in the quarterly board pack, so do not change the layout without
 * talking to Finance first (Controller's office).
 * <p>
 * Net paid = gross indemnity - recoveries, with recoveries summed once per
 * claim. See check_register_extract.sql (CLM-2291).
 * <p>
 * Run: java -jar claimsone-extract.jar [yyyyMMdd from] [yyyyMMdd to]
 * Defaults to yesterday. Control-M job CLM_CHKREG_NIGHTLY, 02:30.
 *
 * @author dkowalczyk
 */
public class CheckRegisterExtract {

    private static final Logger log = Logger.getLogger(CheckRegisterExtract.class);

    private static final String SQL_RESOURCE = "com/larkfield/claimsone/payment/check_register_extract.sql";
    private static final String DELIM = "|";

    private NamedParameterJdbcTemplate jdbc;
    private String outputDir;

    public void setDataSource(DataSource dataSource) {
        this.jdbc = new NamedParameterJdbcTemplate(dataSource);
    }

    public void setOutputDir(String outputDir) {
        this.outputDir = outputDir;
    }

    public File run(Date from, Date to) throws IOException {
        String sql = loadSql();
        SimpleDateFormat stamp = new SimpleDateFormat("yyyyMMdd");
        File out = new File(outputDir, "CHKREG_" + stamp.format(to) + ".dat");
        File tmp = new File(outputDir, out.getName() + ".tmp");

        Map params = new HashMap();
        params.put("run_from", from);
        params.put("run_to", to);

        final BufferedWriter w = new BufferedWriter(new FileWriter(tmp));
        final int[] rows = new int[1];
        final BigDecimal[] total = new BigDecimal[] { BigDecimal.ZERO };
        try {
            w.write("H" + DELIM + "CLAIMSONE" + DELIM + stamp.format(from) + DELIM + stamp.format(to));
            w.newLine();
            jdbc.query(sql, params, new RowCallbackHandler() {
                public void processRow(ResultSet rs) throws SQLException {
                    BigDecimal amount = rs.getBigDecimal("net_paid");
                    try {
                        w.write("D" + DELIM + rs.getString("region_name")
                                + DELIM + rs.getString("claim_number")
                                + DELIM + rs.getString("line_of_business")
                                + DELIM + rs.getInt("checks_issued")
                                + DELIM + rs.getBigDecimal("gross_paid").toPlainString()
                                + DELIM + rs.getBigDecimal("recovered").toPlainString()
                                + DELIM + amount.toPlainString());
                        w.newLine();
                    } catch (IOException e) {
                        throw new RuntimeException("write failed", e);
                    }
                    rows[0]++;
                    total[0] = total[0].add(amount);
                }
            });
            // trailer: row count + control total, Finance checks this
            w.write("T" + DELIM + rows[0] + DELIM + total[0].toPlainString());
            w.newLine();
        } finally {
            w.close();
        }
        if (!tmp.renameTo(out)) {
            throw new IOException("could not rename " + tmp + " to " + out);
        }
        log.info("check register: " + rows[0] + " claims, control total " + total[0] + " -> " + out);
        return out;
    }

    private String loadSql() throws IOException {
        InputStream in = getClass().getClassLoader().getResourceAsStream(SQL_RESOURCE);
        if (in == null) {
            throw new IOException("missing " + SQL_RESOURCE);
        }
        return new String(FileCopyUtils.copyToByteArray(in), "ISO-8859-1");
    }

    public static void main(String[] args) throws Exception {
        SimpleDateFormat f = new SimpleDateFormat("yyyyMMdd");
        Date from, to;
        if (args.length == 2) {
            from = f.parse(args[0]);
            to = f.parse(args[1]);
        } else {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DATE, -1);
            from = to = f.parse(f.format(c.getTime()));
        }
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("applicationContext.xml");
        try {
            CheckRegisterExtract job = (CheckRegisterExtract) ctx.getBean("checkRegisterExtract");
            job.run(from, to);
        } finally {
            ctx.close();
        }
    }
}
