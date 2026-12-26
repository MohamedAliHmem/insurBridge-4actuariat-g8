

package com.assurnova.paymentsservice.service;

import com.assurnova.paymentsservice.client.PolicyClient;
import com.assurnova.paymentsservice.client.PolicyInfo;
import com.assurnova.paymentsservice.entity.Payment;
import com.assurnova.paymentsservice.enums.PaymentStatus;
import com.assurnova.paymentsservice.exception.ResourceNotFoundException;
import com.assurnova.paymentsservice.repository.PaymentRepository;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log =
            LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PolicyClient policyClient;

    public PaymentService(
            PaymentRepository paymentRepository,
            PolicyClient policyClient) {
        this.paymentRepository = paymentRepository;
        this.policyClient = policyClient;
    }

    @Transactional
    public Payment createPayment(Payment payment) {

        if (payment.getPolicyId() == null ||
                payment.getCustomerId() == null) {
            throw new IllegalArgumentException(
                    "Policy ID et Customer ID obligatoires");
        }

        try {
            PolicyInfo policy =
                    policyClient.getPolicy(payment.getPolicyId());

            if (policy == null || policy.id() == null ||
                    !payment.getCustomerId().equals(policy.customerId())) {
                throw new IllegalArgumentException(
                        "Cette police n'appartient pas à ce client");
            }

            boolean valid = policyClient.checkValidity(
                    payment.getPolicyId(), LocalDate.now());

            if (!valid) {
                throw new IllegalArgumentException(
                        "La police n'est pas valide actuellement");
            }

            if (policy.premiumAmount() == null || policy.premiumAmount().signum() <= 0
                    || policy.paymentFrequency() == null || policy.startDate() == null) {
                throw new IllegalStateException(
                        "Les informations de prime ou de fréquence sont absentes dans MS2 Policy");
            }

            int periodsPerYear = switch (policy.paymentFrequency().toUpperCase(Locale.ROOT)) {
                case "MONTHLY" -> 12;
                case "QUARTERLY" -> 4;
                case "ANNUAL" -> 1;
                default -> throw new IllegalStateException(
                        "Fréquence de paiement inconnue dans MS2 : " + policy.paymentFrequency());
            };

            payment.setAmount(policy.premiumAmount()
                    .divide(java.math.BigDecimal.valueOf(periodsPerYear), 2, RoundingMode.HALF_UP));
            payment.setDueDate(findNextDueDate(
                    payment.getPolicyId(), policy.startDate(), periodsPerYear));

        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException(
                    "Police introuvable dans MS2");

        } catch (FeignException e) {
            log.error(
                    "Erreur Feign MS2 Policy : status={}, body={}",
                    e.status(),
                    e.contentUTF8(),
                    e
            );

            throw new com.assurnova.paymentsservice.exception.ServiceUnavailableException(
                    "Le service MS2 Policy est indisponible");
        }

        payment.setPaymentReference("PAY-" + UUID.randomUUID());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentDate(null);

        return paymentRepository.save(payment);
    }

    private LocalDate findNextDueDate(Long policyId, LocalDate startDate, int periodsPerYear) {
        int monthsBetweenInstallments = 12 / periodsPerYear;
        LocalDate today = LocalDate.now();
        long installmentIndex = 0;
        LocalDate dueDate = startDate;

        while (dueDate.isBefore(today)
                || paymentRepository.existsByPolicyIdAndDueDate(policyId, dueDate)) {
            installmentIndex++;
            // Recalculate from the original start date to avoid month-end date drift.
            dueDate = startDate.plusMonths(installmentIndex * monthsBetweenInstallments);
        }
        return dueDate;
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

        payment.setStatus(nextStatus);

        if (nextStatus == PaymentStatus.PAID) {
            payment.setPaymentDate(LocalDateTime.now());
        }

        return paymentRepository.save(payment);
    }
}
