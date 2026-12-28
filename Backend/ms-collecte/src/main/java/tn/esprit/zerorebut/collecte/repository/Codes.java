package tn.esprit.zerorebut.collecte.repository;

import tn.esprit.zerorebut.collecte.domain.QRCodeRetrait;

import java.util.Optional;
import org.springframework.data.jpa.repository.*;

public interface Codes extends JpaRepository<QRCodeRetrait, Long> {
    Optional<QRCodeRetrait> findByCollecteId(Long id);
}
