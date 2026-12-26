package tn.esprit.zerorebut.offres.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import tn.esprit.zerorebut.offres.client.dto.ArticleStockDto;
import tn.esprit.zerorebut.offres.client.dto.ReservationStockRequest;

/**
 * Client OpenFeign vers MS1 · Stocks.
 * name = spring.application.name de MS1 : l'adresse réelle est résolue par Eureka (load balancing).
 */
@FeignClient(name = "ms-stocks", path = "/api/v1/stocks")
public interface StockClient {

    @GetMapping("/{id}")
    ArticleStockDto obtenirArticle(@PathVariable("id") Long idArticle);

    @PostMapping("/{id}/reserver-offre")
    ArticleStockDto reserverPourOffre(@PathVariable("id") Long idArticle,
                                      @RequestBody ReservationStockRequest request);

    @PostMapping("/{id}/liberer")
    ArticleStockDto liberer(@PathVariable("id") Long idArticle,
                            @RequestParam("quantite") Double quantite,
                            @RequestParam("motif") String motif);
}
