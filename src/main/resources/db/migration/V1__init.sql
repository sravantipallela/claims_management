-- V1: core schema for claims, payments and claim history.
-- Never edit this file once merged; add V2__... for changes.

-- Claim numbers look like CLM-000001; the sequence supplies the number part.
CREATE SEQUENCE claim_number_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE claims (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_number         VARCHAR(20)    NOT NULL UNIQUE,
    policy_number        VARCHAR(30)    NOT NULL,
    claimant_name        VARCHAR(100)   NOT NULL,
    claimant_email       VARCHAR(255),
    claimant_phone       VARCHAR(30),
    incident_date        DATE           NOT NULL,
    incident_description TEXT           NOT NULL,
    claimed_amount       NUMERIC(12, 2) NOT NULL,
    approved_amount      NUMERIC(12, 2),
    rejection_reason     TEXT,
    status               VARCHAR(20)    NOT NULL,
    assigned_adjuster    VARCHAR(100),
    version              BIGINT         NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ    NOT NULL,
    updated_at           TIMESTAMPTZ    NOT NULL,

    CONSTRAINT chk_claims_status
        CHECK (status IN ('FNOL', 'INVESTIGATION', 'APPROVED', 'REJECTED', 'SETTLED')),
    CONSTRAINT chk_claims_claimed_amount_positive
        CHECK (claimed_amount > 0),
    CONSTRAINT chk_claims_approved_amount_range
        CHECK (approved_amount IS NULL OR (approved_amount >= 0 AND approved_amount <= claimed_amount))
);

CREATE INDEX idx_claims_status            ON claims (status);
CREATE INDEX idx_claims_assigned_adjuster ON claims (assigned_adjuster);
CREATE INDEX idx_claims_policy_number     ON claims (policy_number);

CREATE TABLE payments (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_id       BIGINT         NOT NULL REFERENCES claims (id),
    amount         NUMERIC(12, 2) NOT NULL,
    payment_date   DATE           NOT NULL,
    payment_method VARCHAR(20)    NOT NULL,
    reference      VARCHAR(100),
    created_at     TIMESTAMPTZ    NOT NULL,

    CONSTRAINT chk_payments_amount_positive
        CHECK (amount > 0),
    CONSTRAINT chk_payments_method
        CHECK (payment_method IN ('BANK_TRANSFER', 'CHECK', 'CARD'))
);

CREATE INDEX idx_payments_claim_id ON payments (claim_id);

CREATE TABLE claim_history (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    claim_id   BIGINT       NOT NULL REFERENCES claims (id),
    event_type VARCHAR(30)  NOT NULL,
    old_value  VARCHAR(100),
    new_value  VARCHAR(100),
    notes      TEXT,
    created_at TIMESTAMPTZ  NOT NULL,

    CONSTRAINT chk_claim_history_event_type
        CHECK (event_type IN ('CLAIM_CREATED', 'DETAILS_UPDATED', 'ADJUSTER_ASSIGNED',
                              'STATUS_CHANGED', 'PAYMENT_RECORDED'))
);

CREATE INDEX idx_claim_history_claim_id_created_at ON claim_history (claim_id, created_at);
