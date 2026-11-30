package com.assurnova.paymentsservice.controller;

import com.assurnova.paymentsservice.dto.PaymentRequestDTO;
import com.assurnova.paymentsservice.dto.PaymentResponseDTO;
import com.assurnova.paymentsservice.entity.Payment;
import com.assurnova.paymentsservice.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "Gestion des paiements")
public class PaymentController {

    @Value("${server.port}")
    private String serverPort;

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Créer un paiement")
    @ApiResponse(responseCode = "201", description = "Paiement créé")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponseDTO createPayment(
            @Valid @RequestBody PaymentRequestDTO dto) {

        Payment payment = new Payment();
        payment.setPolicyId(dto.getPolicyId());
        payment.setCustomerId(dto.getCustomerId());
        payment.setAmount(dto.getAmount());
        payment.setDueDate(dto.getDueDate());
        payment.setPaymentMethod(dto.getPaymentMethod());

        return convertToDTO(paymentService.createPayment(payment));
    }

    @Operation(summary = "Lister tous les paiements")
    @ApiResponse(responseCode = "200", description = "Liste des paiements")
    @GetMapping
    public ResponseEntity<List<PaymentResponseDTO>> getAllPayments() {

        List<PaymentResponseDTO> payments = paymentService.getAllPayments()
                .stream()
                .map(this::convertToDTO)
                .toList();

        return ResponseEntity.ok()
                .header("X-Service-Instance", serverPort)
                .body(payments);
    }

    @Operation(summary = "Récupérer un paiement par ID")
    @ApiResponse(responseCode = "200", description = "Paiement trouvé")
    @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    @GetMapping("/{id}")
    public PaymentResponseDTO getPaymentById(@PathVariable Long id) {
        return convertToDTO(paymentService.getPaymentById(id));
    }

    @Operation(summary = "Paiements d'un client")
    @ApiResponse(responseCode = "200", description = "Liste des paiements du client")
    @GetMapping("/customer/{customerId}")
    public List<PaymentResponseDTO> getPaymentsByCustomer(
            @PathVariable Long customerId) {

        return paymentService.getPaymentsByCustomer(customerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Operation(summary = "Changer le statut d'un paiement")
    @ApiResponse(responseCode = "200", description = "Statut mis à jour")
    @ApiResponse(responseCode = "404", description = "Paiement introuvable")
    @ApiResponse(responseCode = "409", description = "Transition de statut invalide")
    @PatchMapping("/{id}/status")
    public PaymentResponseDTO updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return convertToDTO(
                paymentService.updateStatus(id, status));
    }

    private PaymentResponseDTO convertToDTO(Payment payment) {

        PaymentResponseDTO dto = new PaymentResponseDTO();

        dto.setId(payment.getId());
        dto.setPaymentReference(payment.getPaymentReference());
        dto.setPolicyId(payment.getPolicyId());
        dto.setCustomerId(payment.getCustomerId());
        dto.setAmount(payment.getAmount());
        dto.setDueDate(payment.getDueDate());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setStatus(payment.getStatus());

        return dto;
    }
}