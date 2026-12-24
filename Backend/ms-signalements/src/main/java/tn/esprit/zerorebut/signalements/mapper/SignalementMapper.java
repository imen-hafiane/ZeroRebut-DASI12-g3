package tn.esprit.zerorebut.signalements.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.zerorebut.signalements.domain.*;
import tn.esprit.zerorebut.signalements.dto.*;

@Component
public class SignalementMapper {

    public SignalementResume resume(Signalement s) {
        return new SignalementResume(s.getIdSignalement(), s.getIdUtilisateur(), s.getIdOffre(),
                s.getIdCollecte(), s.getIdProduit(), s.getType(), s.getDateSignalement(), s.getStatut(), s.getPriorite());
    }

    public SignalementResponse toResponse(Signalement s) {
        return new SignalementResponse(s.getIdSignalement(), s.getIdUtilisateur(), s.getIdOffre(),
                s.getIdCollecte(), s.getIdProduit(), s.getType(), s.getDescription(), s.getDateSignalement(),
                s.getStatut(), s.getPriorite(), s.getPreuves().stream().map(this::toResponse).toList(),
                s.getTraitements().stream().map(this::toResponse).toList());
    }

    public PreuveResponse toResponse(Preuve preuve) {
        return new PreuveResponse(preuve.getIdPreuve(), preuve.getUrlFichier(),
                preuve.getTypeFichier(), preuve.getDateAjout());
    }

    public TraitementResponse toResponse(TraitementSignalement t) {
        return new TraitementResponse(t.getIdTraitement(), t.getSignalement().getIdSignalement(),
                t.getIdAdministrateur(), t.getDateTraitement(), t.getCommentaire(), t.getDecision(),
                t.getSignalement().getStatut(), t.getActions().stream().map(this::toResponse).toList());
    }

    public ActionResponse toResponse(ActionCorrective a) {
        return new ActionResponse(a.getIdAction(), a.getTypeAction(), a.getIdEntiteCible(),
                a.getDateAction(), a.getMotif(), a.getStatut());
    }
}
