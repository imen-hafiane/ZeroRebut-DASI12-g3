package tn.esprit.zerorebut.collecte.repository;

import tn.esprit.zerorebut.collecte.domain.CreneauCollecte;

import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;

public interface Creneaux extends JpaRepository<CreneauCollecte, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CreneauCollecte> findLockedById(Long id);
}
