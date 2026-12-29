
package tn.esprit.zerorebut.reservations.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.zerorebut.reservations.domain.Paiement;

import java.util.List;

public interface PaiementRepository
        extends JpaRepository<Paiement, Long> {

    @Query("select p from Paiement p where p.commande.reservation.idClient = :utilisateur "
            + "or p.commande.reservation.idCommercant = :utilisateur")
    List<Paiement> findByUtilisateur(@Param("utilisateur") String utilisateur);
}
