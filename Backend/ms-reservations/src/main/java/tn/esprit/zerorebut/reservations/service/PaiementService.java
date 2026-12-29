
package tn.esprit.zerorebut.reservations.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.zerorebut.reservations.domain.Commande;
import tn.esprit.zerorebut.reservations.domain.Paiement;
import tn.esprit.zerorebut.reservations.domain.ModePaiement;
import tn.esprit.zerorebut.reservations.domain.StatutCommande;
import tn.esprit.zerorebut.reservations.domain.StatutPaiement;
import tn.esprit.zerorebut.reservations.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.reservations.repository.CommandeRepository;
import tn.esprit.zerorebut.reservations.repository.PaiementRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaiementService {

    private final PaiementRepository paiementRepository;
    private final CommandeRepository commandeRepository;

    public PaiementService(
            PaiementRepository paiementRepository,
            CommandeRepository commandeRepository) {
        this.paiementRepository = paiementRepository;
        this.commandeRepository = commandeRepository;
    }

    // Afficher tous les paiements
    public List<Paiement> afficherPaiements() {
        return paiementRepository.findAll();
    }

    // Afficher les paiements où l'utilisateur est client ou commerçant
    public List<Paiement> afficherPaiementsDe(String utilisateur) {
        return paiementRepository.findByUtilisateur(utilisateur);
    }

    // Rechercher un paiement par son ID
    public Paiement rechercherPaiement(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Paiement introuvable"));
    }

    // Modifier le statut d'un paiement
    @Transactional
    public Paiement modifierStatutPaiement(
            Long id, StatutPaiement nouveauStatut) {

        Paiement paiement = rechercherPaiement(id);

        if (nouveauStatut == null) {
            throw new IllegalArgumentException(
                    "Le nouveau statut est obligatoire");
        }

        if (paiement.getStatut() != StatutPaiement.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seul un paiement en attente peut être modifié");
        }

        if (nouveauStatut != StatutPaiement.PAYE
                && nouveauStatut != StatutPaiement.ANNULE) {
            throw new IllegalArgumentException(
                    "Statut de paiement invalide");
        }

        paiement.setStatut(nouveauStatut);

        return paiementRepository.save(paiement);
    }

    // Supprimer un paiement
    @Transactional
    public void supprimerPaiement(Long id) {

        Paiement paiement = rechercherPaiement(id);

        if (paiement.getStatut() == StatutPaiement.PAYE) {
            throw new IllegalStateException(
                    "Impossible de supprimer un paiement déjà payé");
        }

        Commande commande = paiement.getCommande();

        if (commande != null) {
            commande.setPaiement(null);
            paiement.setCommande(null);
            commandeRepository.save(commande);
        }

        paiementRepository.delete(paiement);
    }

    // Payer une commande sur place
    @Transactional
    public Paiement payerCommande(
            Long commandeId,
            BigDecimal montant,
            ModePaiement mode) {

        Commande commande = commandeRepository.findById(commandeId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Commande introuvable"));

        if (commande.getStatut() != StatutCommande.CONFIRMEE) {
            throw new IllegalStateException(
                    "Seule une commande confirmée peut être payée");
        }

        if (commande.getPaiement() != null) {
            throw new IllegalStateException(
                    "Cette commande possède déjà un paiement");
        }

        if (montant == null
                || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Montant invalide");
        }

        if (commande.getMontantTotal() == null
                || montant.compareTo(commande.getMontantTotal()) != 0) {
            throw new IllegalArgumentException(
                    "Le montant doit correspondre au total de la commande");
        }

        if (mode == null) {
            throw new IllegalArgumentException(
                    "Mode de paiement obligatoire");
        }

        Paiement paiement = new Paiement();

        paiement.setCommande(commande);
        paiement.setMontant(montant);
        paiement.setMode(mode);
        paiement.setStatut(StatutPaiement.PAYE);
        paiement.setDatePaiement(LocalDateTime.now());

        // Après le paiement, la commande devient TERMINEE
        commande.setStatut(StatutCommande.TERMINEE);
        commandeRepository.save(commande);

        return paiementRepository.save(paiement);
    }
}
