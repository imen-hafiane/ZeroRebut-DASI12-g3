
package tn.esprit.zerorebut.reservations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.zerorebut.reservations.domain.Annulation;

public interface AnnulationRepository
        extends JpaRepository<Annulation, Long> {

}
