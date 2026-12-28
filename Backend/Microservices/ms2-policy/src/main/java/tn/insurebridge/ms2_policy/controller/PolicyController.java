
package tn.insurebridge.ms2_policy.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.insurebridge.ms2_policy.dto.*;
import tn.insurebridge.ms2_policy.entity.InsuranceType;
import tn.insurebridge.ms2_policy.service.PolicyService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    @Value("${server.port}")
    private String serverPort;

    private final PolicyService service;

    public PolicyController(PolicyService service) {
        this.service = service;
    }

    // CREATE POLICY
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PolicyResponse createPolicy(
            @Valid @RequestBody PolicyRequest request) {

        return PolicyResponse.fromEntity(
                service.createPolicy(request)
        );
    }

    // GET ALL POLICIES
    @GetMapping
    public ResponseEntity<List<PolicyResponse>> getAllPolicies() {

        List<PolicyResponse> policies = service.getAllPolicies()
                .stream()
                .map(PolicyResponse::fromEntity)
                .toList();

        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(policies);
    }

    // NEXT POLICY NUMBER (affiché dans le formulaire avant l'enregistrement)
    @GetMapping("/next-number")
    public Map<String, String> getNextPolicyNumber(@RequestParam("type") InsuranceType type) {
        return Map.of("policyNumber", service.getNextPolicyNumber(type));
    }

    // GET POLICY BY ID
    @GetMapping("/{id}")
    public PolicyResponse getPolicyById(@PathVariable Long id) {

        return service.getPolicyResponseById(id);
    }

    // GET POLICIES BY CUSTOMER
    @GetMapping("/customer/{customerId}")
    public List<PolicyResponse> getPoliciesByCustomer(
            @PathVariable Long customerId) {

        return service.getPoliciesByCustomer(customerId)
                .stream()
                .map(PolicyResponse::fromEntity)
                .toList();
    }

    // UPDATE POLICY
    @PutMapping("/{id}")
    public PolicyResponse updatePolicy(
            @PathVariable Long id,
            @Valid @RequestBody PolicyRequest request) {

        return PolicyResponse.fromEntity(
                service.updatePolicy(id, request)
        );
    }

    // UPDATE POLICY STATUS
    @PatchMapping("/{id}/status")
    public PolicyResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PolicyStatusRequest request) {

        return PolicyResponse.fromEntity(
                service.updateStatus(id, request.status())
        );
    }

    // CHECK POLICY VALIDITY
    @GetMapping("/{id}/validity")
    public boolean checkValidity(
            @PathVariable Long id,
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        return service.checkValidity(id, date);
    }
}
