package com.assurnova.claimscenter.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Files utilisées par MS3. Elles sont durables : RabbitMQ les garde après un redémarrage. */
@Configuration
public class RabbitMQConfig {

    /** MS3 vers MS5 : un sinistre est déclaré. */
    @Bean
    public Queue claimSubmittedQueue(@Value("${app.rabbitmq.claim-submitted-queue}") String name) {
        return new Queue(name, true);
    }

    /** MS5 vers MS3 : le risque est calculé. */
    @Bean
    public Queue riskAssessmentCompletedQueue(@Value("${app.rabbitmq.risk-completed-queue}") String name) {
        return new Queue(name, true);
    }

    /** MS3 vers MS4 : un sinistre est approuvé. */
    @Bean
    public Queue claimApprovedQueue(@Value("${app.rabbitmq.claim-approved-queue}") String name) {
        return new Queue(name, true);
    }

    /** Messages en JSON : lisibles aussi bien par Java (MS4) que par Python (MS5). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
