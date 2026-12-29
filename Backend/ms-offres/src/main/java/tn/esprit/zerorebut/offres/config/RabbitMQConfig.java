package tn.esprit.zerorebut.offres.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topologie RabbitMQ du MS2 (voir Documentation/evenements-rabbitmq.md).
 * - Exchange topic commun à tous les microservices : zerorebut.events
 * - File du MS2 pour les actions correctives envoyées par MS6
 * Les déclarations sont idempotentes : chaque service peut déclarer l'exchange.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "zerorebut.events";
    public static final String FILE_ACTIONS_CORRECTIVES = "ms-offres.actions-correctives";
    public static final String RK_ACTION_CORRECTIVE = "signalement.action-corrective";

    @Bean
    public TopicExchange zerorebutExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue fileActionsCorrectives() {
        return QueueBuilder.durable(FILE_ACTIONS_CORRECTIVES).build();
    }

    @Bean
    public Binding bindingActionsCorrectives(Queue fileActionsCorrectives, TopicExchange zerorebutExchange) {
        return BindingBuilder.bind(fileActionsCorrectives).to(zerorebutExchange).with(RK_ACTION_CORRECTIVE);
    }

    /** Messages en JSON (dates ISO grâce à l'ObjectMapper de Spring Boot), utilisé en envoi et en réception. */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
