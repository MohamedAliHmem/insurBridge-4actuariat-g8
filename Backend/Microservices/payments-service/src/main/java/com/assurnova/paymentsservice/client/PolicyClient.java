
package com.assurnova.paymentsservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@FeignClient(name = "ms2-policy")
public interface PolicyClient {

    @GetMapping("/api/policies/{id}")
    PolicyInfo getPolicy(@PathVariable("id") Long id);

    @GetMapping("/api/policies/{id}/validity")
    boolean checkValidity(
            @PathVariable("id") Long id,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    );
}
