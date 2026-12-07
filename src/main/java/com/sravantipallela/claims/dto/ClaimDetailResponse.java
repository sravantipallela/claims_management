package com.sravantipallela.claims.dto;

import com.sravantipallela.claims.entity.ClaimHistory;
import com.sravantipallela.claims.entity.HistoryEventType;
import com.sravantipallela.claims.entity.Payment;
import com.sravantipallela.claims.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** GET /api/claims/{id}: the claim with its payments and history, oldest first (FR-2). */
public record ClaimDetailResponse(
        ClaimResponse claim,
        BigDecimal totalPaid,
        List<PaymentItem> payments,
        List<HistoryItem> history) {

    public record PaymentItem(Long id, BigDecimal amount, LocalDate paymentDate,
                              PaymentMethod paymentMethod, String reference, Instant createdAt) {

        public static PaymentItem from(Payment p) {
            return new PaymentItem(p.getId(), p.getAmount(), p.getPaymentDate(),
                    p.getPaymentMethod(), p.getReference(), p.getCreatedAt());
        }
    }

    public record HistoryItem(Long id, HistoryEventType eventType, String oldValue,
                              String newValue, String notes, Instant createdAt) {

        public static HistoryItem from(ClaimHistory h) {
            return new HistoryItem(h.getId(), h.getEventType(), h.getOldValue(),
                    h.getNewValue(), h.getNotes(), h.getCreatedAt());
        }
    }
}
