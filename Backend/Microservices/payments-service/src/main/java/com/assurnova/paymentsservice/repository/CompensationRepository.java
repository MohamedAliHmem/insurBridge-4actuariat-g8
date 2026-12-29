
package com.assurnova.paymentsservice.repository;

import com.assurnova.paymentsservice.entity.Compensation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.assurnova.paymentsservice.enums.CompensationStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface CompensationRepository extends JpaRepository<Compensation, Long> {

    Optional<Compensation> findByClaimId(Long claimId);

    Optional<Compensation> findBySourceEventId(String sourceEventId);

    List<Compensation> findByCustomerId(Long customerId);

    long countByStatus(CompensationStatus status);

    @Query("select coalesce(sum(x.amount), 0) from Compensation x where x.status = :status")
    BigDecimal totalAmount(@Param("status") CompensationStatus status);
}
