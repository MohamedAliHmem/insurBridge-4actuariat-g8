
package com.assurnova.paymentsservice.messaging;

import com.assurnova.paymentsservice.dto.ClaimApprovedEvent;
import com.assurnova.paymentsservice.service.CompensationEventService;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ClaimApprovedListener {

    private final CompensationEventService compensationEventService;

    public ClaimApprovedListener(
            CompensationEventService compensationEventService) {
        this.compensationEventService = compensationEventService;
    }

    @RabbitListener(queues = "${app.rabbitmq.claim-approved-queue}")
    public void handleClaimApproved(ClaimApprovedEvent event) {

        System.out.println(
                "Événement ClaimApproved reçu : "
                        + event.getEventId());

        compensationEventService.processClaimApproved(event);

        System.out.println(
                "Traitement de l'événement terminé.");
    }
}
