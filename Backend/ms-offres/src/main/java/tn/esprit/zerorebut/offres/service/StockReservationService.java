package tn.esprit.zerorebut.offres.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tn.esprit.zerorebut.offres.client.StockClient;
import tn.esprit.zerorebut.offres.client.dto.ReservationStockRequest;
import tn.esprit.zerorebut.offres.domain.LignePanier;
import tn.esprit.zerorebut.offres.domain.Offre;
import tn.esprit.zerorebut.offres.exception.RegleMetierException;
import tn.esprit.zerorebut.offres.exception.ServiceIndisponibleException;

import java.util.ArrayList;
import java.util.List;

/**
 * Communication synchrone MS2 -> MS1 (OpenFeign).
 * - Publication : réserve dans MS1 les produits de toutes les lignes du panier.
 *   Si une ligne échoue, les lignes déjà réservées sont libérées (compensation),
 *   pour ne jamais laisser du stock bloqué dans MS1.
 * - Désactivation : libère les produits des paniers non vendus.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockReservationService {

    private static final String AUTEUR = "ms-offres";

    private final StockClient stockClient;

    public void reserverProduits(Offre offre) {
        int nombrePaniers = offre.getPanier().getQuantite();
        List<LignePanier> reservees = new ArrayList<>();
        for (LignePanier ligne : offre.getPanier().getLignes()) {
            double quantite = (double) ligne.getQuantite() * nombrePaniers;
            try {
                stockClient.reserverPourOffre(ligne.getIdProduit(), new ReservationStockRequest(
                        quantite, reference(offre), "Publication de l'offre « " + offre.getTitre() + " »", AUTEUR,
                        offre.getIdCommercant()));
                reservees.add(ligne);
                log.info("MS1 : {} unité(s) du produit {} réservée(s) pour l'offre {}",
                        quantite, ligne.getIdProduit(), offre.getIdOffre());
            } catch (FeignException e) {
                compenser(offre, reservees, nombrePaniers);
                throw traduire(e, ligne.getIdProduit());
            }
        }
    }

    /** Libère les produits des paniers encore disponibles (non vendus). */
    public void libererProduits(Offre offre, int paniersNonVendus) {
        if (paniersNonVendus <= 0) {
            return;
        }
        for (LignePanier ligne : offre.getPanier().getLignes()) {
            double quantite = (double) ligne.getQuantite() * paniersNonVendus;
            try {
                stockClient.liberer(ligne.getIdProduit(), quantite, "Désactivation de l'offre " + reference(offre));
                log.info("MS1 : {} unité(s) du produit {} libérée(s)", quantite, ligne.getIdProduit());
            } catch (FeignException e) {
                // On ne bloque pas le commerçant : l'écart est tracé pour correction manuelle dans MS1
                log.error("MS1 : échec de libération du produit {} ({} unités) pour l'offre {} : {}",
                        ligne.getIdProduit(), quantite, offre.getIdOffre(), e.getMessage());
            }
        }
    }

    private void compenser(Offre offre, List<LignePanier> reservees, int nombrePaniers) {
        for (LignePanier ligne : reservees) {
            try {
                stockClient.liberer(ligne.getIdProduit(), (double) ligne.getQuantite() * nombrePaniers,
                        "Annulation : publication de l'offre " + reference(offre) + " échouée");
                log.warn("Compensation : produit {} libéré après échec de publication", ligne.getIdProduit());
            } catch (FeignException e) {
                log.error("Compensation impossible pour le produit {} : {}", ligne.getIdProduit(), e.getMessage());
            }
        }
    }

    private RuntimeException traduire(FeignException e, Long idProduit) {
        return switch (e.status()) {
            case 404 -> new RegleMetierException("Le produit " + idProduit + " n'existe pas dans le stock (MS1)");
            case 400, 409, 422 -> new RegleMetierException("Stock insuffisant dans MS1 pour le produit " + idProduit
                    + ", lot bloqué ou produit d'un autre commerçant");
            default -> new ServiceIndisponibleException("Le service Stocks (MS1) est indisponible, réessayez plus tard", e);
        };
    }

    private String reference(Offre offre) {
        return "OFFRE-" + offre.getIdOffre();
    }
}
