package tn.esprit.zerorebut.reservations.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tn.esprit.zerorebut.reservations.domain.Commande;
import tn.esprit.zerorebut.reservations.domain.Paiement;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.exception.AccesException;
import tn.esprit.zerorebut.reservations.service.CommandeService;
import tn.esprit.zerorebut.reservations.service.PaiementService;
import tn.esprit.zerorebut.reservations.service.ReservationService;

import java.util.Arrays;

/**
 * Vérifie que l'utilisateur est concerné par la ressource demandée : client de la réservation,
 * commerçant de l'offre ou administrateur.
 * L'identité vient des en-têtes X-User-* posés par la gateway, qui supprime ceux envoyés par le client :
 * le port de ce service ne doit donc pas être accessible directement aux utilisateurs.
 */
@Component
public class ControleAcces {

    private final HttpServletRequest requete;
    private final ReservationService reservationService;
    private final CommandeService commandeService;
    private final PaiementService paiementService;

    public ControleAcces(HttpServletRequest requete,
                         ReservationService reservationService,
                         CommandeService commandeService,
                         PaiementService paiementService) {
        this.requete = requete;
        this.reservationService = reservationService;
        this.commandeService = commandeService;
        this.paiementService = paiementService;
    }

    public String idUtilisateur() {
        String id = requete.getHeader("X-User-Id");
        if (id == null || id.isBlank()) {
            throw new AccesException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié : passer par la gateway");
        }
        return id;
    }

    public boolean estAdmin() {
        String roles = requete.getHeader("X-User-Roles");
        return roles != null && Arrays.asList(roles.split(",")).contains("ROLE_ADMIN");
    }

    public void verifierReservation(Long id) {
        verifier(reservationService.rechercherReservation(id), false);
    }

    /** Opérations que le client ne peut pas faire lui-même. */
    public void verifierCommercantReservation(Long id) {
        verifier(reservationService.rechercherReservation(id), true);
    }

    public void verifierCommande(Long id) {
        verifier(commandeService.rechercherCommande(id).getReservation(), false);
    }

    public void verifierPaiement(Long id) {
        verifier(reservationDuPaiement(id), false);
    }

    public void verifierCommercantPaiement(Long id) {
        verifier(reservationDuPaiement(id), true);
    }

    private Reservation reservationDuPaiement(Long id) {
        Paiement paiement = paiementService.rechercherPaiement(id);
        Commande commande = paiement.getCommande();
        return commande == null ? null : commande.getReservation();
    }

    private void verifier(Reservation reservation, boolean commercantSeulement) {
        String utilisateur = idUtilisateur();
        if (estAdmin()) {
            return;
        }
        boolean autorise = reservation != null
                && (utilisateur.equals(reservation.getIdCommercant())
                || !commercantSeulement && utilisateur.equals(reservation.getIdClient()));
        if (!autorise) {
            throw new AccesException(HttpStatus.FORBIDDEN, "Accès refusé à cette ressource");
        }
    }
}
