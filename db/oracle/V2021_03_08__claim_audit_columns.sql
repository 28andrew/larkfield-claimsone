-- CLM-4012 audit columns for Fivetran (log based replication to Snowflake)
-- pnatarajan 03/2021. DBA ran supplemental logging in PROD 03/06.

ALTER TABLE claim ADD (
    created_at  TIMESTAMP DEFAULT SYSTIMESTAMP,
    updated_at  TIMESTAMP DEFAULT SYSTIMESTAMP
);

CREATE OR REPLACE TRIGGER trg_claim_audit
BEFORE INSERT OR UPDATE ON claim
FOR EACH ROW
BEGIN
    IF INSERTING THEN
        :NEW.created_at := SYSTIMESTAMP;
    END IF;
    :NEW.updated_at := SYSTIMESTAMP;
END;
/

ALTER TABLE claim ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;
ALTER TABLE claim_payment ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;
ALTER TABLE claim_recovery ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;
ALTER TABLE claimant ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;
ALTER TABLE policy ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;
ALTER TABLE policyholder ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;
ALTER TABLE region ADD SUPPLEMENTAL LOG DATA (ALL) COLUMNS;

GRANT SELECT ON claim TO fivetran_ro;
GRANT SELECT ON claim_payment TO fivetran_ro;
GRANT SELECT ON claim_recovery TO fivetran_ro;
GRANT SELECT ON claimant TO fivetran_ro;
GRANT SELECT ON policy TO fivetran_ro;
GRANT SELECT ON policyholder TO fivetran_ro;
GRANT SELECT ON region TO fivetran_ro;
