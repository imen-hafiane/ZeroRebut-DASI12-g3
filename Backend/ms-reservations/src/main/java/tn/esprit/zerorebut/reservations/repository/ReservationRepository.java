
package tn.esprit.zerorebut.reservations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.zerorebut.reservations.domain.Reservation;

import java.util.List;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    List<Reservation> findByIdClient(String idClient);
}
