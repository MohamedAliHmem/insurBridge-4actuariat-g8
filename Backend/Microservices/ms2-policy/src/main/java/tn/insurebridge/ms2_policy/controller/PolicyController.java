package tn.insurebridge.ms2_policy.controller;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import tn.insurebridge.ms2_policy.dto.*;
import tn.insurebridge.ms2_policy.entity.Policy;
import tn.insurebridge.ms2_policy.service.PolicyService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    @Value("${server.port}")
    private String serverPort;

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Policy createPolicy(@RequestBody PolicyRequest request) {
        return service.createPolicy(request);
    }

    @GetMapping
    public ResponseEntity<List<Policy>> getAllPolicies() {
        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(service.getAllPolicies());
    }

    @GetMapping("/{id}")
    public Policy getPolicyById(@PathVariable Long id) {
        return service.getPolicyById(id);
    }

    @GetMapping("/customer/{customerId}")
    public List<Policy> getPoliciesByCustomer(
            @PathVariable Long customerId) {
        return service.getPoliciesByCustomer(customerId);
    }

    @PutMapping("/{id}")
    public Policy updatePolicy(
            @PathVariable Long id,
            @RequestBody PolicyRequest request) {
        return service.updatePolicy(id, request);
    }

    @PatchMapping("/{id}/status")
    public Policy updateStatus(
            @PathVariable Long id,
            @RequestBody PolicyStatusRequest request) {
        return service.updateStatus(id, request.status());
    }

    @GetMapping("/{id}/validity")
    public boolean checkValidity(
            @PathVariable Long id,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {
        return service.checkValidity(id, date);
    }
}