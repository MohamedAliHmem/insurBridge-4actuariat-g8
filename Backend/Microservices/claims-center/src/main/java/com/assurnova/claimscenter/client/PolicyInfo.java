package com.assurnova.claimscenter.client;

import java.math.BigDecimal;

/** Seulement les champs du contrat utiles à MS3. */
public record PolicyInfo(
        Long id,
        Long customerId,
        String insuranceType,
        BigDecimal deductible,
        BigDecimal coverageAmount
) {
}
