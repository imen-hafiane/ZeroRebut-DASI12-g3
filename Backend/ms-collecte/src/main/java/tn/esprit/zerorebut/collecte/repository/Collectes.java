package tn.esprit.zerorebut.collecte.repository;

import tn.esprit.zerorebut.collecte.domain.Collecte;
import tn.esprit.zerorebut.collecte.domain.StatutCollecte;
import tn.esprit.zerorebut.collecte.domain.TypeCollecte;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

public interface Collectes extends JpaRepository<Collecte, Long> {
    List<Collecte> findByIdBeneficiaireOrIdCommercantOrderByIdDesc(String idBeneficiaire, String idCommercant);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Collecte> findLockedById(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Collecte> findByTypeAndReferenceExterne(TypeCollecte type, Long ref);
    @Query("select c.id from Collecte c where c.statut in :statuts and c.creneau.dateFin <= :now order by c.id")
    List<Long> idsExpires(List<StatutCollecte> statuts, Instant now, org.springframework.data.domain.Pageable page);
}
