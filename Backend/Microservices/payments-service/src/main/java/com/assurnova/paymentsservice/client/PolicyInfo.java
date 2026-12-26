package com.assurnova.paymentsservice.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PolicyInfo(
        Long id,
        Long customerId,
        LocalDate startDate,
        BigDecimal premiumAmount,
        String paymentFrequency
) {}
