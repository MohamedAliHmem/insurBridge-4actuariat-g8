package com.assurnova.claimscenter.service;

import com.assurnova.claimscenter.event.RiskAssessmentCompletedEvent;
import com.assurnova.claimscenter.repository.ClaimRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** MS5 vers MS3 : enregistre le score dans le dossier. Recevoir deux fois le message ne change rien. */
@Component
public class RiskAssessmentListener {

    private static final Logger log = LoggerFactory.getLogger(RiskAssessmentListener.class);

    private final ClaimRepository claimRepository;

    public RiskAssessmentListener(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @RabbitListener(queues = "${app.rabbitmq.risk-completed-queue}")
    public void onRiskAssessmentCompleted(RiskAssessmentCompletedEvent event) {
        int updated = claimRepository.updateRisk(event.claimId(), event.riskScore(), event.riskLevel());
        if (updated == 0) {
            // Une erreur remettrait le message dans la file sans fin : on l'ignore
            log.warn("Risque reçu pour un sinistre inconnu : {}", event.claimId());
            return;
        }
        log.info("Risque reçu pour le sinistre {} : {} ({})",
                event.claimId(), event.riskScore(), event.riskLevel());
    }
}
