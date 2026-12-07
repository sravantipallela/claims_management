package com.sravantipallela.claims.service;

import static com.sravantipallela.claims.repository.ClaimSpecifications.hasAdjuster;
import static com.sravantipallela.claims.repository.ClaimSpecifications.hasPolicyNumber;
import static com.sravantipallela.claims.repository.ClaimSpecifications.hasStatus;

import com.sravantipallela.claims.dto.ClaimDetailResponse;
import com.sravantipallela.claims.dto.ClaimDetailResponse.HistoryItem;
import com.sravantipallela.claims.dto.ClaimDetailResponse.PaymentItem;
import com.sravantipallela.claims.dto.ClaimResponse;
import com.sravantipallela.claims.dto.CreateClaimRequest;
import com.sravantipallela.claims.dto.PageResponse;
import com.sravantipallela.claims.entity.Claim;
import com.sravantipallela.claims.entity.ClaimHistory;
import com.sravantipallela.claims.entity.ClaimStatus;
import com.sravantipallela.claims.entity.HistoryEventType;
import com.sravantipallela.claims.exception.ClaimNotFoundException;
import com.sravantipallela.claims.repository.ClaimHistoryRepository;
import com.sravantipallela.claims.repository.ClaimRepository;
import com.sravantipallela.claims.repository.PaymentRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClaimService {

    static final String CLAIM_NUMBER_FORMAT = "CLM-%06d";

    private final ClaimRepository claims;
    private final PaymentRepository payments;
    private final ClaimHistoryRepository history;

    public ClaimService(ClaimRepository claims, PaymentRepository payments, ClaimHistoryRepository history) {
        this.claims = claims;
        this.payments = payments;
        this.history = history;
    }

    /** FR-1: register a new claim. It starts in FNOL, and a CLAIM_CREATED history row is written in the same transaction. */
    @Transactional
    public ClaimResponse register(CreateClaimRequest request) {
        String claimNumber = CLAIM_NUMBER_FORMAT.formatted(claims.nextClaimNumberValue());

        Claim claim = new Claim(
                claimNumber,
                request.policyNumber().trim(),
                request.claimantName().trim(),
                request.incidentDate(),
                request.incidentDescription().trim(),
                request.claimedAmount());
        claim.setClaimantEmail(blankToNull(request.claimantEmail()));
        claim.setClaimantPhone(blankToNull(request.claimantPhone()));

        Claim saved = claims.save(claim);
        history.save(new ClaimHistory(saved, HistoryEventType.CLAIM_CREATED, null, ClaimStatus.FNOL.name(), null));
        return ClaimResponse.from(saved);
    }

    /** FR-2: one claim with its payments and history. */
    @Transactional(readOnly = true)
    public ClaimDetailResponse getById(Long id) {
        Claim claim = claims.findById(id).orElseThrow(() -> new ClaimNotFoundException(id));
        return new ClaimDetailResponse(
                ClaimResponse.from(claim),
                payments.totalPaidForClaim(id),
                payments.findByClaimIdOrderByPaymentDateAscIdAsc(id).stream().map(PaymentItem::from).toList(),
                history.findByClaimIdOrderByCreatedAtAscIdAsc(id).stream().map(HistoryItem::from).toList());
    }

    /** FR-2: list claims; every filter is optional. */
    @Transactional(readOnly = true)
    public PageResponse<ClaimResponse> list(ClaimStatus status, String adjuster, String policyNumber, Pageable pageable) {
        var spec = hasStatus(status).and(hasAdjuster(blankToNull(adjuster))).and(hasPolicyNumber(blankToNull(policyNumber)));
        return PageResponse.from(claims.findAll(spec, pageable), ClaimResponse::from);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
