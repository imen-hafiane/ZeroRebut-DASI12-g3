package tn.esprit.zerorebut.reservations.web;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import tn.esprit.zerorebut.reservations.domain.Reservation;
import tn.esprit.zerorebut.reservations.exception.AccesException;
import tn.esprit.zerorebut.reservations.service.CommandeService;
import tn.esprit.zerorebut.reservations.service.PaiementService;
import tn.esprit.zerorebut.reservations.service.ReservationService;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class ControleAccesTest {

    HttpServletRequest requete = Mockito.mock(HttpServletRequest.class);
    ReservationService reservations = Mockito.mock(ReservationService.class);
    ControleAcces acces = new ControleAcces(requete, reservations,
            Mockito.mock(CommandeService.class), Mockito.mock(PaiementService.class));

    @BeforeEach
    void preparer() {
        Reservation reservation = new Reservation();
        reservation.setIdClient("client-1");
        reservation.setIdCommercant("commercant-1");
        when(reservations.rechercherReservation(1L)).thenReturn(reservation);
    }

    private void connecter(String id, String roles) {
        when(requete.getHeader("X-User-Id")).thenReturn(id);
        when(requete.getHeader("X-User-Roles")).thenReturn(roles);
    }

    @Test
    void leClientEtLeCommercantAccedentALaReservation() {
        connecter("client-1", "ROLE_CONSOMMATEUR");
        assertThatCode(() -> acces.verifierReservation(1L)).doesNotThrowAnyException();
        connecter("commercant-1", "ROLE_COMMERCANT");
        assertThatCode(() -> acces.verifierReservation(1L)).doesNotThrowAnyException();
    }

    @Test
    void unAutreClientEstRefuse() {
        connecter("client-2", "ROLE_CONSOMMATEUR");
        assertThatThrownBy(() -> acces.verifierReservation(1L)).isInstanceOf(AccesException.class);
    }

    @Test
    void leClientNePeutPasFaireUneOperationDuCommercant() {
        connecter("client-1", "ROLE_CONSOMMATEUR");
        assertThatThrownBy(() -> acces.verifierCommercantReservation(1L)).isInstanceOf(AccesException.class);
    }

    @Test
    void sansIdentiteLAccesEstRefuse() {
        assertThatThrownBy(() -> acces.verifierReservation(1L)).isInstanceOf(AccesException.class);
    }
}
