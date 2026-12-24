
package com.assurnova.paymentsservice.entity;

import com.assurnova.paymentsservice.enums.CompensationStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "compensations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Compensation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String sourceEventId;

    @Column(unique = true, nullable = false)
    private Long claimId;

    @Column(nullable = false)
    private Long policyId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal deductible;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal coverageAmount;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    private LocalDateTime approvalDate;

    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    private CompensationStatus status;

    public BigDecimal calculateAmount() {
        BigDecimal calculated = approvedAmount.subtract(deductible);

        if (calculated.compareTo(BigDecimal.ZERO) < 0) {
            calculated = BigDecimal.ZERO;
        }

        return calculated.min(coverageAmount);
    }

    public void startProcessing() {
        this.status = CompensationStatus.PROCESSING;
    }

    public void markAsPaid() {
        this.status = CompensationStatus.PAID;
        this.paymentDate = LocalDateTime.now();
    }

    public void markAsFailed() {
        this.status = CompensationStatus.FAILED;
    }
}
