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
@Tag(name = "Sinistres", description = "Déclaration, examen et décision des sinistres")
public class ClaimController {

    @Value("${server.port}")
    private String serverPort;

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @Operation(summary = "Déclarer un sinistre",
            description = "Rôle : AGENT. Le contrat est vérifié auprès de MS2, puis MS5 calcule le risque. Le client connecté passe par /api/me/claims (MS1).")
    @ApiResponse(responseCode = "201", description = "Sinistre déclaré")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponseDTO createClaim(@Valid @RequestBody ClaimRequestDTO dto) {
        return convertToDTO(claimService.createClaim(dto));
    }

    @Operation(summary = "Lister les sinistres",
            description = "Rôles : AGENT, GESTIONNAIRE, ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des sinistres")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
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

    @Operation(summary = "Consulter un sinistre",
            description = "Rôles : AGENT, GESTIONNAIRE, ADMIN. riskScore et riskLevel sont vides tant que MS5 n'a pas répondu.")
    @ApiResponse(responseCode = "200", description = "Sinistre trouvé")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @GetMapping("/{id}")
    public ClaimResponseDTO getClaimById(@PathVariable Long id) {
        return convertToDTO(claimService.getClaimById(id));
    }

    @Operation(summary = "Sinistres d'un client",
            description = "Rôles : AGENT, GESTIONNAIRE, ADMIN. Aussi appelé par MS1 pour l'espace client.")
    @ApiResponse(responseCode = "200", description = "Liste des sinistres, vide si aucun")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @GetMapping("/customer/{customerId}")
    public List<ClaimResponseDTO> getClaimsByCustomer(@PathVariable Long customerId) {
        return claimService.getClaimsByCustomer(customerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Operation(summary = "Sinistres d'un contrat",
            description = "Rôles : AGENT, GESTIONNAIRE, ADMIN.")
    @ApiResponse(responseCode = "200", description = "Liste des sinistres, vide si aucun")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @GetMapping("/policy/{policyId}")
    public List<ClaimResponseDTO> getClaimsByPolicy(@PathVariable Long policyId) {
        return claimService.getClaimsByPolicy(policyId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Operation(summary = "Modifier un sinistre",
            description = "Rôle : AGENT. Possible seulement au statut SUBMITTED. Le risque est recalculé si le montant ou la date change.")
    @ApiResponse(responseCode = "200", description = "Sinistre modifié")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @PutMapping("/{id}")
    public ClaimResponseDTO updateClaim(@PathVariable Long id, @Valid @RequestBody ClaimUpdateDTO dto) {
        return convertToDTO(claimService.updateClaim(id, dto));
    }

    @Operation(summary = "Supprimer un sinistre",
            description = "Rôle : AGENT. Possible seulement au statut SUBMITTED.")
    @ApiResponse(responseCode = "204", description = "Sinistre supprimé")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClaim(@PathVariable Long id) {
        claimService.deleteClaim(id);
    }

    @Operation(summary = "Changer le statut d'un sinistre",
            description = "Rôle : GESTIONNAIRE. Ordre : SUBMITTED, UNDER_REVIEW, APPROVED ou REJECTED, CLOSED. Une approbation envoie l'événement ClaimApproved à MS4.")
    @ApiResponse(responseCode = "200", description = "Statut modifié")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @PatchMapping("/{id}/status")
    public ClaimResponseDTO updateStatus(
            @PathVariable Long id,
            @Parameter(description = "Nouveau statut") @RequestParam ClaimStatus status,
            @Parameter(description = "Obligatoire pour APPROVED, au plus égal au montant demandé")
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
