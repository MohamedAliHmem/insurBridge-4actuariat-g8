package com.assurnova.paymentsservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    /** Même déclaration que dans MS3 : MS4 peut démarrer avant lui. */
    @Bean
    public Queue claimApprovedQueue(@Value("${app.rabbitmq.claim-approved-queue}") String name) {
        return new Queue(name, true);
    }

    /** MS3 envoie ClaimApproved en JSON. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
