package com.assurnova.claimscenter.repository;

import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.enums.RiskLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    Optional<Claim> findByClaimReference(String claimReference);

    List<Claim> findByCustomerId(Long customerId);

    List<Claim> findByPolicyId(Long policyId);

    long countByStatus(ClaimStatus status);

    long countByRiskLevel(RiskLevel riskLevel);

    long countByRiskLevelIsNull();

    @Query("select coalesce(sum(c.approvedAmount), 0) from Claim c")
    BigDecimal totalApprovedAmount();

    /** Ne touche qu'aux colonnes du risque : une décision prise au même moment est conservée. */
    @Modifying
    @Transactional
    @Query("update Claim c set c.riskScore = :score, c.riskLevel = :level where c.id = :id")
    int updateRisk(@Param("id") Long id, @Param("score") Integer score, @Param("level") RiskLevel level);
}
