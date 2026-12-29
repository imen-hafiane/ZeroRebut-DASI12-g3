package tn.esprit.zerorebut.signalements.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.esprit.zerorebut.signalements.domain.Priorite;
import tn.esprit.zerorebut.signalements.domain.StatutSignalement;
import tn.esprit.zerorebut.signalements.domain.TypeSignalement;
import tn.esprit.zerorebut.signalements.dto.*;

public interface SignalementService {
    SignalementResponse creer(String idUtilisateur, SignalementRequest request);
    SignalementResponse obtenir(Long id, Utilisateur utilisateur);
    Page<SignalementResume> rechercher(Utilisateur utilisateur, StatutSignalement statut,
                                       TypeSignalement type, Priorite priorite, Long idOffre, Pageable pageable);
    SignalementResponse modifier(Long id, Utilisateur utilisateur, SignalementUpdateRequest request);
    PreuveResponse ajouterPreuve(Long id, Utilisateur utilisateur, PreuveRequest request);
    void supprimerPreuve(Long id, Utilisateur utilisateur, Long idPreuve);
    SignalementResponse examiner(Long id);
    TraitementResponse traiter(Long id, String idAdministrateur, TraitementRequest request);
}
