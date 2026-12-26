package tn.esprit.zerorebut.offres.messaging;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tn.esprit.zerorebut.offres.domain.Offre;

import java.math.BigDecimal;
import java.net.ConnectException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Hors transaction, l'événement part immédiatement sur l'exchange commun. */
@ExtendWith(MockitoExtension.class)
class OffreEventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;
    @InjectMocks
    private OffreEventPublisher publisher;

    private Offre offre() {
        return Offre.builder().idOffre(1L).idCommercant("c1").titre("Panier")
                .prixInitial(new BigDecimal("12")).prixReduit(new BigDecimal("4"))
                .dateExpiration(LocalDateTime.now().plusDays(1)).build();
    }

    @Test
    @DisplayName("Publie sur zerorebut.events avec la routing key offre.publiee")
    void publie_avecRoutingKey() {
        publisher.publier(offre(), TypeEvenementOffre.OFFRE_PUBLIEE);

        verify(rabbitTemplate).convertAndSend(eq("zerorebut.events"), eq("offre.publiee"),
                argThat((OffreEvenement e) -> e.idOffre() == 1L && e.type() == TypeEvenementOffre.OFFRE_PUBLIEE));
    }

    @Test
    @DisplayName("RabbitMQ en panne : aucune exception remontée au métier")
    void rabbitIndisponible_nePropagePas() {
        doThrow(new AmqpConnectException(new ConnectException("refused")))
                .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

        assertThatCode(() -> publisher.publier(offre(), TypeEvenementOffre.OFFRE_SUSPENDUE))
                .doesNotThrowAnyException();
    }
}
