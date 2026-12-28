
package tn.esprit.zerorebut.reservations.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.domain.StatutReservation;
import tn.esprit.zerorebut.reservations.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService(
            ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    // Créer une réservation
    public Reservation creerReservation(Reservation reservation) {

        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Les informations de réservation sont obligatoires");
        }

        if (reservation.getQuantite() == null
                || reservation.getQuantite() <= 0) {
            throw new IllegalArgumentException(
                    "La quantité doit être supérieure à zéro");
        }

        if (reservation.getIdClient() == null
                || reservation.getIdClient().isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant du client est obligatoire");
        }

        if (reservation.getIdOffre() == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'offre est obligatoire");
        }

        reservation.setIdClient(reservation.getIdClient().trim());

        if (reservation.getDateReservation() == null) {
            reservation.setDateReservation(LocalDateTime.now());
        }

        reservation.setDateExpiration(null);
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        return reservationRepository.save(reservation);
    }

    // Afficher toutes les réservations
    public List<Reservation> afficherReservations() {
        return reservationRepository.findAll();
    }

    // Afficher les réservations d'un client
    public List<Reservation> afficherReservationsParClient(
            String clientId) {
        return reservationRepository.findByIdClient(clientId);
    }

    // Rechercher une réservation par ID
    public Reservation rechercherReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Réservation introuvable"));
    }

    // Confirmer une réservation
    @Transactional
    public Reservation confirmerReservation(Long id) {

        Reservation reservation = rechercherReservation(id);

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut être confirmée");
        }

        reservation.setStatut(StatutReservation.CONFIRMEE);

        return reservationRepository.save(reservation);
    }

    // Expirer une réservation
    @Transactional
    public Reservation expirerReservation(Long id) {

        Reservation reservation = rechercherReservation(id);

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut être expirée");
        }

        reservation.setStatut(StatutReservation.EXPIREE);
        reservation.setDateExpiration(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }

    // Supprimer une réservation
    @Transactional
    public void supprimerReservation(Long id) {

        Reservation reservation = rechercherReservation(id);

        if (reservation.getAnnulation() != null
                || !reservation.getCommandes().isEmpty()) {
            throw new IllegalStateException(
                    "Impossible de supprimer une réservation "
                            + "qui possède une annulation ou une commande");
        }

        reservationRepository.delete(reservation);
    }
}
