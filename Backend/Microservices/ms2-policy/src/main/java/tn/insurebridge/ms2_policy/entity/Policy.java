package tn.insurebridge.ms2_policy.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "policies",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "policy_number")
        }
)
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_number", nullable = false, unique = true)
    private String policyNumber;

    @Column(nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InsuranceType insuranceType;

    @Embedded
    private InsuredItem insuredItem;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal premiumAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentFrequency paymentFrequency;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal coverageAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal deductible;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PolicyStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Policy() {
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (status == null) {
            status = PolicyStatus.DRAFT;
        }
    }

    public boolean isValidAt(LocalDate date) {
        return status == PolicyStatus.ACTIVE
                && date != null
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }

    public void activate() {
        if (status != PolicyStatus.DRAFT &&
                status != PolicyStatus.SUSPENDED) {
            throw new IllegalStateException(
                    "Only DRAFT or SUSPENDED policies can be activated."
            );
        }
        status = PolicyStatus.ACTIVE;
    }

    public void suspend() {
        if (status != PolicyStatus.ACTIVE) {
            throw new IllegalStateException(
                    "Only ACTIVE policies can be suspended."
            );
        }
        status = PolicyStatus.SUSPENDED;
    }

    public void cancel() {
        if (status == PolicyStatus.CANCELLED ||
                status == PolicyStatus.EXPIRED) {
            throw new IllegalStateException(
                    "This policy cannot be cancelled."
            );
        }
        status = PolicyStatus.CANCELLED;
    }

    // Getters and setters

    public Long getId() { return id; }
    public String getPolicyNumber() { return policyNumber; }
    public void setPolicyNumber(String policyNumber) { this.policyNumber = policyNumber; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public InsuranceType getInsuranceType() { return insuranceType; }
    public void setInsuranceType(InsuranceType insuranceType) { this.insuranceType = insuranceType; }

    public InsuredItem getInsuredItem() { return insuredItem; }
    public void setInsuredItem(InsuredItem insuredItem) { this.insuredItem = insuredItem; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }

    public PaymentFrequency getPaymentFrequency() { return paymentFrequency; }
    public void setPaymentFrequency(PaymentFrequency paymentFrequency) { this.paymentFrequency = paymentFrequency; }

    public BigDecimal getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(BigDecimal coverageAmount) { this.coverageAmount = coverageAmount; }

    public BigDecimal getDeductible() { return deductible; }
    public void setDeductible(BigDecimal deductible) { this.deductible = deductible; }

    public PolicyStatus getStatus() { return status; }
    public void setStatus(PolicyStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}