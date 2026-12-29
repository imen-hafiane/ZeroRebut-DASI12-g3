package tn.esprit.zerorebut.offres.messaging;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.zerorebut.offres.exception.RegleMetierException;
import tn.esprit.zerorebut.offres.service.OffreService;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActionCorrectiveListenerTest {

    @Mock
    private OffreService offreService;
    @InjectMocks
    private ActionCorrectiveListener listener;

    @Test
    @DisplayName("SUSPENDRE_OFFRE -> suspend l'offre")
    void suspendre() {
        listener.recevoir(new ActionCorrectiveMessage(5L, "SUSPENDRE_OFFRE", 1L, "Produit périmé"));
        verify(offreService).suspendre(1L);
    }

    @Test
    @DisplayName("DESACTIVER_OFFRE -> désactive l'offre")
    void desactiver() {
        listener.recevoir(new ActionCorrectiveMessage(5L, "DESACTIVER_OFFRE", 1L, "Fraude"));
        verify(offreService).desactiver(1L);
    }

    @Test
    @DisplayName("Type inconnu -> ignoré")
    void typeInconnu() {
        listener.recevoir(new ActionCorrectiveMessage(5L, "AVERTIR_COMMERCANT", 1L, null));
        verifyNoInteractions(offreService);
    }

    @Test
    @DisplayName("Erreur métier -> tracée, pas d'exception (pas de boucle de réessais)")
    void erreurMetier() {
        when(offreService.suspendre(anyLong())).thenThrow(new RegleMetierException("déjà suspendue"));

        assertThatCode(() -> listener.recevoir(new ActionCorrectiveMessage(5L, "SUSPENDRE_OFFRE", 1L, null)))
                .doesNotThrowAnyException();
    }
}
