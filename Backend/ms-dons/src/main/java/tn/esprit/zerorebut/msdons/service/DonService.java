package tn.esprit.zerorebut.msdons.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.zerorebut.msdons.dto.DonDTO;
import tn.esprit.zerorebut.msdons.entity.AttributionDon;
import tn.esprit.zerorebut.msdons.entity.Don;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.entity.TypeDon;
import tn.esprit.zerorebut.msdons.exception.ResourceNotFoundException;
import tn.esprit.zerorebut.msdons.mapper.DonMapper;
import tn.esprit.zerorebut.msdons.messaging.AttributionDonAnnulee;
import tn.esprit.zerorebut.msdons.messaging.DonAttribue;
import tn.esprit.zerorebut.msdons.repository.AttributionDonRepository;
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

    @Autowired
    private StockDonService stockDonService;

    @Autowired
    private AttributionDonRepository attributionRepository;

    @Autowired
    private ApplicationEventPublisher evenements;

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
        // Champs gérés par le serveur : ne jamais les reprendre de la requête
        don.setId(null);
        don.setReserveParId(null);
        don.setReserveParNom(null);
        don.setDateReservation(null);
        don.setStatut(StatutDon.DISPONIBLE);
        Don savedDon = donRepository.save(don);
        stockDonService.ajuster(savedDon, 0, stockDonService.quantiteRetenue(savedDon));
        return donMapper.toDTO(savedDon);
    }

    public DonDTO updateDon(Long id, DonDTO donDTO) {
        Don existingDon = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        
        verifierChangementStatut(existingDon.getStatut(), donDTO.getStatut());
        int ancienneQuantite = stockDonService.quantiteRetenue(existingDon);
        donMapper.updateEntityFromDTO(donDTO, existingDon);
        if (existingDon.getStatut() == StatutDon.ANNULE) {
            annulerAttribution(existingDon);
        }
        Don updatedDon = donRepository.save(existingDon);
        stockDonService.ajuster(updatedDon, ancienneQuantite, stockDonService.quantiteRetenue(updatedDon));
        return donMapper.toDTO(updatedDon);
    }

    /** Réserver et annuler une réservation ont leurs propres endpoints. */
    private void verifierChangementStatut(StatutDon actuel, StatutDon nouveau) {
        if (nouveau == null || nouveau == actuel) {
            return;
        }
        if (nouveau == StatutDon.RESERVE) {
            throw new IllegalStateException("Utiliser /reserver pour réserver un don");
        }
        if (actuel == StatutDon.RESERVE && nouveau == StatutDon.DISPONIBLE) {
            throw new IllegalStateException("Utiliser /annuler-reservation pour annuler une réservation");
        }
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

        AttributionDon attribution = attributionRepository.save(new AttributionDon(id, beneficiaireId));
        don.setIdAttributionDon(attribution.getId());
        // MS5 prépare la collecte à la réception de cet événement
        evenements.publishEvent(new DonAttribue(attribution.getId(), id, beneficiaireId, don.getDonateurId()));
        
        Don updatedDon = donRepository.save(don);
        return donMapper.toDTO(updatedDon);
    }

    /** Prévient MS5 que la collecte prévue n'aura pas lieu. */
    private void annulerAttribution(Don don) {
        if (don.getIdAttributionDon() != null) {
            evenements.publishEvent(new AttributionDonAnnulee(
                    don.getIdAttributionDon(), don.getId(), don.getReserveParId(), don.getDonateurId()));
            don.setIdAttributionDon(null);
        }
    }

    public DonDTO annulerReservation(Long id) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        
        if (don.getStatut() != StatutDon.RESERVE) {
            throw new IllegalStateException("Ce don n'est pas réservé");
        }

        annulerAttribution(don);
        don.setStatut(StatutDon.DISPONIBLE);
        don.setReserveParId(null);
        don.setReserveParNom(null);
        don.setDateReservation(null);
        
        Don updatedDon = donRepository.save(don);
        return donMapper.toDTO(updatedDon);
    }

    public void deleteDon(Long id) {
        Don don = donRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Don non trouvé avec l'ID: " + id));
        if (don.getStatut() == StatutDon.RESERVE) {
            annulerAttribution(don);
        }
        donRepository.delete(don);

        // Un don déjà collecté ou distribué a quitté le stock : rien à rendre
        if (don.getStatut() == StatutDon.DISPONIBLE || don.getStatut() == StatutDon.RESERVE) {
            stockDonService.ajuster(don, stockDonService.quantiteRetenue(don), 0);
        }
    }
}
