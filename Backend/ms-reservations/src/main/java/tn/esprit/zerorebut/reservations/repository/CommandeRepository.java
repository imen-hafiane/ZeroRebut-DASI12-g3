
package tn.esprit.zerorebut.reservations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.zerorebut.reservations.domain.Commande;

import java.util.List;

public interface CommandeRepository
        extends JpaRepository<Commande, Long> {

    @Query("select c from Commande c where c.reservation.idClient = :utilisateur "
            + "or c.reservation.idCommercant = :utilisateur")
    List<Commande> findByUtilisateur(@Param("utilisateur") String utilisateur);
}
