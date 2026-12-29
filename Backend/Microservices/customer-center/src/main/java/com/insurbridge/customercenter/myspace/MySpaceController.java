package com.insurbridge.customercenter.myspace;

import com.insurbridge.customercenter.client.ClaimClient.ClaimView;
import com.insurbridge.customercenter.client.PaymentClient.PaymentView;
import com.insurbridge.customercenter.client.PolicyClient.PolicyView;
import com.insurbridge.customercenter.entity.Customer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Espace du client connecté : « me » désigne toujours le propriétaire du jeton. */
@Tag(name = "Espace client", description = "Données du client connecté, identifié par son jeton (rôle CLIENT)")
@RestController
@RequestMapping("/api/me")
public class MySpaceController {

    private final MySpaceService service;

    public MySpaceController(MySpaceService service) {
        this.service = service;
    }

    @Operation(summary = "Ma fiche client", description = "La fiche est trouvée avec l'email du jeton.")
    @ApiResponse(responseCode = "200", description = "Fiche du client connecté")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @GetMapping
    public Customer me(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.currentCustomer(jwt);
    }

    @Operation(summary = "Mes contrats", description = "Lus dans MS2 avec OpenFeign.")
    @ApiResponse(responseCode = "200", description = "Contrats du client connecté")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @GetMapping("/policies")
    public List<PolicyView> policies(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.myPolicies(jwt);
    }

    @Operation(summary = "Mes sinistres", description = "Lus dans MS3 avec OpenFeign.")
    @ApiResponse(responseCode = "200", description = "Sinistres du client connecté")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @GetMapping("/claims")
    public List<ClaimView> claims(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.myClaims(jwt);
    }

    @Operation(summary = "Déclarer un sinistre", description = "Le contrat doit appartenir au client, être actif et couvrir la date de l'incident.")
    @ApiResponse(responseCode = "201", description = "Sinistre déclaré")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @PostMapping("/claims")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimView declareClaim(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MyClaimRequest request) {
        return service.declareClaim(jwt, request);
    }

    @Operation(summary = "Mes paiements", description = "Lus dans MS4 avec OpenFeign.")
    @ApiResponse(responseCode = "200", description = "Paiements du client connecté")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "503", ref = "#/components/responses/Unavailable")
    @GetMapping("/payments")
    public List<PaymentView> payments(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return service.myPayments(jwt);
    }
}
