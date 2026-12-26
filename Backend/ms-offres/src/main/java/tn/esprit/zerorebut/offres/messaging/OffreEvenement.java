package tn.esprit.zerorebut.offres.messaging;

import tn.esprit.zerorebut.offres.domain.Offre;
import tn.esprit.zerorebut.offres.domain.StatutOffre;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Message JSON publié sur zerorebut.events à chaque changement important d'une offre. */
public record OffreEvenement(
        TypeEvenementOffre type,
        Long idOffre,
        String idCommercant,
        String titre,
        BigDecimal prixReduit,
        Integer quantiteDisponible,
        StatutOffre statut,
        LocalDateTime dateExpiration,
        LocalDateTime dateEvenement
) {

    public static OffreEvenement de(Offre offre, TypeEvenementOffre type) {
        return new OffreEvenement(type, offre.getIdOffre(), offre.getIdCommercant(), offre.getTitre(),
                offre.getPrixReduit(), offre.getQuantiteDisponible(), offre.getStatut(),
                offre.getDateExpiration(), LocalDateTime.now());
    }
}
