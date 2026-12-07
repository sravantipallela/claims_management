package com.sravantipallela.claims.repository;

import com.sravantipallela.claims.entity.Claim;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/** Fake sample claims for tests. No real personal data. */
final class TestClaims {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestClaims() {
    }

    static Claim claim(String policyNumber) {
        return claim(policyNumber, new BigDecimal("1500.00"));
    }

    static Claim claim(String policyNumber, BigDecimal claimedAmount) {
        return new Claim(
                "TEST-%06d".formatted(COUNTER.incrementAndGet()),
                policyNumber,
                "Test Claimant",
                LocalDate.of(2026, 11, 1),
                "Rear-ended at a traffic light; bumper damage.",
                claimedAmount);
    }
}
