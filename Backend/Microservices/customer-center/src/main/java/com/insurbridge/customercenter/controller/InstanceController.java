package com.insurbridge.customercenter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@Tag(name = "Technique", description = "Vérification du load balancing")
@RestController
@RequestMapping("/api/customers")
public class InstanceController {

    @Value("${server.port}")
    private String port;

    @Operation(summary = "Voir quelle instance de MS1 a répondu")
    @GetMapping("/whoami")
    public Map<String, String> whoami() {
        return Map.of("service", "customer-center", "port", port);
    }
}