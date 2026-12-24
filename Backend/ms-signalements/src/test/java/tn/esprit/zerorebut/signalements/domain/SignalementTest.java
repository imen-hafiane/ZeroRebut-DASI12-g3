package tn.esprit.zerorebut.signalements.domain;

import org.junit.jupiter.api.Test;
import tn.esprit.zerorebut.signalements.exception.RegleMetierException;

import static org.assertj.core.api.Assertions.*;

class SignalementTest {
    private final Signalement signalement = new Signalement("client", 8L, 6L, 3L,
            TypeSignalement.PRODUIT_PERIME, "Date dépassée", null);

    @Test
    void figeLeDossierDesLeDebutDeLexamen() {
        assertThat(signalement.getStatut()).isEqualTo(StatutSignalement.SOUMIS);
        assertThat(signalement.getPriorite()).isEqualTo(Priorite.MOYENNE);
        signalement.modifier("Photo de la date", Priorite.ELEVEE);
        signalement.examiner();
        assertThat(signalement.getStatut()).isEqualTo(StatutSignalement.EN_COURS);
        assertThatThrownBy(() -> signalement.modifier("Autre", null)).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> signalement.ajouterPreuve("https://example.org/a.jpg", "image/jpeg"))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> signalement.supprimerPreuve(1L)).isInstanceOf(RegleMetierException.class);
        assertThat(signalement.getPriorite()).isEqualTo(Priorite.ELEVEE);
    }

    @Test
    void rejetDefinitifSansActionCorrective() {
        var traitement = signalement.traiter("admin", Decision.REJETE, "Photo non pertinente");
        assertThat(signalement.getStatut()).isEqualTo(StatutSignalement.REJETE);
        assertThatThrownBy(() -> signalement.traiter("admin", Decision.ACCEPTE, null))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> traitement.demander(TypeAction.BLOQUER_LOT, 1L, "Contrôle"))
                .isInstanceOf(RegleMetierException.class);
        assertThat(signalement.getTraitements()).containsExactly(traitement);
    }

    @Test
    void seuleUneActionEnEchecPeutEtreRedemandee() {
        var traitement = signalement.traiter("admin", Decision.ACCEPTE, null);
        var action = traitement.demander(TypeAction.BLOQUER_LOT, 2L, "Vérifier");
        assertThat(action.getStatut()).isEqualTo(StatutAction.DEMANDEE);
        assertThatThrownBy(() -> traitement.demander(TypeAction.BLOQUER_LOT, 2L, "Doublon"))
                .isInstanceOf(RegleMetierException.class);
        action.confirmerExecution(false);
        var nouvelle = traitement.demander(TypeAction.BLOQUER_LOT, 2L, "Réessayer");
        nouvelle.confirmerExecution(true);
        assertThatThrownBy(() -> nouvelle.confirmerExecution(false)).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> traitement.demander(TypeAction.AUCUNE_ACTION, null, "Incompatible"))
                .isInstanceOf(RegleMetierException.class);
        assertThat(traitement.getActions()).extracting(ActionCorrective::getStatut)
                .containsExactly(StatutAction.ECHOUEE, StatutAction.EXECUTEE);
    }
}
