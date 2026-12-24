
package com.assurnova.paymentsservice.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.Serializable;
public class ClaimApprovedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private String eventId;
    private Long claimId;
    private Long policyId;
    private Long customerId;
    private BigDecimal approvedAmount;
    private BigDecimal deductible;
    private BigDecimal coverageAmount;
    private LocalDateTime approvalDate;

    public ClaimApprovedEvent() {
    }

    public ClaimApprovedEvent(
            String eventId,
            Long claimId,
            Long policyId,
            Long customerId,
            BigDecimal approvedAmount,
            BigDecimal deductible,
            BigDecimal coverageAmount,
            LocalDateTime approvalDate) {

        this.eventId = eventId;
        this.claimId = claimId;
        this.policyId = policyId;
        this.customerId = customerId;
        this.approvedAmount = approvedAmount;
        this.deductible = deductible;
        this.coverageAmount = coverageAmount;
        this.approvalDate = approvalDate;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Long getClaimId() {
        return claimId;
    }

    public void setClaimId(Long claimId) {
        this.claimId = claimId;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getApprovedAmount() {
        return approvedAmount;
    }

    public void setApprovedAmount(BigDecimal approvedAmount) {
        this.approvedAmount = approvedAmount;
    }

    public BigDecimal getDeductible() {
        return deductible;
    }

    public void setDeductible(BigDecimal deductible) {
        this.deductible = deductible;
    }

    public BigDecimal getCoverageAmount() {
        return coverageAmount;
    }

    public void setCoverageAmount(BigDecimal coverageAmount) {
        this.coverageAmount = coverageAmount;
    }

    public LocalDateTime getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(LocalDateTime approvalDate) {
        this.approvalDate = approvalDate;
    }
}
