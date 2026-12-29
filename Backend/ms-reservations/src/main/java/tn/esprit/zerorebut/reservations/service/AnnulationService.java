
package tn.esprit.zerorebut.reservations.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.zerorebut.reservations.domain.Annulation;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.domain.StatutCommande;
import tn.esprit.zerorebut.reservations.domain.StatutReservation;
import tn.esprit.zerorebut.reservations.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.reservations.messaging.ReservationAnnulee;
import tn.esprit.zerorebut.reservations.repository.AnnulationRepository;
import tn.esprit.zerorebut.reservations.repository.ReservationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnulationService {

    private final AnnulationRepository annulationRepository;
    private final ReservationRepository reservationRepository;
    private final PaniersService paniersService;
    private final ApplicationEventPublisher evenements;

    public AnnulationService(
            AnnulationRepository annulationRepository,
            ReservationRepository reservationRepository,
            PaniersService paniersService,
            ApplicationEventPublisher evenements) {
        this.annulationRepository = annulationRepository;
        this.reservationRepository = reservationRepository;
        this.paniersService = paniersService;
        this.evenements = evenements;
    }

    // Annuler une réservation
    @Transactional
    public Annulation annulerReservation(
            Long reservationId,
            String motif,
            String annulePar) {

        if (reservationId == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de la réservation est obligatoire");
        }

        Reservation reservation = reservationRepository
                .findByIdReservation(reservationId)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Réservation introuvable"));

        if (reservation.getStatut() == StatutReservation.ANNULEE
                || reservation.getAnnulation() != null) {
            throw new IllegalStateException(
                    "Cette réservation est déjà annulée");
        }

        if (reservation.getStatut() == StatutReservation.EXPIREE) {
            throw new IllegalStateException(
                    "Impossible d'annuler une réservation expirée");
        }

        if (reservation.getStatut() != StatutReservation.EN_ATTENTE
                && reservation.getStatut()
                != StatutReservation.CONFIRMEE) {
            throw new IllegalStateException(
                    "Cette réservation ne peut pas être annulée");
        }

        // Paniers déjà payés et remis : ils ne doivent pas revenir en vente
        if (reservation.getCommandes().stream()
                .anyMatch(c -> c.getStatut() == StatutCommande.TERMINEE)) {
            throw new IllegalStateException(
                    "Impossible d'annuler une réservation dont une commande est terminée");
        }

        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException(
                    "Le motif d'annulation est obligatoire");
        }

        if (annulePar == null || annulePar.isBlank()) {
            throw new IllegalArgumentException(
                    "La personne qui annule est obligatoire");
        }

        Annulation annulation = new Annulation();
        annulation.setDateAnnulation(LocalDateTime.now());
        annulation.setMotif(motif.trim());
        annulation.setAnnulePar(annulePar.trim());

        Annulation annulationEnregistree =
                annulationRepository.save(annulation);

        // MS5 n'a préparé une collecte que si la réservation était confirmée
        if (reservation.getStatut() == StatutReservation.CONFIRMEE) {
            evenements.publishEvent(new ReservationAnnulee(
                    reservation.getIdReservation(),
                    reservation.getIdClient(),
                    reservation.getIdCommercant()));
        }

        reservation.setAnnulation(annulationEnregistree);
        reservation.setStatut(StatutReservation.ANNULEE);

        reservationRepository.save(reservation);
        paniersService.liberer(
                reservation.getIdOffre(), reservation.getQuantite());

        return annulationEnregistree;
    }

    // Afficher toutes les annulations
    public List<Annulation> afficherAnnulations() {
        return annulationRepository.findAll();
    }

    // Rechercher une annulation par ID
    public Annulation rechercherAnnulation(Long id) {
        return annulationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Annulation introuvable"));
    }
}
