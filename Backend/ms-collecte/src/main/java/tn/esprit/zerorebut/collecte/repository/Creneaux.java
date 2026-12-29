package tn.esprit.zerorebut.collecte.repository;

import java.time.Instant;
import java.util.List;
import tn.esprit.zerorebut.collecte.domain.CreneauCollecte;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

public interface Creneaux extends JpaRepository<CreneauCollecte, Long> {
    List<CreneauCollecte> findByDateFinAfterOrderByDateDebut(Instant maintenant);
    List<CreneauCollecte> findByIdCommercantAndDateFinAfterOrderByDateDebut(String idCommercant, Instant maintenant);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CreneauCollecte> findLockedById(Long id);
}
