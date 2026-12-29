package tn.esprit.zerorebut.signalements.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.zerorebut.signalements.domain.*;

import java.util.Optional;

public interface SignalementRepository extends JpaRepository<Signalement, Long> {

    // Sérialise les modifications des preuves et les décisions sur un même dossier.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Signalement> findByIdSignalement(Long idSignalement);

    @Query("""
            select s from Signalement s
            where (:idUtilisateur is null or s.idUtilisateur = :idUtilisateur)
              and (:statut is null or s.statut = :statut)
              and (:type is null or s.type = :type)
              and (:priorite is null or s.priorite = :priorite)
              and (:idOffre is null or s.idOffre = :idOffre)
            order by s.dateSignalement desc, s.idSignalement desc
            """)
    Page<Signalement> rechercher(String idUtilisateur, StatutSignalement statut, TypeSignalement type,
                                 Priorite priorite, Long idOffre, Pageable pageable);
}
