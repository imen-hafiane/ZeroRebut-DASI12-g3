package tn.esprit.zerorebut.msdons.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tn.esprit.zerorebut.msdons.config.RabbitMQConfig;

/** Envoie l'événement après le commit : un rollback n'envoie rien, une panne RabbitMQ ne bloque pas l'utilisateur. */
@Component
public class DonAttribuePublisher {

    private static final Logger log = LoggerFactory.getLogger(DonAttribuePublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public DonAttribuePublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener
    public void publier(DonAttribue evenement) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, DonAttribue.ROUTING_KEY, evenement);
        } catch (AmqpException e) {
            log.error("RabbitMQ indisponible, événement non publié : {}", evenement, e);
        }
    }
}
