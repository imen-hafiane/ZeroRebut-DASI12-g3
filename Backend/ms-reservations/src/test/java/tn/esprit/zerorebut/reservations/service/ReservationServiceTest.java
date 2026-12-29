package tn.esprit.zerorebut.reservations.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import tn.esprit.zerorebut.reservations.client.OffresClient.OffreDto;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.domain.StatutReservation;
import tn.esprit.zerorebut.reservations.messaging.ReservationConfirmee;
import tn.esprit.zerorebut.reservations.repository.ReservationRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock ReservationRepository repository;
    @Mock PaniersService paniers;
    @Mock ApplicationEventPublisher evenements;
    @InjectMocks ReservationService service;

    Reservation reservation;

    @BeforeEach
    void preparer() {
        reservation = new Reservation();
        reservation.setIdClient("client-1");
        reservation.setIdOffre(7L);
        reservation.setQuantite(2);
    }

    @Test
    void creerRetireLesPaniersEtRetientLeCommercant() {
        when(repository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));
        when(paniers.reserver(7L, 2)).thenReturn(new OffreDto("commercant-1", new BigDecimal("4.500")));

        Reservation creee = service.creerReservation(reservation);

        assertThat(creee.getIdCommercant()).isEqualTo("commercant-1");
        assertThat(creee.getPrixUnitaire()).isEqualByComparingTo("4.5");
        assertThat(creee.getStatut()).isEqualTo(StatutReservation.EN_ATTENTE);
    }

    @Test
    void creerIgnoreLIdentifiantFourniParLeClient() {
        reservation.setIdReservation(99L);
        when(repository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));
        when(paniers.reserver(7L, 2)).thenReturn(new OffreDto("commercant-1", new BigDecimal("4.500")));

        assertThat(service.creerReservation(reservation).getIdReservation()).isNull();
    }

    @Test
    void creerEchoueSiLOffreEstEpuisee() {
        when(repository.save(any(Reservation.class))).thenAnswer(i -> i.getArgument(0));
        when(paniers.reserver(7L, 2)).thenThrow(new IllegalStateException("Offre indisponible"));

        assertThatThrownBy(() -> service.creerReservation(reservation))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void confirmerPrevientLaCollecte() {
        reservation.setIdReservation(1L);
        reservation.setIdCommercant("commercant-1");
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        when(repository.findByIdReservation(1L)).thenReturn(Optional.of(reservation));

        service.confirmerReservation(1L);

        verify(evenements).publishEvent(new ReservationConfirmee(1L, "client-1", "commercant-1"));
    }

    @Test
    void expirerLibereLesPaniers() {
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        when(repository.findByIdReservation(1L)).thenReturn(Optional.of(reservation));

        service.expirerReservation(1L);

        verify(paniers).liberer(7L, 2);
    }

    @Test
    void supprimerUneReservationExpireeNeLiberePasDeuxFois() {
        reservation.setStatut(StatutReservation.EXPIREE);
        when(repository.findByIdReservation(1L)).thenReturn(Optional.of(reservation));

        service.supprimerReservation(1L);

        verify(paniers, never()).liberer(any(), any());
    }
}
