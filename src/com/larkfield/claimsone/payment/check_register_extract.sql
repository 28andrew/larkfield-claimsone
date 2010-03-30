-- check_register_extract.sql
-- Nightly check register extract for Finance (GL tie-out, quarterly board pack).
-- Binds: :run_from, :run_to  (PAID_DATE window, inclusive)
-- One row per claim with indemnity paid in the window.
--
-- CLM-2291: recoveries are netted ONCE PER CLAIM. Sum CLAIM_RECOVERY per
-- claim first (rec below), then join. Do not join CLAIM_RECOVERY straight
-- to CLAIM_PAYMENT: a claim with 2 recovery rows doubles its payments.
--
WITH pay AS (
    SELECT p.claim_id,
           COUNT(*)      AS checks_issued,
           SUM(p.amount) AS gross_paid
      FROM claim_payment p
     WHERE p.payment_type = 'indemnity'
       AND p.paid_date BETWEEN :run_from AND :run_to
     GROUP BY p.claim_id
),
rec AS (
    SELECT r.claim_id,
           SUM(r.amount) AS recovered
      FROM claim_recovery r
     GROUP BY r.claim_id
)
SELECT rg.region_name,
       c.claim_number,
       c.line_of_business,
       pay.checks_issued,
       pay.gross_paid,
       NVL(rec.recovered, 0)                  AS recovered,
       pay.gross_paid - NVL(rec.recovered, 0) AS net_paid
  FROM pay
  JOIN claim  c  ON c.claim_id     = pay.claim_id
  JOIN region rg ON rg.region_code = c.region_code
  LEFT JOIN rec  ON rec.claim_id   = pay.claim_id
 ORDER BY rg.region_name, c.claim_number
