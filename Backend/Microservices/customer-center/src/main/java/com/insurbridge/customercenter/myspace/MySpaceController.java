package com.insurbridge.customercenter.myspace;

import com.insurbridge.customercenter.client.ClaimClient.ClaimView;
import com.insurbridge.customercenter.client.PaymentClient.PaymentView;
import com.insurbridge.customercenter.client.PolicyClient.PolicyView;
import com.insurbridge.customercenter.entity.Customer;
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
@RestController
@RequestMapping("/api/me")
public class MySpaceController {

    private final MySpaceService service;

    public MySpaceController(MySpaceService service) {
        this.service = service;
    }

    @GetMapping
    public Customer me(@AuthenticationPrincipal Jwt jwt) {
        return service.currentCustomer(jwt);
    }

    @GetMapping("/policies")
    public List<PolicyView> policies(@AuthenticationPrincipal Jwt jwt) {
        return service.myPolicies(jwt);
    }

    @GetMapping("/claims")
    public List<ClaimView> claims(@AuthenticationPrincipal Jwt jwt) {
        return service.myClaims(jwt);
    }

    @PostMapping("/claims")
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimView declareClaim(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MyClaimRequest request) {
        return service.declareClaim(jwt, request);
    }

    @GetMapping("/payments")
    public List<PaymentView> payments(@AuthenticationPrincipal Jwt jwt) {
        return service.myPayments(jwt);
    }
}
