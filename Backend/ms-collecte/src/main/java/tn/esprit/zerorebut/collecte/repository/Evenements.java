package tn.esprit.zerorebut.collecte.repository;

import tn.esprit.zerorebut.collecte.domain.EvenementSortant;

import java.util.List;
import org.springframework.data.jpa.repository.*;

public interface Evenements extends JpaRepository<EvenementSortant, Long> {
    List<EvenementSortant> findTop50ByOrderByIdAsc();
}
