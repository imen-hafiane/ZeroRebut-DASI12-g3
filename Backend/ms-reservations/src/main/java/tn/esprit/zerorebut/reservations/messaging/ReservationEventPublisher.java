package tn.esprit.zerorebut.reservations.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import tn.esprit.zerorebut.reservations.config.RabbitMQConfig;

/** Envoie l'événement après le commit : un rollback n'envoie rien, une panne RabbitMQ ne bloque pas l'utilisateur. */
@Component
public class ReservationEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ReservationEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public ReservationEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener
    public void publier(ReservationConfirmee evenement) {
        envoyer(ReservationConfirmee.ROUTING_KEY, evenement);
    }

    @TransactionalEventListener
    public void publier(ReservationAnnulee evenement) {
        envoyer(ReservationAnnulee.ROUTING_KEY, evenement);
    }

    private void envoyer(String routingKey, Object evenement) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, evenement);
        } catch (AmqpException e) {
            log.error("RabbitMQ indisponible, événement non publié : {}", evenement, e);
        }
    }
}
