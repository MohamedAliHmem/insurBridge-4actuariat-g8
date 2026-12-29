package com.insurbridge.customercenter.myspace;

import com.insurbridge.customercenter.client.ClaimClient;
import com.insurbridge.customercenter.client.ClaimClient.ClaimView;
import com.insurbridge.customercenter.client.ClaimClient.NewClaim;
import com.insurbridge.customercenter.client.PaymentClient;
import com.insurbridge.customercenter.client.PaymentClient.PaymentView;
import com.insurbridge.customercenter.client.PolicyClient;
import com.insurbridge.customercenter.client.PolicyClient.PolicyView;
import com.insurbridge.customercenter.entity.Customer;
import com.insurbridge.customercenter.exception.AccountNotLinkedException;
import com.insurbridge.customercenter.repository.CustomerRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * Espace du client connecté.
 * Règle de sécurité : l'identifiant du client vient toujours du jeton, jamais de la requête.
 * Un client ne peut donc pas demander les données d'un autre en changeant un numéro.
 */
@Service
public class MySpaceService {

    private final CustomerRepository customers;
    private final PolicyClient policyClient;
    private final ClaimClient claimClient;
    private final PaymentClient paymentClient;

    public MySpaceService(CustomerRepository customers, PolicyClient policyClient,
                          ClaimClient claimClient, PaymentClient paymentClient) {
        this.customers = customers;
        this.policyClient = policyClient;
        this.claimClient = claimClient;
        this.paymentClient = paymentClient;
    }

    /** Relie le compte Keycloak à la fiche client par l'email, à condition que Keycloak l'ait vérifié. */
    public Customer currentCustomer(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (email == null || !Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))) {
            throw new AccountNotLinkedException("L'email de votre compte n'est pas vérifié.");
        }
        return customers.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new AccountNotLinkedException(
                        "Aucune fiche client n'est liée à votre compte. Contactez votre agent."));
    }

    public List<PolicyView> myPolicies(Jwt jwt) {
        return policyClient.findByCustomer(currentCustomer(jwt).getId());
    }

    public List<ClaimView> myClaims(Jwt jwt) {
        return claimClient.findByCustomer(currentCustomer(jwt).getId());
    }

    public List<PaymentView> myPayments(Jwt jwt) {
        return paymentClient.findByCustomer(currentCustomer(jwt).getId());
    }

    public ClaimView declareClaim(Jwt jwt, MyClaimRequest request) {
        Customer customer = currentCustomer(jwt);

        // Le contrat est cherché parmi ceux du client : celui d'un autre est introuvable
        PolicyView policy = policyClient.findByCustomer(customer.getId()).stream()
                .filter(p -> p.id().equals(request.policyId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Ce contrat ne vous appartient pas."));

        if (!"ACTIVE".equals(policy.status())) {
            throw new IllegalArgumentException("Seul un contrat actif permet de déclarer un sinistre.");
        }

        LocalDate incident = request.incidentDate();
        if (incident.isBefore(LocalDate.parse(policy.startDate()))
                || incident.isAfter(LocalDate.parse(policy.endDate()))) {
            throw new IllegalArgumentException("Votre contrat ne couvre pas la date de l'incident.");
        }

        return claimClient.create(new NewClaim(
                policy.id(), customer.getId(), policy.insuranceType(),
                request.description().trim(), request.claimedAmount(), incident.toString()));
    }
}
