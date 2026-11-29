
package com.assurnova.paymentsservice.service;

import com.assurnova.paymentsservice.entity.Payment;
import com.assurnova.paymentsservice.enums.PaymentStatus;
import com.assurnova.paymentsservice.exception.ResourceNotFoundException;
import com.assurnova.paymentsservice.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public Payment createPayment(Payment payment) {

        if (payment.getAmount() == null ||
                payment.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Montant invalide");
        }

        payment.setPaymentReference("PAY-" + UUID.randomUUID());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(null);

        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Paiement introuvable"));
    }

    public List<Payment> getPaymentsByCustomer(Long customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Payment updateStatus(Long id, String newStatus) {

        Payment payment = getPaymentById(id);

        if (newStatus == null || newStatus.isBlank()) {
            throw new IllegalArgumentException("Statut obligatoire");
        }

        PaymentStatus nextStatus;

        try {
            nextStatus = PaymentStatus.valueOf(
                    newStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Statut invalide");
        }

        PaymentStatus currentStatus = payment.getStatus();

        if (currentStatus == null) {
            throw new IllegalStateException(
                    "Le paiement ne possède aucun statut");
        }

        boolean validTransition =
                (currentStatus == PaymentStatus.PENDING &&
                        (nextStatus == PaymentStatus.PAID ||
                                nextStatus == PaymentStatus.OVERDUE ||
                                nextStatus == PaymentStatus.FAILED ||
                                nextStatus == PaymentStatus.CANCELLED))
                        ||
                        (currentStatus == PaymentStatus.OVERDUE &&
                                nextStatus == PaymentStatus.PAID);

        if (!validTransition) {
            throw new IllegalStateException(
                    "Transition de statut non autorisée : "
                            + currentStatus + " -> " + nextStatus);
        }

        // CORRECTION : modifier réellement le statut
        payment.setStatus(nextStatus);

        if (nextStatus == PaymentStatus.PAID) {
            payment.setPaymentDate(LocalDateTime.now());
        }

        return paymentRepository.save(payment);
    }
}
