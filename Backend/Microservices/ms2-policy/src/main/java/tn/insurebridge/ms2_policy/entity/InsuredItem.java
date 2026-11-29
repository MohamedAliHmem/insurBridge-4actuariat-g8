package tn.insurebridge.ms2_policy.entity;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class InsuredItem {

    private String description;
    private String reference;
    private BigDecimal estimatedValue;

    public InsuredItem() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public BigDecimal getEstimatedValue() {
        return estimatedValue;
    }

    public void setEstimatedValue(BigDecimal estimatedValue) {
        this.estimatedValue = estimatedValue;
    }
}