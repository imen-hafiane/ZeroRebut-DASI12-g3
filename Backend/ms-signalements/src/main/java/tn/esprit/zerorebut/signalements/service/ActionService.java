package tn.esprit.zerorebut.signalements.service;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tn.esprit.zerorebut.signalements.client.OffresClient;
import tn.esprit.zerorebut.signalements.client.StocksClient;
import tn.esprit.zerorebut.signalements.domain.ActionCorrective;
import tn.esprit.zerorebut.signalements.domain.TraitementSignalement;
import tn.esprit.zerorebut.signalements.dto.ActionRequest;
import tn.esprit.zerorebut.signalements.dto.ActionResponse;
import tn.esprit.zerorebut.signalements.event.EvenementSignalement.ActionCorrectiveDemandee;
import tn.esprit.zerorebut.signalements.exception.RessourceIntrouvableException;
import tn.esprit.zerorebut.signalements.mapper.SignalementMapper;
import tn.esprit.zerorebut.signalements.repository.ActionCorrectiveRepository;
import tn.esprit.zerorebut.signalements.repository.TraitementRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActionService {

    private final TransactionTemplate transactions;
    private final TraitementRepository traitements;
    private final ActionCorrectiveRepository actions;
    private final ApplicationEventPublisher evenements;
    private final SignalementMapper mapper;
    private final StocksClient stocks;
    private final OffresClient offres;

    public ActionResponse demander(Long idTraitement, ActionRequest request) {
        // La demande est durable et le verrou libéré avant l'appel à MS1 ou MS2.
        ActionCorrective action = transactions.execute(status -> enregistrer(idTraitement, request));
        action.confirmerExecution(executer(action));
        return mapper.toResponse(actions.save(action));
    }

    private ActionCorrective enregistrer(Long idTraitement, ActionRequest request) {
        TraitementSignalement t = traitements.findByIdTraitement(idTraitement)
                .orElseThrow(() -> new RessourceIntrouvableException("Traitement", idTraitement));
        ActionCorrective action = t.demander(request.typeAction(), request.idEntiteCible(), request.motif());
        traitements.flush();
        evenements.publishEvent(new ActionCorrectiveDemandee(t.getSignalement().getIdSignalement(), idTraitement,
                action.getIdAction(), action.getTypeAction(), action.getIdEntiteCible(), action.getDateAction()));
        return action;
    }

    private boolean executer(ActionCorrective action) {
        try {
            switch (action.getTypeAction()) {
                case SUSPENDRE_OFFRE -> offres.suspendre(action.getIdEntiteCible());
                case BLOQUER_LOT -> stocks.bloquer(action.getIdEntiteCible());
                case AUCUNE_ACTION -> { /* Décision consignée sans appel externe. */ }
            }
            return true;
        } catch (FeignException ex) {
            log.warn("Échec de l'action {} ({}) : code HTTP {}", action.getIdAction(), action.getTypeAction(), ex.status());
            return false;
        }
    }
}
