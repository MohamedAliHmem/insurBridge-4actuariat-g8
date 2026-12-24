
package com.assurnova.paymentsservice.repository;

import com.assurnova.paymentsservice.entity.Compensation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompensationRepository extends JpaRepository<Compensation, Long> {

    Optional<Compensation> findByClaimId(Long claimId);

    Optional<Compensation> findBySourceEventId(String sourceEventId);

    List<Compensation> findByCustomerId(Long customerId);
}
