package tn.esprit.zerorebut.msdons.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.zerorebut.msdons.dto.DonDTO;
import tn.esprit.zerorebut.msdons.entity.Don;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.entity.TypeDon;
import tn.esprit.zerorebut.msdons.exception.ResourceNotFoundException;
import tn.esprit.zerorebut.msdons.mapper.DonMapper;
import tn.esprit.zerorebut.msdons.repository.DonRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DonService {

    @Autowired
    private DonRepository donRepository;

    @Autowired
    private DonMapper donMapper;

    public List<DonDTO> getAllDons() {
        return donRepository.findAll().stream()
                .map(donMapper::toDTO)
                .collect(Collectors.toList());
    }

    public DonDTO getDonById(Long id) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        return donMapper.toDTO(don);
    }

    public List<DonDTO> getDonsByStatut(StatutDon statut) {
        return donRepository.findByStatut(statut).stream()
                .map(donMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<DonDTO> getDonsByType(TypeDon typeDon) {
        return donRepository.findByTypeDon(typeDon).stream()
                .map(donMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<DonDTO> getDonsByDonateur(String donateurId) {
        return donRepository.findByDonateurId(donateurId).stream()
                .map(donMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<DonDTO> getDonsByReservePar(String reserveParId) {
        return donRepository.findByReserveParId(reserveParId).stream()
                .map(donMapper::toDTO)
                .collect(Collectors.toList());
    }

    public DonDTO createDon(DonDTO donDTO) {
        Don don = donMapper.toEntity(donDTO);
        don.setStatut(StatutDon.DISPONIBLE);
        Don savedDon = donRepository.save(don);
        return donMapper.toDTO(savedDon);
    }

    public DonDTO updateDon(Long id, DonDTO donDTO) {
        Don existingDon = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        
        donMapper.updateEntityFromDTO(donDTO, existingDon);
        Don updatedDon = donRepository.save(existingDon);
        return donMapper.toDTO(updatedDon);
    }

    public DonDTO reserverDon(Long id, String beneficiaireId, String beneficiaireNom) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        
        if (don.getStatut() != StatutDon.DISPONIBLE) {
            throw new IllegalStateException("Ce don n'est pas disponible pour réservation");
        }

        don.setStatut(StatutDon.RESERVE);
        don.setReserveParId(beneficiaireId);
        don.setReserveParNom(beneficiaireNom);
        don.setDateReservation(LocalDateTime.now());
        
        Don updatedDon = donRepository.save(don);
        return donMapper.toDTO(updatedDon);
    }

    public DonDTO annulerReservation(Long id) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        
        if (don.getStatut() != StatutDon.RESERVE) {
            throw new IllegalStateException("Ce don n'est pas réservé");
        }

        don.setStatut(StatutDon.DISPONIBLE);
        don.setReserveParId(null);
        don.setReserveParNom(null);
        don.setDateReservation(null);
        
        Don updatedDon = donRepository.save(don);
        return donMapper.toDTO(updatedDon);
    }

    public void deleteDon(Long id) {
        if (!donRepository.existsById(id)) {
            throw new ResourceNotFoundException("Don non trouvé avec l'ID: " + id);
        }
        donRepository.deleteById(id);
    }
}
