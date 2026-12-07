package com.sravantipallela.claims.repository;

import com.sravantipallela.claims.entity.Claim;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

/** Claims. Filtered listing uses {@link ClaimSpecifications} with {@code findAll(spec, pageable)}. */
public interface ClaimRepository extends JpaRepository<Claim, Long>, JpaSpecificationExecutor<Claim> {

    Optional<Claim> findByClaimNumber(String claimNumber);

    /** Next value for building claim numbers such as CLM-000042. */
    @Query(value = "SELECT nextval('claim_number_seq')", nativeQuery = true)
    long nextClaimNumberValue();
}
