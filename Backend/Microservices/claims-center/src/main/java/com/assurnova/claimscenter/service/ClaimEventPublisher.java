package com.assurnova.claimscenter.service;

import com.assurnova.claimscenter.client.PolicyInfo;
import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.claimscenter.event.ClaimApprovedEvent;
import com.assurnova.claimscenter.event.ClaimSubmittedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class ClaimEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String submittedQueue;
    private final String approvedQueue;

    public ClaimEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${app.rabbitmq.claim-submitted-queue}") String submittedQueue,
            @Value("${app.rabbitmq.claim-approved-queue}") String approvedQueue) {
        this.rabbitTemplate = rabbitTemplate;
        this.submittedQueue = submittedQueue;
        this.approvedQueue = approvedQueue;
    }

    /** MS3 vers MS5 : demande l'analyse du risque. */
    public void publishClaimSubmitted(Claim claim) {
        send(submittedQueue, claim, new ClaimSubmittedEvent(
                UUID.randomUUID().toString(),
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                claim.getId(),
                claim.getCustomerId(),
                claim.getPolicyId(),
                claim.getSubmissionDate(),
                claim.getIncidentDate(),
                claim.getIncidentCity() == null ? "" : claim.getIncidentCity(),
                claim.getDescription(),
                claim.getClaimedAmount(),
                "TND"
        ));
    }

    /** MS3 vers MS4 : la franchise et le plafond viennent du contrat (MS2). */
    public void publishClaimApproved(Claim claim, PolicyInfo policy) {
        send(approvedQueue, claim, new ClaimApprovedEvent(
                UUID.randomUUID().toString(),
                claim.getId(),
                claim.getPolicyId(),
                claim.getCustomerId(),
                claim.getApprovedAmount(),
                policy.deductible(),
                policy.coverageAmount(),
                claim.getDecisionDate()
        ));
    }

    private void send(String queue, Claim claim, Object event) {
        rabbitTemplate.convertAndSend(queue, event);
        log.info("{} envoyé vers {} pour le sinistre {}",
                event.getClass().getSimpleName(), queue, claim.getId());
    }
}
