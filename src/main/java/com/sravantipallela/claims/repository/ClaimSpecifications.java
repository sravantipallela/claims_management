package com.sravantipallela.claims.repository;

import com.sravantipallela.claims.entity.Claim;
import com.sravantipallela.claims.entity.ClaimStatus;
import org.springframework.data.jpa.domain.Specification;

/**
 * Optional filters for listing claims. A null value means "no filter" (matches every claim),
 * so callers can always combine all of them: {@code hasStatus(s).and(hasAdjuster(a)).and(hasPolicyNumber(p))}.
 */
public final class ClaimSpecifications {

    private ClaimSpecifications() {
    }

    public static Specification<Claim> hasStatus(ClaimStatus status) {
        return equalOrAny("status", status);
    }

    public static Specification<Claim> hasAdjuster(String adjuster) {
        return equalOrAny("assignedAdjuster", adjuster);
    }

    public static Specification<Claim> hasPolicyNumber(String policyNumber) {
        return equalOrAny("policyNumber", policyNumber);
    }

    private static Specification<Claim> equalOrAny(String attribute, Object value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.equal(root.get(attribute), value);
    }
}
