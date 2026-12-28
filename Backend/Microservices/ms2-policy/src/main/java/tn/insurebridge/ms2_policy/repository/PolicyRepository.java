package tn.insurebridge.ms2_policy.repository;

import tn.insurebridge.ms2_policy.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    List<Policy> findByCustomerId(Long customerId);

    boolean existsByPolicyNumber(String policyNumber);

    List<Policy> findByPolicyNumberStartingWith(String prefix);
}