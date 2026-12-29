package tn.esprit.zerorebut.signalements.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.zerorebut.signalements.domain.Decision;

public record TraitementRequest(
        @NotNull Decision decision,
        @Size(max = 1000) String commentaire
) {}
