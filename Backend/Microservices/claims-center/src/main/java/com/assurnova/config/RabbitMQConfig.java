
package com.assurnova.claimscenter.config;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${app.rabbitmq.claim-approved-queue:claim.approved.queue}")
    private String queueName;

    @Bean
    public Queue claimApprovedQueue() {
        return new Queue(queueName, true);
    }
}
