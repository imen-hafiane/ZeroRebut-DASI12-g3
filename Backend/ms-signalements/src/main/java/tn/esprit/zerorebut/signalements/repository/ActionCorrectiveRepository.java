package tn.esprit.zerorebut.signalements.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.zerorebut.signalements.domain.ActionCorrective;

public interface ActionCorrectiveRepository extends JpaRepository<ActionCorrective, Long> {
}
