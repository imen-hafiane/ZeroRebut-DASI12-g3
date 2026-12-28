
package tn.esprit.zerorebut.reservations.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.zerorebut.reservations.domain.Paiement;
import tn.esprit.zerorebut.reservations.domain.StatutPaiement;
import tn.esprit.zerorebut.reservations.service.PaiementService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    // Afficher tous les paiements
    @GetMapping
    public List<Paiement> afficherPaiements() {
        return paiementService.afficherPaiements();
    }

    // Rechercher un paiement par ID
    @GetMapping("/{id}")
    public ResponseEntity<?> rechercherPaiement(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    paiementService.rechercherPaiement(id));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Modifier le statut d'un paiement
    @PutMapping("/{id}/statut")
    public ResponseEntity<?> modifierStatutPaiement(
            @PathVariable Long id,
            @RequestParam StatutPaiement statut) {

        try {
            Paiement paiement =
                    paiementService.modifierStatutPaiement(id, statut);

            return ResponseEntity.ok(paiement);

        } catch (IllegalStateException
                 | IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }

    // Supprimer un paiement
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerPaiement(
            @PathVariable Long id) {

        try {
            paiementService.supprimerPaiement(id);
            return ResponseEntity.noContent().build();

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}
