
package com.assurnova.claimscenter.service;

import com.assurnova.claimscenter.entity.Claim;
import com.assurnova.paymentsservice.dto.ClaimApprovedEvent;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ClaimEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.claim-approved-queue:claim.approved.queue}")
    private String queueName;

    public ClaimEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishClaimApproved(Claim claim) {

        BigDecimal amount = claim.getClaimedAmount();

        ClaimApprovedEvent event = new ClaimApprovedEvent(
                UUID.randomUUID().toString(),
                claim.getId(),
                claim.getPolicyId(),
                claim.getCustomerId(),
                amount,
                BigDecimal.ZERO,
                amount,
                LocalDateTime.now()
        );

        rabbitTemplate.convertAndSend("", queueName, event);

        System.out.println(
                "Événement ClaimApproved envoyé pour le sinistre : "
                        + claim.getId()
        );
    }
}
