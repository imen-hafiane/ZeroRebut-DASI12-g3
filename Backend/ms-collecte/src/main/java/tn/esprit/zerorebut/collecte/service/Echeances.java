package tn.esprit.zerorebut.collecte.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class Echeances {
    private final CollecteService service;
    Echeances(CollecteService service) { this.service = service; }

    @Scheduled(fixedDelay = 30000)
    void marquerAbsences() { service.cloreCreneaux(); }
}
