package tn.esprit.zerorebut.msdons.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.zerorebut.msdons.entity.Don;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.entity.TypeDon;

import java.util.List;

@Repository
public interface DonRepository extends JpaRepository<Don, Long> {
    
    List<Don> findByStatut(StatutDon statut);
    
    List<Don> findByTypeDon(TypeDon typeDon);
    
    List<Don> findByDonateurId(String donateurId);
    
    List<Don> findByReserveParId(String reserveParId);
    
    List<Don> findByStatutAndTypeDon(StatutDon statut, TypeDon typeDon);
}
