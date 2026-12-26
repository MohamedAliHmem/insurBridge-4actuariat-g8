
package com.assurnova.claimscenter.dto;

import com.assurnova.claimscenter.enums.ClaimType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class ClaimRequestDTO {

    @NotNull
    private Long policyId;

    @NotNull
    private Long customerId;

    @NotNull
    private ClaimType claimType;

    @NotBlank
    private String description;

    @NotNull
    @Positive
    private BigDecimal claimedAmount;

    private LocalDate incidentDate;
}
