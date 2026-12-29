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
public class DonEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(DonEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public DonEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener
    public void publier(DonAttribue evenement) {
        envoyer(DonAttribue.ROUTING_KEY, evenement);
    }

    @TransactionalEventListener
    public void publier(AttributionDonAnnulee evenement) {
        envoyer(AttributionDonAnnulee.ROUTING_KEY, evenement);
    }

    private void envoyer(String routingKey, Object evenement) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, evenement);
        } catch (AmqpException e) {
            log.error("RabbitMQ indisponible, événement non publié : {}", evenement, e);
        }
    }
}
