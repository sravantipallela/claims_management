package com.sravantipallela.claims.repository;

import com.sravantipallela.claims.entity.ClaimHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Long> {

    /** History for a claim, oldest first. Id breaks ties between rows saved in the same instant. */
    List<ClaimHistory> findByClaimIdOrderByCreatedAtAscIdAsc(Long claimId);
}
