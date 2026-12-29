package com.assurnova.claimscenter.controller;

import com.assurnova.claimscenter.dto.ClaimRequestDTO;
import com.assurnova.claimscenter.dto.ClaimResponseDTO;
import com.assurnova.claimscenter.dto.ClaimUpdateDTO;
import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.service.ClaimService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
    @ApiResponse(responseCode = "400", description = "Données invalides ou contrat refusé")
    @ApiResponse(responseCode = "503", description = "Service Contrats (MS2) indisponible")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponseDTO createClaim(@Valid @RequestBody ClaimRequestDTO dto) {
        return convertToDTO(claimService.createClaim(dto));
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

    @Operation(summary = "Modifier une réclamation", description = "Possible seulement au statut SUBMITTED")
    @ApiResponse(responseCode = "200", description = "Réclamation modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou date non couverte")
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    @ApiResponse(responseCode = "409", description = "Examen déjà commencé")
    @ApiResponse(responseCode = "503", description = "Service Contrats (MS2) indisponible")
    @PutMapping("/{id}")
    public ClaimResponseDTO updateClaim(@PathVariable Long id, @Valid @RequestBody ClaimUpdateDTO dto) {
        return convertToDTO(claimService.updateClaim(id, dto));
    }

    @Operation(summary = "Supprimer une réclamation", description = "Possible seulement au statut SUBMITTED")
    @ApiResponse(responseCode = "204", description = "Réclamation supprimée")
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    @ApiResponse(responseCode = "409", description = "Examen déjà commencé")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClaim(@PathVariable Long id) {
        claimService.deleteClaim(id);
    }

    @Operation(summary = "Changer le statut d'une réclamation",
            description = "SUBMITTED, UNDER_REVIEW, puis APPROVED ou REJECTED, puis CLOSED. "
                    + "Le montant approuvé est obligatoire pour APPROVED.")
    @ApiResponse(responseCode = "200", description = "Statut mis à jour")
    @ApiResponse(responseCode = "404", description = "Réclamation introuvable")
    @ApiResponse(responseCode = "400", description = "Statut inconnu ou montant approuvé invalide")
    @ApiResponse(responseCode = "409", description = "Changement de statut interdit")
    @ApiResponse(responseCode = "503", description = "MS2 ou RabbitMQ indisponible, statut inchangé")
    @PatchMapping("/{id}/status")
    public ClaimResponseDTO updateStatus(
            @PathVariable Long id,
            @RequestParam ClaimStatus status,
            @RequestParam(required = false) BigDecimal approvedAmount,
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return convertToDTO(claimService.updateStatus(
                id, status, approvedAmount, jwt.getClaimAsString("preferred_username")));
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
        dto.setIncidentCity(claim.getIncidentCity());
        dto.setSubmissionDate(claim.getSubmissionDate());
        dto.setStatus(claim.getStatus());
        dto.setRiskScore(claim.getRiskScore());
        dto.setRiskLevel(claim.getRiskLevel());
        dto.setApprovedAmount(claim.getApprovedAmount());
        dto.setDecidedBy(claim.getDecidedBy());
        dto.setDecisionDate(claim.getDecisionDate());
        return dto;
    }
}
