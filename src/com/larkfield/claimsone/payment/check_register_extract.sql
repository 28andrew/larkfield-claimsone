-- check_register_extract.sql
-- Nightly check register extract for Finance (GL tie-out, quarterly board pack).
-- Binds: :run_from, :run_to  (PAID_DATE window, inclusive)
-- One row per claim with indemnity paid in the window.
--
WITH pay AS (
    SELECT p.claim_id,
           COUNT(*)      AS checks_issued,
           SUM(p.amount) AS gross_paid
      FROM claim_payment p
     WHERE p.payment_type = 'indemnity'
       AND p.paid_date BETWEEN :run_from AND :run_to
     GROUP BY p.claim_id
)
SELECT rg.region_name,
       c.claim_number,
       c.line_of_business,
       pay.checks_issued,
       pay.gross_paid
  FROM pay
  JOIN claim  c  ON c.claim_id     = pay.claim_id
  JOIN region rg ON rg.region_code = c.region_code
 ORDER BY rg.region_name, c.claim_number
