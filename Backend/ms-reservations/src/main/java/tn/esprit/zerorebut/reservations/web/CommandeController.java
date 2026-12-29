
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

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService commandeService;
    private final PaiementService paiementService;
    private final ControleAcces acces;

    public CommandeController(
            CommandeService commandeService,
            PaiementService paiementService,
            ControleAcces acces) {
        this.commandeService = commandeService;
        this.paiementService = paiementService;
        this.acces = acces;
    }

    // Créer une commande liée à une réservation
    @PostMapping
    public ResponseEntity<?> creerCommande(
            @RequestBody(required = false) Commande commande,
            @RequestParam(required = false) Long reservationId) {
        if (commande == null) {
            throw new IllegalArgumentException(
                    "Les informations de la commande sont obligatoires");
        }

        if (reservationId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation est obligatoire");
        }

        acces.verifierReservation(reservationId);

        Commande nouvelleCommande =
                commandeService.creerCommande(
                        commande, reservationId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(nouvelleCommande);
    }

    // Afficher mes commandes (client ou commerçant), ou toutes pour un ADMIN
    @GetMapping
    public List<Commande> afficherCommandes() {
        String utilisateur = acces.idUtilisateur();
        return acces.estAdmin()
                ? commandeService.afficherCommandes()
                : commandeService.afficherCommandesDe(utilisateur);
    }

    // Rechercher une commande par ID
    @GetMapping("/{id}")
    public ResponseEntity<?> rechercherCommande(
            @PathVariable Long id) {
        acces.verifierCommande(id);
        return ResponseEntity.ok(
                commandeService.rechercherCommande(id));
    }

    // Confirmer une commande
    @PutMapping("/{id}/confirmer")
    public ResponseEntity<?> confirmerCommande(
            @PathVariable Long id) {
        acces.verifierCommande(id);
        return ResponseEntity.ok(
                commandeService.confirmerCommande(id));
    }

    // Annuler une commande
    @PutMapping("/{id}/annuler")
    public ResponseEntity<?> annulerCommande(
            @PathVariable Long id) {
        acces.verifierCommande(id);
        return ResponseEntity.ok(
                commandeService.annulerCommande(id));
    }

    // Terminer une commande
    @PutMapping("/{id}/terminer")
    public ResponseEntity<?> terminerCommande(
            @PathVariable Long id) {
        acces.verifierCommande(id);
        return ResponseEntity.ok(
                commandeService.terminerCommande(id));
    }

    // Supprimer une commande
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerCommande(
            @PathVariable Long id) {
        acces.verifierCommande(id);
        commandeService.supprimerCommande(id);
        return ResponseEntity.noContent().build();
    }

    // Payer une commande sur place
    @PostMapping("/{id}/paiement")
    public ResponseEntity<?> payerCommande(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal montant,
            @RequestParam(required = false) ModePaiement mode) {
        acces.verifierCommande(id);
        if (montant == null || mode == null) {
            throw new IllegalArgumentException(
                    "Le montant et le mode de paiement sont obligatoires");
        }

        Paiement paiement = paiementService.payerCommande(
                id, montant, mode);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paiement);
    }
}
