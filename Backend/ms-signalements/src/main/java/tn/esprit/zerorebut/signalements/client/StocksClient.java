package tn.esprit.zerorebut.signalements.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "ms-stocks")
public interface StocksClient {
    @PutMapping("/api/lots/{id}/bloquer")
    void bloquer(@PathVariable("id") Long idLot);
}
