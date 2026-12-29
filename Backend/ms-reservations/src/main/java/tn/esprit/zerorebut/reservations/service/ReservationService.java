
package tn.esprit.zerorebut.reservations.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.zerorebut.reservations.client.OffresClient.OffreDto;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.domain.StatutReservation;
import tn.esprit.zerorebut.reservations.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.reservations.messaging.ReservationAnnulee;
import tn.esprit.zerorebut.reservations.messaging.ReservationConfirmee;
import tn.esprit.zerorebut.reservations.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PaniersService paniersService;
    private final ApplicationEventPublisher evenements;

    public ReservationService(
            ReservationRepository reservationRepository,
            PaniersService paniersService,
            ApplicationEventPublisher evenements) {
        this.reservationRepository = reservationRepository;
        this.paniersService = paniersService;
        this.evenements = evenements;
    }

    // Créer une réservation et retirer les paniers de l'offre (MS2)
    @Transactional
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

        // Champs gérés par le serveur : ne jamais les reprendre de la requête
        reservation.setIdReservation(null);
        reservation.setAnnulation(null);
        reservation.setIdCommercant(null);
        reservation.setPrixUnitaire(null);

        reservation.setIdClient(reservation.getIdClient().trim());

        if (reservation.getDateReservation() == null) {
            reservation.setDateReservation(LocalDateTime.now());
        }

        reservation.setDateExpiration(null);
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        // MS2 est appelé en dernier : s'il refuse, l'enregistrement est annulé
        Reservation enregistree = reservationRepository.save(reservation);
        OffreDto offre = paniersService.reserver(
                enregistree.getIdOffre(), enregistree.getQuantite());
        enregistree.setIdCommercant(offre.idCommercant());
        enregistree.setPrixUnitaire(offre.prixReduit());

        return enregistree;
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

    // Afficher les réservations où l'utilisateur est client ou commerçant
    public List<Reservation> afficherReservationsDe(String utilisateur) {
        return reservationRepository
                .findByIdClientOrIdCommercant(utilisateur, utilisateur);
    }

    // Rechercher une réservation par ID
    public Reservation rechercherReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Réservation introuvable"));
    }

    private Reservation verrouillerReservation(Long id) {
        return reservationRepository.findByIdReservation(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Réservation introuvable"));
    }

    // Confirmer une réservation
    @Transactional
    public Reservation confirmerReservation(Long id) {

        Reservation reservation = verrouillerReservation(id);

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut être confirmée");
        }

        reservation.setStatut(StatutReservation.CONFIRMEE);

        // MS5 prépare la collecte à la réception de cet événement
        evenements.publishEvent(new ReservationConfirmee(
                reservation.getIdReservation(),
                reservation.getIdClient(),
                reservation.getIdCommercant()));

        return reservationRepository.save(reservation);
    }

    // Expirer une réservation
    @Transactional
    public Reservation expirerReservation(Long id) {

        Reservation reservation = verrouillerReservation(id);

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new IllegalStateException(
                    "Seule une réservation en attente peut être expirée");
        }

        reservation.setStatut(StatutReservation.EXPIREE);
        reservation.setDateExpiration(LocalDateTime.now());

        Reservation enregistree = reservationRepository.save(reservation);
        paniersService.liberer(
                reservation.getIdOffre(), reservation.getQuantite());

        return enregistree;
    }

    // Supprimer une réservation
    @Transactional
    public void supprimerReservation(Long id) {

        Reservation reservation = verrouillerReservation(id);

        if (reservation.getAnnulation() != null
                || !reservation.getCommandes().isEmpty()) {
            throw new IllegalStateException(
                    "Impossible de supprimer une réservation "
                            + "qui possède une annulation ou une commande");
        }

        reservationRepository.delete(reservation);

        if (reservation.getStatut() == StatutReservation.CONFIRMEE) {
            evenements.publishEvent(new ReservationAnnulee(
                    id,
                    reservation.getIdClient(),
                    reservation.getIdCommercant()));
        }

        // Une réservation expirée a déjà rendu ses paniers
        if (reservation.getStatut() != StatutReservation.EXPIREE) {
            paniersService.liberer(
                    reservation.getIdOffre(), reservation.getQuantite());
        }
    }
}
