package tn.esprit.zerorebut.signalements.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import tn.esprit.zerorebut.signalements.domain.TraitementSignalement;

import java.util.Optional;

public interface TraitementRepository extends JpaRepository<TraitementSignalement, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TraitementSignalement> findByIdTraitement(Long idTraitement);
}
