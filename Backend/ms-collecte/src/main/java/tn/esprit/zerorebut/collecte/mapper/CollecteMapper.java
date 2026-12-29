package tn.esprit.zerorebut.collecte.mapper;

import tn.esprit.zerorebut.collecte.domain.Collecte;
import tn.esprit.zerorebut.collecte.domain.TypeCollecte;
import tn.esprit.zerorebut.collecte.dto.Contrats;

public final class CollecteMapper {
    private CollecteMapper() {}

    public static Contrats.Vue versVue(Collecte c) {
        return new Contrats.Vue(c.id, c.type, c.type == TypeCollecte.COMMANDE ? c.referenceExterne : null,
                c.type == TypeCollecte.DON ? c.referenceExterne : null, c.creneau == null ? null : c.creneau.id,
                c.idBeneficiaire, c.idCommercant, c.statut,
                c.creneau == null ? null : c.creneau.dateDebut, c.creneau == null ? null : c.creneau.dateFin);
    }
}
