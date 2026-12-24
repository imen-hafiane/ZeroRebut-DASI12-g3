package tn.esprit.zerorebut.signalements.dto;

import tn.esprit.zerorebut.signalements.domain.Decision;
import tn.esprit.zerorebut.signalements.domain.StatutSignalement;

import java.time.LocalDateTime;
import java.util.List;

public record TraitementResponse(
        Long idTraitement, Long idSignalement, String idAdministrateur, LocalDateTime dateTraitement,
        String commentaire, Decision decision, StatutSignalement statut, List<ActionResponse> actions
) {}
