
package tn.esprit.zerorebut.reservations.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.zerorebut.reservations.domain.Commande;
import tn.esprit.zerorebut.reservations.domain.Paiement;
import tn.esprit.zerorebut.reservations.domain.ModePaiement;
import tn.esprit.zerorebut.reservations.service.CommandeService;
import tn.esprit.zerorebut.reservations.service.PaiementService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;
    private final PaiementService paiementService;

    public CommandeController(
            CommandeService commandeService,
            PaiementService paiementService) {
        this.commandeService = commandeService;
        this.paiementService = paiementService;
    }

    // Créer une commande liée à une réservation
    @PostMapping
    public ResponseEntity<?> creerCommande(
            @RequestBody(required = false) Commande commande,
            @RequestParam(required = false) Long reservationId) {

        try {
            if (commande == null) {
                throw new IllegalArgumentException(
                        "Les informations de la commande sont obligatoires");
            }

            if (reservationId == null) {
                throw new IllegalArgumentException(
                        "L'identifiant de la réservation est obligatoire");
            }

            Commande nouvelleCommande =
                    commandeService.creerCommande(
                            commande, reservationId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(nouvelleCommande);

        } catch (IllegalArgumentException
                 | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Afficher toutes les commandes
    @GetMapping
    public List<Commande> afficherCommandes() {
        return commandeService.afficherCommandes();
    }

    // Rechercher une commande par ID
    @GetMapping("/{id}")
    public ResponseEntity<?> rechercherCommande(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    commandeService.rechercherCommande(id));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Confirmer une commande
    @PutMapping("/{id}/confirmer")
    public ResponseEntity<?> confirmerCommande(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    commandeService.confirmerCommande(id));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Annuler une commande
    @PutMapping("/{id}/annuler")
    public ResponseEntity<?> annulerCommande(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    commandeService.annulerCommande(id));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Terminer une commande
    @PutMapping("/{id}/terminer")
    public ResponseEntity<?> terminerCommande(
            @PathVariable Long id) {
        try {
            return ResponseEntity.ok(
                    commandeService.terminerCommande(id));

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Supprimer une commande
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerCommande(
            @PathVariable Long id) {
        try {
            commandeService.supprimerCommande(id);
            return ResponseEntity.noContent().build();

        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }

    // Payer une commande sur place
    @PostMapping("/{id}/paiement")
    public ResponseEntity<?> payerCommande(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal montant,
            @RequestParam(required = false) ModePaiement mode) {
        try {
            if (montant == null || mode == null) {
                throw new IllegalArgumentException(
                        "Le montant et le mode de paiement sont obligatoires");
            }

            Paiement paiement = paiementService.payerCommande(
                    id, montant, mode);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(paiement);

        } catch (IllegalStateException
                 | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("message", e.getMessage()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", e.getMessage()));
        }
    }
}
