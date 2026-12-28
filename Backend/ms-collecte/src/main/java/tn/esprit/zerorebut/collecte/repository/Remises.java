package tn.esprit.zerorebut.collecte.repository;

import tn.esprit.zerorebut.collecte.domain.ConfirmationRemise;

import org.springframework.data.jpa.repository.*;

public interface Remises extends JpaRepository<ConfirmationRemise, Long> {}
