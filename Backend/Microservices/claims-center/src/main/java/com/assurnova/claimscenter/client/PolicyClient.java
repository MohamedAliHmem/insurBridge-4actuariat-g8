package com.assurnova.claimscenter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/** Appels vers MS2 Policy. L'adresse vient d'Eureka, grâce au nom du service. */
@FeignClient(name = "ms2-policy")
public interface PolicyClient {

    @GetMapping("/api/policies/{id}")
    PolicyInfo getPolicy(@PathVariable("id") Long id);

    /** Vrai si le contrat est actif et couvre la date donnée. */
    @GetMapping("/api/policies/{id}/validity")
    boolean checkValidity(
            @PathVariable("id") Long id,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
}
