package tn.esprit.zerorebut.reservations.service;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import tn.esprit.zerorebut.reservations.client.OffresClient;
import tn.esprit.zerorebut.reservations.client.OffresClient.OffreDto;
import tn.esprit.zerorebut.reservations.client.OffresClient.QuantiteRequest;
import tn.esprit.zerorebut.reservations.exception.ServiceIndisponibleException;

/**
 * Communication synchrone MS3 -> MS2 : réserve ou libère les paniers d'une offre.
 * À appeler dans une transaction : si MS2 refuse, la modification locale est annulée.
 */
@Service
public class PaniersService {

    private static final Logger log = LoggerFactory.getLogger(PaniersService.class);

    private final OffresClient offresClient;

    public PaniersService(OffresClient offresClient) {
        this.offresClient = offresClient;
    }

    public OffreDto reserver(Long idOffre, Integer quantite) {
        try {
            return offresClient.reserver(idOffre, new QuantiteRequest(quantite));
        } catch (FeignException e) {
            if (e.status() == 404) {
                throw new IllegalArgumentException("Offre introuvable");
            }
            if (e.status() == 400 || e.status() == 409) {
                throw new IllegalStateException("Offre indisponible ou quantité insuffisante");
            }
            throw new ServiceIndisponibleException("Le service des offres est indisponible", e);
        }
    }

    public void liberer(Long idOffre, Integer quantite) {
        try {
            offresClient.liberer(idOffre, new QuantiteRequest(quantite));
        } catch (FeignException e) {
            if (e.status() == 404) {
                log.warn("Offre {} supprimée : aucun panier à libérer", idOffre);
                return;
            }
            throw new ServiceIndisponibleException("Le service des offres est indisponible", e);
        }
    }
}
