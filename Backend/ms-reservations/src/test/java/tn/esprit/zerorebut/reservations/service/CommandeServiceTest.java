package tn.esprit.zerorebut.reservations.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.zerorebut.reservations.domain.Commande;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.domain.StatutReservation;
import tn.esprit.zerorebut.reservations.repository.CommandeRepository;
import tn.esprit.zerorebut.reservations.repository.ReservationRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock CommandeRepository commandes;
    @Mock ReservationRepository reservations;
    @InjectMocks CommandeService service;

    @Test
    void leMontantVientDuPrixDeLOffreEtNonDuClient() {
        Reservation reservation = new Reservation();
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setQuantite(2);
        reservation.setPrixUnitaire(new BigDecimal("4.500"));
        when(reservations.findById(1L)).thenReturn(Optional.of(reservation));
        when(commandes.save(any(Commande.class))).thenAnswer(i -> i.getArgument(0));

        Commande commande = new Commande();
        commande.setNumeroCommande("CMD-1");
        commande.setMontantTotal(new BigDecimal("0.001"));

        assertThat(service.creerCommande(commande, 1L).getMontantTotal()).isEqualByComparingTo("9");
    }
}
