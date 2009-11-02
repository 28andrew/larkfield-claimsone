-- CLM-2210 subrogation and salvage recoveries
-- One recovery per claim per type (subro / salvage).

CREATE TABLE claim_recovery (
    recovery_id      NUMBER(12)    NOT NULL,
    claim_id         NUMBER(12)    NOT NULL,
    recovery_date    DATE          NOT NULL,
    amount           NUMBER(14,2)  NOT NULL,
    recovery_type    VARCHAR2(20)  NOT NULL,
    CONSTRAINT pk_claim_recovery PRIMARY KEY (recovery_id),
    CONSTRAINT fk_clmrec_claim FOREIGN KEY (claim_id) REFERENCES claim (claim_id),
    CONSTRAINT ck_clmrec_type CHECK (recovery_type IN ('Subrogation','Salvage')),
    CONSTRAINT uk_clmrec_claim_type UNIQUE (claim_id, recovery_type) USING INDEX TABLESPACE clm_idx
) TABLESPACE clm_data;

CREATE SEQUENCE seq_claim_recovery START WITH 1000 CACHE 20;

GRANT SELECT ON claim_recovery TO claimsone_ro;
