package com.insurbridge.customercenter.controller;

import com.insurbridge.customercenter.dto.CustomerRequest;
import com.insurbridge.customercenter.dto.CustomerStatusRequest;
import com.insurbridge.customercenter.entity.Customer;
import com.insurbridge.customercenter.entity.CustomerStatus;
import com.insurbridge.customercenter.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Value("${server.port}")
    private String serverPort;

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    // Créer un client
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer createCustomer(@Valid @RequestBody CustomerRequest request) {
        return service.createCustomer(request);
    }

    // Lister / rechercher les clients (tous les paramètres sont facultatifs)
    @GetMapping
    public ResponseEntity<List<Customer>> searchCustomers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CustomerStatus status,
            @RequestParam(required = false) String city) {
        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(service.searchCustomers(keyword, status, city));
    }

    // Consulter un client
    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable Long id) {
        return service.getCustomerById(id);
    }

    // Mettre à jour les informations
    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id,
                                   @Valid @RequestBody CustomerRequest request) {
        return service.updateCustomer(id, request);
    }

    // Activer ou désactiver un client
    @PatchMapping("/{id}/status")
    public Customer updateStatus(@PathVariable Long id,
                                 @Valid @RequestBody CustomerStatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}