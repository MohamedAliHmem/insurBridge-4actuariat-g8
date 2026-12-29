package com.assurnova.claimscenter.client;

/** Seulement les champs du contrat utiles à MS3. */
public record PolicyInfo(Long id, Long customerId, String insuranceType) {
}
