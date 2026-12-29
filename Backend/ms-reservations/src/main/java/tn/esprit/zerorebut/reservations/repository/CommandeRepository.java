
package tn.esprit.zerorebut.reservations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.zerorebut.reservations.domain.Commande;

public interface CommandeRepository
        extends JpaRepository<Commande, Long> {

}
