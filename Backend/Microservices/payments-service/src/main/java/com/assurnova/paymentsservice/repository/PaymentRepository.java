
package com.assurnova.paymentsservice.repository;

import com.assurnova.paymentsservice.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import com.assurnova.paymentsservice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCustomerId(Long customerId);

    Optional<Payment> findByPaymentReference(String paymentReference);

    boolean existsByPolicyIdAndDueDate(Long policyId, java.time.LocalDate dueDate);

    long countByStatus(PaymentStatus status);

    @Query("select coalesce(sum(x.amount), 0) from Payment x where x.status = :status")
    BigDecimal totalAmount(@Param("status") PaymentStatus status);
}
