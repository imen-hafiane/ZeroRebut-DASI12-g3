package tn.esprit.zerorebut.signalements.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "ms-offres")
public interface OffresClient {
    @PutMapping("/api/offres/{id}/suspendre")
    void suspendre(@PathVariable("id") Long idOffre);
}
