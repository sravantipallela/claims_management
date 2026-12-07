package com.sravantipallela.claims.repository;

import com.sravantipallela.claims.entity.Payment;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByClaimIdOrderByPaymentDateAscIdAsc(Long claimId);

    boolean existsByClaimId(Long claimId);

    /** Sum of all payments for a claim; zero when there are none. */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.claim.id = :claimId")
    BigDecimal totalPaidForClaim(@Param("claimId") Long claimId);
}
