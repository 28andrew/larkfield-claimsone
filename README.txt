ClaimsOne
=========

Policy and claims administration for Larkfield Mutual Insurance Company.
FNOL, claim setup, reserves, payments, recoveries, and the nightly
Finance extracts. In production since 2004.

  Owner:     Claims Systems (claims-systems@larkfield-mutual.example)
  Database:  Oracle (schema CLAIMSONE)
  App server: Tomcat
  Build:     ant dist   -> dist/claimsone.war, dist/claimsone-extract.jar

Layout
  src/        application code + Hibernate mappings (*.hbm.xml)
  conf/       Spring context, log4j
  web/        JSPs and web.xml
  db/oracle/  schema scripts, run in filename order by the DBA
  lib/        third party jars (not in source control, see lib/README.txt)

Notes
  - Do not edit migrations that have shipped. Add a new V<date>__ script.
  - Money columns are NUMBER(14,2). Use BigDecimal in Java, never double.
  - CLAIMSONE tables are replicated to the analytics warehouse by Fivetran
    (log based). Schema changes need a heads up to the data team.

This repository is a read-only mirror of the internal repo.
