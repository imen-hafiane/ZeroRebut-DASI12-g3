package tn.esprit.zerorebut.collecte.config;

import tn.esprit.zerorebut.collecte.domain.Collecte;
import tn.esprit.zerorebut.collecte.domain.EvenementSortant;
import tn.esprit.zerorebut.collecte.domain.TypeCollecte;
import tn.esprit.zerorebut.collecte.repository.Collectes;
import tn.esprit.zerorebut.collecte.repository.Evenements;
import tn.esprit.zerorebut.collecte.service.CollecteService;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@ConditionalOnProperty(name="ms5.messaging", havingValue="true")
class Messagerie {
    static final String EXCHANGE = "zerorebut.events";
    static final String FILE = "ms5.collecte.entrees";
    private final CollecteService service;
    private final Evenements evenements;
    private final Collectes collectes;
    private final RabbitTemplate rabbit;
    private final ObjectMapper json;

    Messagerie(CollecteService service, Evenements evenements, Collectes collectes, RabbitTemplate rabbit, ObjectMapper json) {
        this.service = service;
        this.evenements = evenements;
        this.collectes = collectes;
        this.rabbit = rabbit;
        this.json = json;
    }

    @Bean
    Declarables topologie() {
        var exchange = new TopicExchange(EXCHANGE);
        var entrees = QueueBuilder.durable(FILE).deadLetterExchange("").deadLetterRoutingKey(FILE + ".erreurs").build();
        return new Declarables(exchange, entrees, QueueBuilder.durable(FILE + ".erreurs").build(),
                BindingBuilder.bind(entrees).to(exchange).with("ReservationConfirmee"),
                BindingBuilder.bind(entrees).to(exchange).with("DonAttribue"),
                BindingBuilder.bind(entrees).to(exchange).with("ReservationAnnulee"),
                BindingBuilder.bind(entrees).to(exchange).with("AttributionDonAnnulee"));
    }

    @RabbitListener(queues=FILE)
    void recevoir(Message message) throws Exception {
        JsonNode donnees = json.readTree(message.getBody());
        String evenement = message.getMessageProperties().getReceivedRoutingKey();
        switch (evenement) {
            case "ReservationConfirmee" -> preparer(TypeCollecte.COMMANDE, "idReservation", donnees);
            case "DonAttribue" -> preparer(TypeCollecte.DON, "idAttributionDon", donnees);
            case "ReservationAnnulee" ->
                    service.annulerParReference(TypeCollecte.COMMANDE, identifiant(donnees, "idReservation"));
            case "AttributionDonAnnulee" ->
                    service.annulerParReference(TypeCollecte.DON, identifiant(donnees, "idAttributionDon"));
            default -> throw new IllegalArgumentException("Événement inconnu : " + evenement);
        }
    }

    private void preparer(TypeCollecte type, String reference, JsonNode donnees) {
        service.preparer(type, identifiant(donnees, reference),
                utilisateur(donnees, "idBeneficiaire"), utilisateur(donnees, "idCommercant"));
    }

    private long identifiant(JsonNode corps, String champ) {
        JsonNode n = corps.path(champ);
        if (!n.isIntegralNumber() || !n.canConvertToLong() || n.longValue() <= 0)
            throw new IllegalArgumentException("Identifiant invalide : " + champ);
        return n.longValue();
    }

    /** Identifiant Keycloak (sub) : du texte, pas un nombre. */
    private String utilisateur(JsonNode corps, String champ) {
        JsonNode n = corps.path(champ);
        if (!n.isTextual() || n.textValue().isBlank() || n.textValue().length() > 64)
            throw new IllegalArgumentException("Identifiant invalide : " + champ);
        return n.textValue();
    }

    // La transaction métier persiste l'événement. Un acquittement RabbitMQ autorise sa suppression.
    @Scheduled(fixedDelay = 5000)
    void envoyer() {
        for (EvenementSortant e : evenements.findTop50ByOrderByIdAsc()) {
            try {
                Collecte c = collectes.findById(e.idCollecte).orElseThrow();
                var corps = new LinkedHashMap<String,Object>();
                corps.put("eventId", "ms5-" + e.id);
                corps.put("typeEvenement", e.nom);
                corps.put("dateEvenement", e.dateEvenement);
                corps.put("idCollecte", c.id);
                corps.put("idBeneficiaire", c.idBeneficiaire);
                corps.put("idCommercant", c.idCommercant);
                corps.put(c.type == TypeCollecte.COMMANDE ? "idReservation" : "idAttributionDon", c.referenceExterne);
                var message = MessageBuilder.withBody(json.writeValueAsBytes(corps))
                        .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                        .setDeliveryMode(MessageDeliveryMode.PERSISTENT).setMessageId("ms5-" + e.id).build();
                var confirmation = new CorrelationData(UUID.randomUUID().toString());
                rabbit.send(EXCHANGE, e.nom, message, confirmation);
                if (!confirmation.getFuture().get(5, TimeUnit.SECONDS).isAck()) return;
                evenements.deleteById(e.id);
            } catch (InterruptedException interrompu) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception indisponible) {
                LoggerFactory.getLogger(Messagerie.class).warn("Envoi différé de l’événement {}", e.id, indisponible);
                return;
            }
        }
    }
}
