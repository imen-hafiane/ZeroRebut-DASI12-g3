package tn.esprit.zerorebut.msdons.service;

import feign.FeignException;
import org.springframework.stereotype.Service;
import tn.esprit.zerorebut.msdons.client.StockClient;
import tn.esprit.zerorebut.msdons.client.StockClient.ReservationStockRequest;
import tn.esprit.zerorebut.msdons.entity.Don;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.exception.ServiceIndisponibleException;

/**
 * Communication synchrone MS4 -> MS1.
 * Un don lié à un article (idArticleStock) retire sa quantité du stock tant qu'il n'est pas annulé.
 * À appeler dans une transaction : si MS1 refuse, la modification locale est annulée.
 */
@Service
public class StockDonService {

    private final StockClient stockClient;

    public StockDonService(StockClient stockClient) {
        this.stockClient = stockClient;
    }

    /** Quantité que ce don doit retirer du stock de MS1. */
    public int quantiteRetenue(Don don) {
        return don.getIdArticleStock() == null || don.getStatut() == StatutDon.ANNULE ? 0 : don.getQuantite();
    }

    /** Réserve ou libère la différence entre l'ancienne et la nouvelle quantité retenue. */
    public void ajuster(Don don, int ancienne, int nouvelle) {
        if (ancienne == nouvelle) {
            return;
        }
        String reference = "DON-" + don.getId();
        try {
            if (nouvelle > ancienne) {
                stockClient.reserverPourDon(don.getIdArticleStock(), new ReservationStockRequest(
                        (double) (nouvelle - ancienne), reference, "Don « " + don.getTitre() + " »", "ms-dons",
                        don.getDonateurId()));
            } else {
                stockClient.liberer(don.getIdArticleStock(), (double) (ancienne - nouvelle),
                        "Don annulé ou réduit : " + reference);
            }
        } catch (FeignException e) {
            if (e.status() == 404) {
                throw new IllegalStateException("Article de stock introuvable : " + don.getIdArticleStock());
            }
            if (e.status() == 400) {
                throw new IllegalStateException("Stock insuffisant, lot bloqué ou article d'un autre commerçant");
            }
            throw new ServiceIndisponibleException("Le service des stocks est indisponible", e);
        }
    }
}
