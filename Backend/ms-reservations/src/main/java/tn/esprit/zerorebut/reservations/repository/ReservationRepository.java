
package tn.esprit.zerorebut.reservations.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import tn.esprit.zerorebut.reservations.domain.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByIdClient(String idClient);

    List<Reservation> findByIdClientOrIdCommercant(
            String idClient, String idCommercant);

    // Verrou : deux annulations simultanées ne libèrent pas deux fois les paniers
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reservation> findByIdReservation(Long idReservation);
}
