package com.sravantipallela.claims.entity;

/** What kind of change a {@link ClaimHistory} row records. */
public enum HistoryEventType {
    CLAIM_CREATED,
    DETAILS_UPDATED,
    ADJUSTER_ASSIGNED,
    STATUS_CHANGED,
    PAYMENT_RECORDED
}
