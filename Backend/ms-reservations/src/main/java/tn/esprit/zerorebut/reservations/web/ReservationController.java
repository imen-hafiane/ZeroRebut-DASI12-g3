
package tn.esprit.zerorebut.reservations.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.zerorebut.reservations.domain.Annulation;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.service.AnnulationService;
import tn.esprit.zerorebut.reservations.service.ReservationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final AnnulationService annulationService;

    public ReservationController(
            ReservationService reservationService,
            AnnulationService annulationService) {
        this.reservationService = reservationService;
        this.annulationService = annulationService;
    }

    // Créer une réservation
    @PostMapping
    public ResponseEntity<?> creerReservation(
            @RequestBody(required = false) Reservation reservation) {
        try {
            if (reservation == null) {
                throw new IllegalArgumentException(
                        "Les informations de réservation sont obligatoires");
            }

            Reservation nouvelleReservation =
                    reservationService.creerReservation(reservation);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(nouvelleReservation);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Afficher les réservations d'un client
    @GetMapping
    public ResponseEntity<?> afficherReservations(
            @RequestParam String clientId) {

        if (clientId.isBlank()) {
            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            "L'identifiant du client est obligatoire"));
        }

        List<Reservation> reservations =
                reservationService.afficherReservationsParClient(
                        clientId.trim());

        return ResponseEntity.ok(reservations);
    }

    // Confirmer une réservation
    @PutMapping("/{id}/confirmer")
    public ResponseEntity<?> confirmerReservation(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    reservationService.confirmerReservation(id));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Expirer une réservation
    @PutMapping("/{id}/expirer")
    public ResponseEntity<?> expirerReservation(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    reservationService.expirerReservation(id));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Annuler une réservation
    @PutMapping("/{id}/annuler")
    public ResponseEntity<?> annulerReservation(
            @PathVariable Long id,
            @RequestBody(required = false) AnnulationRequest request) {
        try {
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

        } catch (IllegalStateException
                 | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Supprimer une réservation
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerReservation(
            @PathVariable Long id) {
        try {
            reservationService.supprimerReservation(id);
            return ResponseEntity.noContent().build();

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Données nécessaires pour enregistrer une annulation
    public record AnnulationRequest(
            String motif,
            String annulePar) {
    }
}
