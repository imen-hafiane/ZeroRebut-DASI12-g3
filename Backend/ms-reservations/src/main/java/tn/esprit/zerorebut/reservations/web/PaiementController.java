
package tn.esprit.zerorebut.reservations.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.esprit.zerorebut.reservations.domain.Paiement;
import tn.esprit.zerorebut.reservations.domain.StatutPaiement;
import tn.esprit.zerorebut.reservations.service.PaiementService;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementService paiementService;
    private final ControleAcces acces;

    public PaiementController(PaiementService paiementService, ControleAcces acces) {
        this.paiementService = paiementService;
        this.acces = acces;
    }

    // Afficher mes paiements (client ou commerçant), ou tous pour un ADMIN
    @GetMapping
    public List<Paiement> afficherPaiements() {
        String utilisateur = acces.idUtilisateur();
        return acces.estAdmin()
                ? paiementService.afficherPaiements()
                : paiementService.afficherPaiementsDe(utilisateur);
    }

    // Rechercher un paiement par ID
    @GetMapping("/{id}")
    public ResponseEntity<?> rechercherPaiement(
            @PathVariable Long id) {
        acces.verifierPaiement(id);
        return ResponseEntity.ok(
                paiementService.rechercherPaiement(id));
    }

    // Modifier le statut d'un paiement
    @PutMapping("/{id}/statut")
    public ResponseEntity<?> modifierStatutPaiement(
            @PathVariable Long id,
            @RequestParam StatutPaiement statut) {
        acces.verifierCommercantPaiement(id);
        Paiement paiement =
                paiementService.modifierStatutPaiement(id, statut);

        return ResponseEntity.ok(paiement);
    }

    // Supprimer un paiement
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerPaiement(
            @PathVariable Long id) {
        acces.verifierCommercantPaiement(id);
        paiementService.supprimerPaiement(id);
        return ResponseEntity.noContent().build();
    }
}
