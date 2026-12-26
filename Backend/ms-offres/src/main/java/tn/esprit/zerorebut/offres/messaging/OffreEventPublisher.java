package tn.esprit.zerorebut.offres.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tn.esprit.zerorebut.offres.config.RabbitMQConfig;
import tn.esprit.zerorebut.offres.domain.Offre;

/**
 * Publication asynchrone des événements du MS2 sur RabbitMQ.
 * - L'événement part APRÈS le commit de la transaction : si l'opération échoue
 *   (rollback), aucun événement « fantôme » n'est envoyé.
 * - Si RabbitMQ est indisponible, l'opération métier n'est pas bloquée : l'erreur est tracée.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OffreEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publier(Offre offre, TypeEvenementOffre type) {
        OffreEvenement evenement = OffreEvenement.de(offre, type);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoyer(evenement);
                }
            });
        } else {
            envoyer(evenement);
        }
    }

    void envoyer(OffreEvenement evenement) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, evenement.type().routingKey(), evenement);
            log.info("Événement publié : {} (offre {})", evenement.type().routingKey(), evenement.idOffre());
        } catch (AmqpException e) {
            log.error("RabbitMQ indisponible, événement {} de l'offre {} non publié : {}",
                    evenement.type(), evenement.idOffre(), e.getMessage());
        }
    }
}
