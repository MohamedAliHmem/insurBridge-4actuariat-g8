package com.assurnova.paymentsservice.controller;

import com.assurnova.paymentsservice.dto.CompensationResponseDTO;
import com.assurnova.paymentsservice.entity.Compensation;
import com.assurnova.paymentsservice.service.CompensationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/compensations")
@Tag(name = "Compensations", description = "Gestion des indemnisations")
public class CompensationController {

    @Value("${server.port}")
    private String serverPort;

    private final CompensationService compensationService;

    public CompensationController(CompensationService compensationService) {
        this.compensationService = compensationService;
    }

    @Operation(summary = "Lister toutes les indemnisations")
    @ApiResponse(responseCode = "200", description = "Liste des indemnisations")
    @GetMapping
    public ResponseEntity<List<CompensationResponseDTO>> getAllCompensations() {

        List<CompensationResponseDTO> compensations =
                compensationService.getAllCompensations()
                        .stream()
                        .map(this::convertToDTO)
                        .toList();

        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(compensations);
    }

    @Operation(summary = "Récupérer une indemnisation par ID")
    @ApiResponse(responseCode = "200", description = "Indemnisation trouvée")
    @ApiResponse(responseCode = "404", description = "Indemnisation introuvable")
    @GetMapping("/{id}")
    public CompensationResponseDTO getCompensationById(
            @PathVariable Long id) {

        return convertToDTO(
                compensationService.getCompensationById(id));
    }

    @Operation(summary = "Changer le statut d'une indemnisation")
    @ApiResponse(responseCode = "200", description = "Statut mis à jour")
    @ApiResponse(responseCode = "404", description = "Indemnisation introuvable")
    @ApiResponse(responseCode = "409", description = "Transition de statut invalide")
    @PatchMapping("/{id}/status")
    public CompensationResponseDTO updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return convertToDTO(
                compensationService.updateStatus(id, status));
    }

    private CompensationResponseDTO convertToDTO(
            Compensation compensation) {

        CompensationResponseDTO dto = new CompensationResponseDTO();

        dto.setId(compensation.getId());
        dto.setSourceEventId(compensation.getSourceEventId());
        dto.setClaimId(compensation.getClaimId());
        dto.setPolicyId(compensation.getPolicyId());
        dto.setCustomerId(compensation.getCustomerId());
        dto.setApprovedAmount(compensation.getApprovedAmount());
        dto.setDeductible(compensation.getDeductible());
        dto.setCoverageAmount(compensation.getCoverageAmount());
        dto.setAmount(compensation.getAmount());
        dto.setApprovalDate(compensation.getApprovalDate());
        dto.setPaymentDate(compensation.getPaymentDate());
        dto.setStatus(compensation.getStatus());

        return dto;
    }
}