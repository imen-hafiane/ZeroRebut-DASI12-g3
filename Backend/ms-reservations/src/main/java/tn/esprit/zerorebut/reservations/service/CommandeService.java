
package tn.esprit.zerorebut.reservations.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.zerorebut.reservations.domain.Commande;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.domain.StatutCommande;
import tn.esprit.zerorebut.reservations.domain.StatutPaiement;
import tn.esprit.zerorebut.reservations.domain.StatutReservation;
import tn.esprit.zerorebut.reservations.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.reservations.repository.CommandeRepository;
import tn.esprit.zerorebut.reservations.repository.ReservationRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommandeService {

    private final CommandeRepository commandeRepository;
    private final ReservationRepository reservationRepository;

    public CommandeService(
            CommandeRepository commandeRepository,
            ReservationRepository reservationRepository) {
        this.commandeRepository = commandeRepository;
        this.reservationRepository = reservationRepository;
    }

    // Créer une commande liée à une réservation
    @Transactional
    public Commande creerCommande(
            Commande commande, Long reservationId) {

        if (commande == null) {
            throw new IllegalArgumentException(
                    "Les informations de la commande sont obligatoires");
        }

        if (reservationId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation est obligatoire");
        }

        if (commande.getNumeroCommande() == null
                || commande.getNumeroCommande().isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de commande est obligatoire");
        }

        Reservation reservation = reservationRepository
                .findById(reservationId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Réservation introuvable"));

        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new IllegalStateException(
                    "Seule une réservation confirmée peut générer une commande");
        }

        // Montant calculé ici : celui envoyé par le client est ignoré
        if (reservation.getPrixUnitaire() == null) {
            throw new IllegalStateException(
                    "Prix inconnu : cette réservation est à refaire");
        }
        commande.setMontantTotal(reservation.getPrixUnitaire()
                .multiply(BigDecimal.valueOf(reservation.getQuantite())));

        // Identifiant généré par la base : ne jamais le reprendre de la requête
        commande.setIdCommande(null);
        commande.setNumeroCommande(
                commande.getNumeroCommande().trim());

        if (commande.getDateCommande() == null) {
            commande.setDateCommande(LocalDateTime.now());
        }

        commande.setReservation(reservation);
        commande.setStatut(StatutCommande.EN_ATTENTE);

        return commandeRepository.save(commande);
    }

    // Afficher toutes les commandes
    public List<Commande> afficherCommandes() {
        return commandeRepository.findAll();
    }

    // Afficher les commandes où l'utilisateur est client ou commerçant
    public List<Commande> afficherCommandesDe(String utilisateur) {
        return commandeRepository.findByUtilisateur(utilisateur);
    }

    // Rechercher une commande par ID
    public Commande rechercherCommande(Long id) {
        return commandeRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Commande introuvable"));
    }

    // Confirmer une commande
    @Transactional
    public Commande confirmerCommande(Long id) {
        Commande commande = rechercherCommande(id);

        if (commande.getStatut() != StatutCommande.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une commande en attente peut être confirmée");
        }

        commande.setStatut(StatutCommande.CONFIRMEE);

        return commandeRepository.save(commande);
    }

    // Annuler une commande
    @Transactional
    public Commande annulerCommande(Long id) {
        Commande commande = rechercherCommande(id);

        if (commande.getStatut() != StatutCommande.EN_ATTENTE
                && commande.getStatut() != StatutCommande.CONFIRMEE) {
            throw new IllegalStateException(
                    "Cette commande ne peut plus être annulée");
        }

        if (commande.getPaiement() != null
                && commande.getPaiement().getStatut()
                == StatutPaiement.PAYE) {
            throw new IllegalStateException(
                    "Impossible d'annuler une commande déjà payée");
        }

        commande.setStatut(StatutCommande.ANNULEE);

        return commandeRepository.save(commande);
    }

    // Terminer une commande
    @Transactional
    public Commande terminerCommande(Long id) {
        Commande commande = rechercherCommande(id);

        if (commande.getStatut() != StatutCommande.CONFIRMEE) {
            throw new IllegalStateException(
                    "Seule une commande confirmée peut être terminée");
        }

        commande.setStatut(StatutCommande.TERMINEE);

        return commandeRepository.save(commande);
    }

    // Supprimer une commande
    @Transactional
    public void supprimerCommande(Long id) {
        Commande commande = rechercherCommande(id);

        if (commande.getPaiement() != null) {
            throw new IllegalStateException(
                    "Impossible de supprimer une commande qui possède un paiement");
        }

        if (commande.getStatut() == StatutCommande.TERMINEE
                || commande.getStatut() == StatutCommande.ANNULEE) {
            throw new IllegalStateException(
                    "Impossible de supprimer une commande terminée ou annulée");
        }

        commandeRepository.delete(commande);
    }
}
