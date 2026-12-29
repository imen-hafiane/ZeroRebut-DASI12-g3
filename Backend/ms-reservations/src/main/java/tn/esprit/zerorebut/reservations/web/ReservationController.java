
package tn.esprit.zerorebut.reservations.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.zerorebut.reservations.domain.Annulation;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.exception.AccesException;
import tn.esprit.zerorebut.reservations.service.AnnulationService;
import tn.esprit.zerorebut.reservations.service.ReservationService;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final AnnulationService annulationService;
    private final ControleAcces acces;

    public ReservationController(
            ReservationService reservationService,
            AnnulationService annulationService,
            ControleAcces acces) {
        this.reservationService = reservationService;
        this.annulationService = annulationService;
        this.acces = acces;
    }

    // Créer une réservation
    @PostMapping
    public ResponseEntity<?> creerReservation(
            @RequestBody(required = false) Reservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Les informations de réservation sont obligatoires");
        }

        // Seul un ADMIN peut réserver au nom d'un autre client
        String utilisateur = acces.idUtilisateur();
        if (!acces.estAdmin()) {
            reservation.setIdClient(utilisateur);
        }

        Reservation nouvelleReservation =
                reservationService.creerReservation(reservation);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nouvelleReservation);
    }

    // Afficher mes réservations (client ou commerçant) ; un ADMIN voit tout ou filtre par client
    @GetMapping
    public ResponseEntity<?> afficherReservations(
            @RequestParam(required = false) String clientId) {
        String utilisateur = acces.idUtilisateur();

        if (clientId == null || clientId.isBlank()) {
            return ResponseEntity.ok(acces.estAdmin()
                    ? reservationService.afficherReservations()
                    : reservationService.afficherReservationsDe(utilisateur));
        }

        if (!acces.estAdmin() && !clientId.trim().equals(utilisateur)) {
            throw new AccesException(HttpStatus.FORBIDDEN,
                    "Accès refusé aux réservations d'un autre client");
        }

        return ResponseEntity.ok(
                reservationService.afficherReservationsParClient(
                        clientId.trim()));
    }

    // Confirmer une réservation
    @PutMapping("/{id}/confirmer")
    public ResponseEntity<?> confirmerReservation(
            @PathVariable Long id) {
        acces.verifierReservation(id);
        return ResponseEntity.ok(
                reservationService.confirmerReservation(id));
    }

    // Expirer une réservation
    @PutMapping("/{id}/expirer")
    public ResponseEntity<?> expirerReservation(
            @PathVariable Long id) {
        acces.verifierCommercantReservation(id);
        return ResponseEntity.ok(
                reservationService.expirerReservation(id));
    }

    // Annuler une réservation
    @PutMapping("/{id}/annuler")
    public ResponseEntity<?> annulerReservation(
            @PathVariable Long id,
            @RequestBody(required = false) AnnulationRequest request) {
        acces.verifierReservation(id);
        if (request == null) {
            throw new IllegalArgumentException(
                    "Les informations d'annulation sont obligatoires");
        }

        Annulation annulation =
                annulationService.annulerReservation(
                        id,
                        request.motif(),
                        request.annulePar());

        return ResponseEntity.ok(annulation);
    }

    // Supprimer une réservation
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerReservation(
            @PathVariable Long id) {
        acces.verifierReservation(id);
        reservationService.supprimerReservation(id);
        return ResponseEntity.noContent().build();
    }

    // Données nécessaires pour enregistrer une annulation
    public record AnnulationRequest(
            String motif,
            String annulePar) {
    }
}
