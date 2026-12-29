package tn.esprit.zerorebut.msdons.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/** Client OpenFeign vers MS1 · Stocks (adresse résolue par Eureka). */
@FeignClient(name = "ms-stocks", path = "/api/v1/stocks")
public interface StockClient {

    @PostMapping("/{id}/reserver-don")
    void reserverPourDon(@PathVariable("id") Long idArticle, @RequestBody ReservationStockRequest request);

    @PostMapping("/{id}/liberer")
    void liberer(@PathVariable("id") Long idArticle,
                 @RequestParam("quantite") Double quantite,
                 @RequestParam("motif") String motif);

    record ReservationStockRequest(Double quantite, String referenceExterne, String motif, String auteur,
                                   String idCommercant) {
    }
}
