-- CLM-3018 recovery source + recovered amount
-- rvenkataraman 05/2014

ALTER TABLE claim_recovery ADD (
    recovery_source   VARCHAR2(30),
    recovered_amount  NUMBER(14,2)
);

UPDATE claim_recovery
   SET recovery_source  = CASE WHEN recovery_type = 'Salvage' THEN 'salvage_auction' ELSE 'in_house' END,
       recovered_amount = amount;
COMMIT;

ALTER TABLE claim_recovery MODIFY (recovery_source NOT NULL);

ALTER TABLE claim_recovery ADD CONSTRAINT ck_clmrec_source
    CHECK (recovery_source IN ('in_house','salvage_auction'));
