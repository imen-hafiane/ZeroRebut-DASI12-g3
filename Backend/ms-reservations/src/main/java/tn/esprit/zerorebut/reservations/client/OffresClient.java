package tn.esprit.zerorebut.reservations.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

/** Client OpenFeign vers MS2 · Offres (adresse résolue par Eureka). */
@FeignClient(name = "ms-offres", path = "/api/offres")
public interface OffresClient {

    @PutMapping("/{id}/reserver")
    OffreDto reserver(@PathVariable("id") Long idOffre, @RequestBody QuantiteRequest request);

    @PutMapping("/{id}/liberer")
    OffreDto liberer(@PathVariable("id") Long idOffre, @RequestBody QuantiteRequest request);

    /** Champs de l'offre utiles à MS3 (les autres sont ignorés). */
    record OffreDto(String idCommercant, BigDecimal prixReduit) {
    }

    record QuantiteRequest(Integer quantite) {
    }
}
