
package tn.esprit.zerorebut.reservations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.zerorebut.reservations.domain.Paiement;

public interface PaiementRepository
        extends JpaRepository<Paiement, Long> {

}
