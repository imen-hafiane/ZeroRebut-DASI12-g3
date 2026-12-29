package tn.esprit.zerorebut.msdons.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.zerorebut.msdons.dto.DonDTO;
import tn.esprit.zerorebut.msdons.entity.Don;

@Component
public class DonMapper {

    public DonDTO toDTO(Don don) {
        if (don == null) {
            return null;
        }
        DonDTO dto = new DonDTO(
                don.getId(),
                don.getTitre(),
                don.getDescription(),
                don.getQuantite(),
                don.getUnite(),
                don.getTypeDon(),
                don.getStatut(),
                don.getDonateurId(),
                don.getDonateurNom(),
                don.getAdresseCollecte(),
                don.getDateCreation(),
                don.getDateExpiration(),
                don.getDateReservation(),
                don.getReserveParId(),
                don.getReserveParNom()
        );
        dto.setIdArticleStock(don.getIdArticleStock());
        dto.setIdAttributionDon(don.getIdAttributionDon());
        return dto;
    }

    public Don toEntity(DonDTO dto) {
        if (dto == null) {
            return null;
        }
        Don don = new Don();
        don.setId(dto.getId());
        don.setTitre(dto.getTitre());
        don.setDescription(dto.getDescription());
        don.setQuantite(dto.getQuantite());
        don.setUnite(dto.getUnite());
        don.setTypeDon(dto.getTypeDon());
        don.setStatut(dto.getStatut());
        don.setDonateurId(dto.getDonateurId());
        don.setDonateurNom(dto.getDonateurNom());
        don.setAdresseCollecte(dto.getAdresseCollecte());
        don.setDateCreation(dto.getDateCreation());
        don.setDateExpiration(dto.getDateExpiration());
        don.setDateReservation(dto.getDateReservation());
        don.setReserveParId(dto.getReserveParId());
        don.setReserveParNom(dto.getReserveParNom());
        don.setIdArticleStock(dto.getIdArticleStock());
        return don;
    }

    public void updateEntityFromDTO(DonDTO dto, Don don) {
        if (dto == null || don == null) {
            return;
        }
        if (dto.getTitre() != null) don.setTitre(dto.getTitre());
        if (dto.getDescription() != null) don.setDescription(dto.getDescription());
        if (dto.getQuantite() != null) don.setQuantite(dto.getQuantite());
        if (dto.getUnite() != null) don.setUnite(dto.getUnite());
        if (dto.getTypeDon() != null) don.setTypeDon(dto.getTypeDon());
        if (dto.getStatut() != null) don.setStatut(dto.getStatut());
        if (dto.getDonateurNom() != null) don.setDonateurNom(dto.getDonateurNom());
        if (dto.getAdresseCollecte() != null) don.setAdresseCollecte(dto.getAdresseCollecte());
        if (dto.getDateExpiration() != null) don.setDateExpiration(dto.getDateExpiration());
    }
}
