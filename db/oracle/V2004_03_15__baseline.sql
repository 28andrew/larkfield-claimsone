-- ClaimsOne 1.0 baseline schema
-- Run as CLAIMSONE. Tablespaces per DBA standard (CLM_DATA / CLM_IDX).
-- dkowalczyk 03/2004

CREATE TABLE region (
    region_code   VARCHAR2(4)   NOT NULL,
    region_name   VARCHAR2(40)  NOT NULL,
    CONSTRAINT pk_region PRIMARY KEY (region_code)
) TABLESPACE clm_data;

INSERT INTO region VALUES ('NE', 'Northeast');
INSERT INTO region VALUES ('SE', 'Southeast');
INSERT INTO region VALUES ('MW', 'Midwest');
INSERT INTO region VALUES ('SW', 'Southwest');
INSERT INTO region VALUES ('W',  'West');

CREATE TABLE policyholder (
    policyholder_id  NUMBER(12)    NOT NULL,
    full_name        VARCHAR2(120) NOT NULL,
    mailing_state    CHAR(2),
    mailing_zip      VARCHAR2(10),
    member_since     DATE,
    CONSTRAINT pk_policyholder PRIMARY KEY (policyholder_id)
) TABLESPACE clm_data;

CREATE TABLE policy (
    policy_id        NUMBER(12)    NOT NULL,
    policy_number    VARCHAR2(20)  NOT NULL,
    policyholder_id  NUMBER(12)    NOT NULL,
    region_code      VARCHAR2(4)   NOT NULL,
    line_of_business VARCHAR2(30)  NOT NULL,
    effective_date   DATE          NOT NULL,
    expiration_date  DATE          NOT NULL,
    written_premium  NUMBER(14,2),
    CONSTRAINT pk_policy PRIMARY KEY (policy_id),
    CONSTRAINT uk_policy_number UNIQUE (policy_number),
    CONSTRAINT fk_policy_holder FOREIGN KEY (policyholder_id) REFERENCES policyholder (policyholder_id),
    CONSTRAINT fk_policy_region FOREIGN KEY (region_code) REFERENCES region (region_code)
) TABLESPACE clm_data;

CREATE TABLE claim (
    claim_id         NUMBER(12)    NOT NULL,
    claim_number     VARCHAR2(20)  NOT NULL,
    policy_id        NUMBER(12)    NOT NULL,
    region_code      VARCHAR2(4)   NOT NULL,
    line_of_business VARCHAR2(30),
    loss_date        DATE,
    reported_date    DATE,
    cause_of_loss    VARCHAR2(60),
    claim_status     VARCHAR2(12)  DEFAULT 'OPEN' NOT NULL,
    closed_date      DATE,
    CONSTRAINT pk_claim PRIMARY KEY (claim_id),
    CONSTRAINT uk_claim_number UNIQUE (claim_number),
    CONSTRAINT fk_claim_policy FOREIGN KEY (policy_id) REFERENCES policy (policy_id),
    CONSTRAINT fk_claim_region FOREIGN KEY (region_code) REFERENCES region (region_code),
    CONSTRAINT ck_claim_status CHECK (claim_status IN ('OPEN','CLOSED','REOPENED','VOID'))
) TABLESPACE clm_data;

CREATE INDEX ix_claim_policy ON claim (policy_id) TABLESPACE clm_idx;

CREATE TABLE claimant (
    claimant_id      NUMBER(12)    NOT NULL,
    claim_id         NUMBER(12)    NOT NULL,
    full_name        VARCHAR2(120) NOT NULL,
    claimant_role    VARCHAR2(20),
    CONSTRAINT pk_claimant PRIMARY KEY (claimant_id),
    CONSTRAINT fk_claimant_claim FOREIGN KEY (claim_id) REFERENCES claim (claim_id)
) TABLESPACE clm_data;

CREATE TABLE claim_payment (
    payment_id       NUMBER(12)    NOT NULL,
    claim_id         NUMBER(12)    NOT NULL,
    paid_date        DATE          NOT NULL,
    amount           NUMBER(14,2)  NOT NULL,
    payment_type     VARCHAR2(10)  NOT NULL,
    CONSTRAINT pk_claim_payment PRIMARY KEY (payment_id),
    CONSTRAINT fk_clmpay_claim FOREIGN KEY (claim_id) REFERENCES claim (claim_id),
    CONSTRAINT ck_clmpay_type CHECK (payment_type IN ('indemnity','expense'))
) TABLESPACE clm_data;

CREATE INDEX ix_clmpay_claim ON claim_payment (claim_id) TABLESPACE clm_idx;
CREATE INDEX ix_clmpay_paid ON claim_payment (paid_date) TABLESPACE clm_idx;

CREATE SEQUENCE seq_policyholder START WITH 1000 CACHE 20;
CREATE SEQUENCE seq_policy START WITH 1000 CACHE 20;
CREATE SEQUENCE seq_claim START WITH 1000 CACHE 20;
CREATE SEQUENCE seq_claimant START WITH 1000 CACHE 20;
CREATE SEQUENCE seq_claim_payment START WITH 1000 CACHE 50;
