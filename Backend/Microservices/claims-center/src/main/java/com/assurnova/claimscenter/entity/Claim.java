package com.assurnova.claimscenter.entity;

import com.assurnova.claimscenter.enums.ClaimStatus;
import com.assurnova.claimscenter.enums.ClaimType;
import com.assurnova.claimscenter.enums.RiskLevel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims")
@DynamicUpdate // n'écrit que les colonnes modifiées : le score de MS5 n'est pas écrasé
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String claimReference;

    @Column(nullable = false)
    private Long policyId;

    @Column(nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimType claimType;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal claimedAmount;

    private LocalDate incidentDate;

    @Column(length = 80)
    private String incidentCity;

    private LocalDateTime submissionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    // Analyse de MS5 : vide tant que le résultat n'est pas arrivé
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    // Décision du gestionnaire
    @Column(precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    private String decidedBy;

    private LocalDateTime decisionDate;
}
