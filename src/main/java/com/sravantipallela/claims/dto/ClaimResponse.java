package com.sravantipallela.claims.dto;

import com.sravantipallela.claims.entity.Claim;
import com.sravantipallela.claims.entity.ClaimStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/** A claim without its payments and history; used in lists and as part of {@link ClaimDetailResponse}. */
public record ClaimResponse(
        Long id,
        String claimNumber,
        String policyNumber,
        String claimantName,
        String claimantEmail,
        String claimantPhone,
        LocalDate incidentDate,
        String incidentDescription,
        BigDecimal claimedAmount,
        BigDecimal approvedAmount,
        String rejectionReason,
        ClaimStatus status,
        String assignedAdjuster,
        Instant createdAt,
        Instant updatedAt) {

    public static ClaimResponse from(Claim claim) {
        return new ClaimResponse(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getPolicyNumber(),
                claim.getClaimantName(),
                claim.getClaimantEmail(),
                claim.getClaimantPhone(),
                claim.getIncidentDate(),
                claim.getIncidentDescription(),
                claim.getClaimedAmount(),
                claim.getApprovedAmount(),
                claim.getRejectionReason(),
                claim.getStatus(),
                claim.getAssignedAdjuster(),
                claim.getCreatedAt(),
                claim.getUpdatedAt());
    }
}
