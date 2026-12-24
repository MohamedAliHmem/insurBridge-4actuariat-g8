package com.assurnova.claimscenter.dto;

import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.enums.ClaimType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class ClaimResponseDTO {

    private Long id;
    private String claimReference;
    private Long policyId;
    private Long customerId;
    private ClaimType claimType;
    private String description;
    private BigDecimal claimedAmount;
    private LocalDate incidentDate;
    private LocalDateTime submissionDate;
    private ClaimStatus status;
}
