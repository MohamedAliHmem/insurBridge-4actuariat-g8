package com.insurbridge.customercenter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

/** Appels vers MS4 Payments. */
@FeignClient(name = "payments-service")
public interface PaymentClient {

    @GetMapping("/api/payments/customer/{customerId}")
    List<PaymentView> findByCustomer(@PathVariable("customerId") Long customerId);

    record PaymentView(
            Long id,
            String paymentReference,
            Long policyId,
            Long customerId,
            BigDecimal amount,
            String dueDate,
            String paymentDate,
            String paymentMethod,
            String status
    ) {
    }
}
