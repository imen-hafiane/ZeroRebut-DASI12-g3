package tn.esprit.zerorebut.signalements.service;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.zerorebut.signalements.domain.*;
import tn.esprit.zerorebut.signalements.dto.*;
import tn.esprit.zerorebut.signalements.event.EvenementSignalement.SignalementSoumis;
import tn.esprit.zerorebut.signalements.event.EvenementSignalement.SignalementTraite;
import tn.esprit.zerorebut.signalements.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.signalements.mapper.SignalementMapper;
import tn.esprit.zerorebut.signalements.repository.SignalementRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class SignalementServiceImpl implements SignalementService {

    private final SignalementRepository signalements;
    private final SignalementMapper mapper;
    private final ApplicationEventPublisher evenements;

    @Override
    public SignalementResponse creer(String idUtilisateur, SignalementRequest request) {
        Signalement s = signalements.save(new Signalement(idUtilisateur, request.idOffre(), request.idCollecte(),
                request.idProduit(), request.type(), request.description(), request.priorite()));
        evenements.publishEvent(new SignalementSoumis(s.getIdSignalement(), s.getIdUtilisateur(),
                s.getType(), s.getPriorite(), s.getDateSignalement()));
        return mapper.toResponse(s);
    }

    @Override
    @Transactional(readOnly = true)
    public SignalementResponse obtenir(Long id, Utilisateur utilisateur) {
        Signalement s = signalements.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Signalement", id));
        if (!utilisateur.administrateur()) {
            utilisateur.verifierAuteur(s.getIdUtilisateur());
        }
        return mapper.toResponse(s);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SignalementResume> rechercher(Utilisateur utilisateur, StatutSignalement statut,
                                              TypeSignalement type, Priorite priorite, Long idOffre, Pageable pageable) {
        String auteur = utilisateur.administrateur() ? null : utilisateur.id();
        return signalements.rechercher(auteur, statut, type, priorite, idOffre, pageable).map(mapper::resume);
    }

    @Override
    public SignalementResponse modifier(Long id, Utilisateur utilisateur, SignalementUpdateRequest request) {
        Signalement s = dossierAuteur(id, utilisateur);
        s.modifier(request.description(), request.priorite());
        return mapper.toResponse(s);
    }

    @Override
    public PreuveResponse ajouterPreuve(Long id, Utilisateur utilisateur, PreuveRequest request) {
        Signalement s = dossierAuteur(id, utilisateur);
        Preuve preuve = s.ajouterPreuve(request.urlFichier(), request.typeFichier());
        signalements.flush();
        return mapper.toResponse(preuve);
    }

    @Override
    public void supprimerPreuve(Long id, Utilisateur utilisateur, Long idPreuve) {
        dossierAuteur(id, utilisateur).supprimerPreuve(idPreuve);
    }

    @Override
    public SignalementResponse examiner(Long id) {
        Signalement s = verrouiller(id);
        s.examiner();
        return mapper.toResponse(s);
    }

    @Override
    public TraitementResponse traiter(Long id, String idAdministrateur, TraitementRequest request) {
        Signalement s = verrouiller(id);
        TraitementSignalement t = s.traiter(idAdministrateur, request.decision(), request.commentaire());
        signalements.flush();
        evenements.publishEvent(new SignalementTraite(id, s.getIdUtilisateur(), t.getIdTraitement(),
                t.getDecision(), t.getDateTraitement()));
        return mapper.toResponse(t);
    }

    private Signalement dossierAuteur(Long id, Utilisateur utilisateur) {
        Signalement s = verrouiller(id);
        utilisateur.verifierAuteur(s.getIdUtilisateur());
        return s;
    }

    private Signalement verrouiller(Long id) {
        return signalements.findByIdSignalement(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Signalement", id));
    }
}
