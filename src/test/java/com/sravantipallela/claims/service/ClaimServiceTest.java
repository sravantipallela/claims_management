package com.sravantipallela.claims.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sravantipallela.claims.dto.ClaimDetailResponse;
import com.sravantipallela.claims.dto.ClaimResponse;
import com.sravantipallela.claims.dto.CreateClaimRequest;
import com.sravantipallela.claims.entity.Claim;
import com.sravantipallela.claims.entity.ClaimHistory;
import com.sravantipallela.claims.entity.ClaimStatus;
import com.sravantipallela.claims.entity.HistoryEventType;
import com.sravantipallela.claims.entity.Payment;
import com.sravantipallela.claims.entity.PaymentMethod;
import com.sravantipallela.claims.exception.ClaimNotFoundException;
import com.sravantipallela.claims.repository.ClaimHistoryRepository;
import com.sravantipallela.claims.repository.ClaimRepository;
import com.sravantipallela.claims.repository.PaymentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claims;

    @Mock
    private PaymentRepository payments;

    @Mock
    private ClaimHistoryRepository history;

    @InjectMocks
    private ClaimService service;

    @Test
    void registerCreatesFnolClaimWithFormattedNumberAndHistory() {
        when(claims.nextClaimNumberValue()).thenReturn(42L);
        when(claims.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = service.register(new CreateClaimRequest(
                "  POL-1001 ", " Jane Doe ", "  ", null,
                LocalDate.of(2026, 11, 1), " Hail damage to roof. ", new BigDecimal("2500.00")));

        assertThat(response.claimNumber()).isEqualTo("CLM-000042");
        assertThat(response.status()).isEqualTo(ClaimStatus.FNOL);
        assertThat(response.policyNumber()).isEqualTo("POL-1001");
        assertThat(response.claimantName()).isEqualTo("Jane Doe");
        assertThat(response.incidentDescription()).isEqualTo("Hail damage to roof.");
        assertThat(response.claimantEmail()).as("blank email stored as null").isNull();

        ArgumentCaptor<ClaimHistory> saved = ArgumentCaptor.forClass(ClaimHistory.class);
        verify(history).save(saved.capture());
        assertThat(saved.getValue().getEventType()).isEqualTo(HistoryEventType.CLAIM_CREATED);
        assertThat(saved.getValue().getNewValue()).isEqualTo("FNOL");
    }

    @Test
    void getByIdThrowsWhenClaimMissing() {
        when(claims.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ClaimNotFoundException.class)
                .hasMessage("Claim 99 not found");
    }

    @Test
    void getByIdIncludesPaymentsHistoryAndTotalPaid() {
        Claim claim = new Claim("CLM-000001", "POL-1", "Jane Doe", LocalDate.of(2026, 11, 1),
                "Water leak.", new BigDecimal("900.00"));
        when(claims.findById(1L)).thenReturn(Optional.of(claim));
        when(payments.totalPaidForClaim(1L)).thenReturn(new BigDecimal("300.00"));
        when(payments.findByClaimIdOrderByPaymentDateAscIdAsc(1L)).thenReturn(List.of(
                new Payment(claim, new BigDecimal("300.00"), LocalDate.of(2026, 11, 20), PaymentMethod.CARD, "R-1")));
        when(history.findByClaimIdOrderByCreatedAtAscIdAsc(1L)).thenReturn(List.of(
                new ClaimHistory(claim, HistoryEventType.CLAIM_CREATED, null, "FNOL", null)));

        ClaimDetailResponse detail = service.getById(1L);

        assertThat(detail.claim().claimNumber()).isEqualTo("CLM-000001");
        assertThat(detail.totalPaid()).isEqualByComparingTo("300.00");
        assertThat(detail.payments()).singleElement().extracting(ClaimDetailResponse.PaymentItem::reference).isEqualTo("R-1");
        assertThat(detail.history()).singleElement()
                .extracting(ClaimDetailResponse.HistoryItem::eventType).isEqualTo(HistoryEventType.CLAIM_CREATED);
    }
}
