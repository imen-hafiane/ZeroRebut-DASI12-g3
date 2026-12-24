package tn.esprit.zerorebut.signalements.dto;

import tn.esprit.zerorebut.signalements.domain.StatutAction;
import tn.esprit.zerorebut.signalements.domain.TypeAction;

import java.time.LocalDateTime;

public record ActionResponse(
        Long idAction, TypeAction typeAction, Long idEntiteCible,
        LocalDateTime dateAction, String motif, StatutAction statut
) {}
