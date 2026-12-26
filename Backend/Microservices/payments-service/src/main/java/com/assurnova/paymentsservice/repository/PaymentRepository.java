
package com.assurnova.paymentsservice.repository;

import com.assurnova.paymentsservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCustomerId(Long customerId);

    Optional<Payment> findByPaymentReference(String paymentReference);

    boolean existsByPolicyIdAndDueDate(Long policyId, java.time.LocalDate dueDate);
}
