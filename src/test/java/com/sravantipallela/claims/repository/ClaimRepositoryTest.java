package com.sravantipallela.claims.repository;

import static com.sravantipallela.claims.repository.ClaimSpecifications.hasAdjuster;
import static com.sravantipallela.claims.repository.ClaimSpecifications.hasPolicyNumber;
import static com.sravantipallela.claims.repository.ClaimSpecifications.hasStatus;
import static com.sravantipallela.claims.repository.TestClaims.claim;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.sravantipallela.claims.entity.Claim;
import com.sravantipallela.claims.entity.ClaimStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/** Runs against the real PostgreSQL schema created by Flyway; each test is rolled back. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ClaimRepositoryTest {

    @Autowired
    private ClaimRepository claims;

    @Test
    void savesNewClaimInFnolWithTimestampsAndVersion() {
        Claim saved = claims.saveAndFlush(claim("POL-1001"));

        Claim found = claims.findByClaimNumber(saved.getClaimNumber()).orElseThrow();
        assertThat(found.getId()).isNotNull();
        assertThat(found.getStatus()).isEqualTo(ClaimStatus.FNOL);
        assertThat(found.getClaimedAmount()).isEqualByComparingTo("1500.00");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
        assertThat(found.getVersion()).isZero();
    }

    @Test
    void claimNumberSequenceIncreases() {
        long first = claims.nextClaimNumberValue();
        long second = claims.nextClaimNumberValue();

        assertThat(second).isGreaterThan(first);
    }

    @Test
    void filtersByStatusAdjusterAndPolicyNumber() {
        Claim fnol = claims.save(claim("POL-FILTER-A"));
        Claim investigating = claim("POL-FILTER-A");
        investigating.setStatus(ClaimStatus.INVESTIGATION);
        investigating.setAssignedAdjuster("adjuster.alex");
        claims.save(investigating);
        claims.saveAndFlush(claim("POL-FILTER-B"));

        assertThat(find(hasPolicyNumber("POL-FILTER-A")))
                .extracting(Claim::getClaimNumber)
                .containsExactlyInAnyOrder(fnol.getClaimNumber(), investigating.getClaimNumber());

        assertThat(find(hasPolicyNumber("POL-FILTER-A").and(hasStatus(ClaimStatus.INVESTIGATION))))
                .extracting(Claim::getClaimNumber)
                .containsExactly(investigating.getClaimNumber());

        assertThat(find(hasAdjuster("adjuster.alex").and(hasPolicyNumber(null)).and(hasStatus(null))))
                .extracting(Claim::getClaimNumber)
                .containsExactly(investigating.getClaimNumber());
    }

    @Test
    void rejectsNonPositiveClaimedAmount() {
        assertThatThrownBy(() -> claims.saveAndFlush(claim("POL-1002", BigDecimal.ZERO)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void rejectsApprovedAmountAboveClaimedAmount() {
        Claim claim = claim("POL-1003", new BigDecimal("1000.00"));
        claim.setApprovedAmount(new BigDecimal("1000.01"));

        assertThatThrownBy(() -> claims.saveAndFlush(claim))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private java.util.List<Claim> find(org.springframework.data.jpa.domain.Specification<Claim> spec) {
        Page<Claim> page = claims.findAll(spec, PageRequest.of(0, 20));
        return page.getContent();
    }
}
