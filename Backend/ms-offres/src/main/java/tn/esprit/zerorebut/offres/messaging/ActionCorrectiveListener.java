package tn.esprit.zerorebut.offres.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.esprit.zerorebut.offres.config.RabbitMQConfig;
import tn.esprit.zerorebut.offres.service.OffreService;

/**
 * Consomme les actions correctives envoyées par MS6 · Signalements.
 * Une erreur métier (offre inexistante, déjà suspendue...) est tracée sans renvoyer
 * le message dans la file, pour éviter une boucle infinie de réessais.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ActionCorrectiveListener {

    private final OffreService offreService;

    @RabbitListener(queues = RabbitMQConfig.FILE_ACTIONS_CORRECTIVES)
    public void recevoir(ActionCorrectiveMessage message) {
        log.info("Action corrective reçue : {} sur l'offre {} (signalement {})",
                message.typeAction(), message.idOffre(), message.idSignalement());
        if (message.idOffre() == null || message.typeAction() == null) {
            log.warn("Action corrective ignorée : idOffre ou typeAction manquant");
            return;
        }
        try {
            switch (message.typeAction()) {
                case "SUSPENDRE_OFFRE" -> offreService.suspendre(message.idOffre());
                case "DESACTIVER_OFFRE" -> offreService.desactiver(message.idOffre());
                default -> log.info("Type d'action {} non géré par MS2, ignoré", message.typeAction());
            }
        } catch (RuntimeException e) {
            log.warn("Action corrective {} sur l'offre {} impossible : {}",
                    message.typeAction(), message.idOffre(), e.getMessage());
        }
    }
}
