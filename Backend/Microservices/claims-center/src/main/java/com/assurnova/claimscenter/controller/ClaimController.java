package com.assurnova.claimscenter.controller;

import com.assurnova.claimscenter.dto.ClaimRequestDTO;
import com.assurnova.claimscenter.dto.ClaimResponseDTO;
import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.service.ClaimService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
@Tag(name = "Claims", description = "Gestion des réclamations")
public class ClaimController {

    @Value("${server.port}")
    private String serverPort;

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Operation(summary = "Créer une réclamation")
    @ApiResponse(responseCode = "201", description = "Réclamation créée")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponseDTO createClaim(@Valid @RequestBody ClaimRequestDTO dto) {
        Claim claim = new Claim();
        claim.setPolicyId(dto.getPolicyId());
        claim.setCustomerId(dto.getCustomerId());
        claim.setClaimType(dto.getClaimType());
        claim.setDescription(dto.getDescription());
        claim.setClaimedAmount(dto.getClaimedAmount());
        claim.setIncidentDate(dto.getIncidentDate());
        return convertToDTO(claimService.createClaim(claim));
    }

    @Operation(summary = "Lister toutes les réclamations")
    @ApiResponse(responseCode = "200", description = "Liste des réclamations")
    @GetMapping
    public ResponseEntity<List<ClaimResponseDTO>> getAllClaims() {
        List<ClaimResponseDTO> claims = claimService.getAllClaims()
                .stream()
                .map(this::convertToDTO)
                .toList();

        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(claims);
    }

    @Operation(summary = "Récupérer une réclamation par ID")
    @ApiResponse(responseCode = "200", description = "Réclamation trouvée")
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    @GetMapping("/{id}")
    public ClaimResponseDTO getClaimById(@PathVariable Long id) {
        return convertToDTO(claimService.getClaimById(id));
    }

    @Operation(summary = "Réclamations d'un client")
    @ApiResponse(responseCode = "200", description = "Liste des réclamations du client")
    @GetMapping("/customer/{customerId}")
    public List<ClaimResponseDTO> getClaimsByCustomer(@PathVariable Long customerId) {
        return claimService.getClaimsByCustomer(customerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Operation(summary = "Réclamations d'une police")
    @ApiResponse(responseCode = "200", description = "Liste des réclamations de la police")
    @GetMapping("/policy/{policyId}")
    public List<ClaimResponseDTO> getClaimsByPolicy(@PathVariable Long policyId) {
        return claimService.getClaimsByPolicy(policyId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Operation(summary = "Changer le statut d'une réclamation")
    @ApiResponse(responseCode = "200", description = "Statut mis à jour")
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    @ApiResponse(responseCode = "409", description = "Statut invalide")
    @PatchMapping("/{id}/status")
    public ClaimResponseDTO updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return convertToDTO(claimService.updateStatus(id, status));
    }

    private ClaimResponseDTO convertToDTO(Claim claim) {
        ClaimResponseDTO dto = new ClaimResponseDTO();
        dto.setId(claim.getId());
        dto.setClaimReference(claim.getClaimReference());
        dto.setPolicyId(claim.getPolicyId());
        dto.setCustomerId(claim.getCustomerId());
        dto.setClaimType(claim.getClaimType());
        dto.setDescription(claim.getDescription());
        dto.setClaimedAmount(claim.getClaimedAmount());
        dto.setIncidentDate(claim.getIncidentDate());
        dto.setSubmissionDate(claim.getSubmissionDate());
        dto.setStatus(claim.getStatus());
        return dto;
    }
}
