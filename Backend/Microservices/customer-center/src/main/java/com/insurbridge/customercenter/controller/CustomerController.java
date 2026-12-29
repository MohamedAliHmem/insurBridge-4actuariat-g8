package com.insurbridge.customercenter.controller;

import com.insurbridge.customercenter.dto.CustomerRequest;
import com.insurbridge.customercenter.dto.CustomerStatusRequest;
import com.insurbridge.customercenter.entity.Customer;
import com.insurbridge.customercenter.entity.CustomerStatus;
import com.insurbridge.customercenter.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Clients", description = "Fiches clients, réservées au personnel de l'assurance")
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
    @Operation(summary = "Créer un client", description = "Rôles : AGENT, ADMIN. Le client est créé avec le statut ACTIVE.")
    @ApiResponse(responseCode = "201", description = "Client créé")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer createCustomer(@Valid @RequestBody CustomerRequest request) {
        return service.createCustomer(request);
    }

    // Lister / rechercher les clients (tous les paramètres sont facultatifs)
    @Operation(summary = "Lister et rechercher les clients", description = "Rôles : AGENT, GESTIONNAIRE, ADMIN. Les filtres sont facultatifs et se combinent.")
    @ApiResponse(responseCode = "200", description = "Liste des clients, vide si aucun ne correspond")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @GetMapping
    public ResponseEntity<List<Customer>> searchCustomers(
            @Parameter(description = "Partie du prénom, du nom ou de l'email") @RequestParam(required = false) String keyword,
            @Parameter(description = "Statut du client") @RequestParam(required = false) CustomerStatus status,
            @Parameter(description = "Ville de résidence") @RequestParam(required = false) String city) {
        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(service.searchCustomers(keyword, status, city));
    }

    // Consulter un client
    @Operation(summary = "Consulter un client", description = "Rôles : AGENT, GESTIONNAIRE, ADMIN. Aussi appelé par MS2 avant la création d'un contrat.")
    @ApiResponse(responseCode = "200", description = "Client trouvé")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable Long id) {
        return service.getCustomerById(id);
    }

    // Mettre à jour les informations
    @Operation(summary = "Modifier un client", description = "Rôles : AGENT, ADMIN. Remplace toutes les informations, sauf le statut.")
    @ApiResponse(responseCode = "200", description = "Client modifié")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id,
                                   @Valid @RequestBody CustomerRequest request) {
        return service.updateCustomer(id, request);
    }

    // Activer ou désactiver un client
    @Operation(summary = "Activer ou désactiver un client", description = "Rôle : ADMIN. Remplace la suppression : l'historique des contrats et sinistres est conservé.")
    @ApiResponse(responseCode = "200", description = "Statut modifié")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @PatchMapping("/{id}/status")
    public Customer updateStatus(@PathVariable Long id,
                                 @Valid @RequestBody CustomerStatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}