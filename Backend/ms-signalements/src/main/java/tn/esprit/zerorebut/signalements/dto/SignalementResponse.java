package tn.esprit.zerorebut.signalements.dto;

import tn.esprit.zerorebut.signalements.domain.Priorite;
import tn.esprit.zerorebut.signalements.domain.StatutSignalement;
import tn.esprit.zerorebut.signalements.domain.TypeSignalement;

import java.time.LocalDateTime;
import java.util.List;

public record SignalementResponse(
        Long idSignalement, String idUtilisateur, Long idOffre, Long idCollecte, Long idProduit,
        TypeSignalement type, String description, LocalDateTime dateSignalement,
        StatutSignalement statut, Priorite priorite,
        List<PreuveResponse> preuves, List<TraitementResponse> traitements
) {}
