package tn.esprit.zerorebut.signalements.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.esprit.zerorebut.signalements.domain.Priorite;

public record SignalementUpdateRequest(
        @NotBlank @Size(max = 2000) String description,
        Priorite priorite
) {}
