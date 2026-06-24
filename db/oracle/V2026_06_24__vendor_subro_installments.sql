-- CLM-4471 vendor subrogation installments (Brightline Recovery Partners)
-- ghalvorsen 06/2026
--
-- Brightline remits per installment. We post one CLAIM_RECOVERY row per
-- remittance, RECOVERY_SOURCE = 'vendor_installment', same CLAIM_ID.
-- So a claim can have N recovery rows from now on.
--
-- Drops the one row per claim per type key. In-house subro is still one row
-- per claim/type, checked in RecoveryPostingService.
--
-- !! Anything that joins CLAIM_RECOVERY to CLAIM_PAYMENT must SUM recoveries
-- per claim first. Check register is fine (CLM-2291). Data team notified.

ALTER TABLE claim_recovery DROP CONSTRAINT uk_clmrec_claim_type DROP INDEX;

-- FK lookups used the unique index, keep an index on claim_id
CREATE INDEX ix_clmrec_claim ON claim_recovery (claim_id) TABLESPACE clm_idx;

ALTER TABLE claim_recovery DROP CONSTRAINT ck_clmrec_source;
ALTER TABLE claim_recovery ADD CONSTRAINT ck_clmrec_source
    CHECK (recovery_source IN ('in_house','vendor_installment','salvage_auction'));
