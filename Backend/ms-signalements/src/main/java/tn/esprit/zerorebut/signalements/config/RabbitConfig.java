package tn.esprit.zerorebut.signalements.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.event.TransactionalEventListener;
import tn.esprit.zerorebut.signalements.event.EvenementSignalement;

@Slf4j
@Configuration
@ConditionalOnProperty(name = "signalements.rabbitmq.enabled", havingValue = "true")
public class RabbitConfig {

    @Bean
    TopicExchange evenements() {
        return new TopicExchange("zerorebut.events");
    }

    @Bean
    Jackson2JsonMessageConverter json(ObjectMapper mapper) {
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    Publication publication(RabbitTemplate rabbit, TopicExchange exchange) {
        return new Publication(rabbit, exchange);
    }

    record Publication(RabbitTemplate rabbit, TopicExchange exchange) {

        @TransactionalEventListener
        public void publier(EvenementSignalement evenement) {
            String cle = evenement.getClass().getSimpleName();
            try {
                rabbit.convertAndSend(exchange.getName(), cle, evenement);
            } catch (AmqpException ex) {
                log.error("Publication de {} impossible après validation de la transaction", cle, ex);
            }
        }
    }
}
