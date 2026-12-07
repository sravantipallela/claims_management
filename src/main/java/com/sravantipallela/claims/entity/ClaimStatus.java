package com.sravantipallela.claims.entity;

/** Where a claim is in its lifecycle: FNOL → INVESTIGATION → APPROVED | REJECTED, then APPROVED → SETTLED. */
public enum ClaimStatus {
    FNOL,
    INVESTIGATION,
    APPROVED,
    REJECTED,
    SETTLED;

    /** Final statuses can't change and the claim can't be edited. */
    public boolean isFinal() {
        return this == REJECTED || this == SETTLED;
    }
}
