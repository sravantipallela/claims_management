package com.sravantipallela.claims.repository;

import static com.sravantipallela.claims.repository.TestClaims.claim;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sravantipallela.claims.entity.Claim;
import com.sravantipallela.claims.entity.ClaimHistory;
import com.sravantipallela.claims.entity.HistoryEventType;
import com.sravantipallela.claims.entity.Payment;
import com.sravantipallela.claims.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PaymentAndHistoryRepositoryTest {

    @Autowired
    private ClaimRepository claims;

    @Autowired
    private PaymentRepository payments;

    @Autowired
    private ClaimHistoryRepository history;

    @Test
    void totalPaidIsZeroWithoutPaymentsAndSumsPayments() {
        Claim claim = claims.save(claim("POL-2001"));

        assertThat(payments.totalPaidForClaim(claim.getId())).isEqualByComparingTo("0");
        assertThat(payments.existsByClaimId(claim.getId())).isFalse();

        payments.save(new Payment(claim, new BigDecimal("400.00"), LocalDate.of(2026, 11, 10),
                PaymentMethod.BANK_TRANSFER, "TXN-1"));
        payments.saveAndFlush(new Payment(claim, new BigDecimal("250.50"), LocalDate.of(2026, 11, 5),
                PaymentMethod.CHECK, "CHK-7"));

        assertThat(payments.totalPaidForClaim(claim.getId())).isEqualByComparingTo("650.50");
        assertThat(payments.existsByClaimId(claim.getId())).isTrue();
        assertThat(payments.findByClaimIdOrderByPaymentDateAscIdAsc(claim.getId()))
                .extracting(Payment::getReference)
                .containsExactly("CHK-7", "TXN-1");
    }

    @Test
    void rejectsNonPositivePayment() {
        Claim claim = claims.save(claim("POL-2002"));

        assertThatThrownBy(() -> payments.saveAndFlush(new Payment(claim, new BigDecimal("-1.00"),
                LocalDate.of(2026, 11, 5), PaymentMethod.CARD, null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void historyIsReturnedOldestFirst() {
        Claim claim = claims.save(claim("POL-3001"));
        history.save(new ClaimHistory(claim, HistoryEventType.CLAIM_CREATED, null, "FNOL", null));
        history.save(new ClaimHistory(claim, HistoryEventType.ADJUSTER_ASSIGNED, null, "adjuster.alex", null));
        history.saveAndFlush(new ClaimHistory(claim, HistoryEventType.STATUS_CHANGED,
                "FNOL", "INVESTIGATION", "Adjuster assigned"));

        assertThat(history.findByClaimIdOrderByCreatedAtAscIdAsc(claim.getId()))
                .extracting(ClaimHistory::getEventType)
                .containsExactly(HistoryEventType.CLAIM_CREATED,
                        HistoryEventType.ADJUSTER_ASSIGNED,
                        HistoryEventType.STATUS_CHANGED);
    }
}
