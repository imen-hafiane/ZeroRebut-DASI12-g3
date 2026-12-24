package tn.esprit.zerorebut.signalements.dto;

import tn.esprit.zerorebut.signalements.domain.Priorite;
import tn.esprit.zerorebut.signalements.domain.StatutSignalement;
import tn.esprit.zerorebut.signalements.domain.TypeSignalement;

import java.time.LocalDateTime;

public record SignalementResume(
        Long idSignalement, String idUtilisateur, Long idOffre, Long idCollecte, Long idProduit,
        TypeSignalement type, LocalDateTime dateSignalement, StatutSignalement statut, Priorite priorite
) {}
