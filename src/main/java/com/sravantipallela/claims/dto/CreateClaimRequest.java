package com.sravantipallela.claims.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Body of POST /api/claims: First Notice of Loss (FR-1). */
public record CreateClaimRequest(
        @NotBlank @Size(max = 30) String policyNumber,
        @NotBlank @Size(max = 100) String claimantName,
        @Email @Size(max = 255) String claimantEmail,
        @Size(max = 30) String claimantPhone,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotBlank @Size(max = 5000) String incidentDescription,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal claimedAmount) {
}
