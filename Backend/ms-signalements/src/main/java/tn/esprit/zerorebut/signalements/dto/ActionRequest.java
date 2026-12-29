package tn.esprit.zerorebut.signalements.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import tn.esprit.zerorebut.signalements.domain.TypeAction;

public record ActionRequest(
        @NotNull TypeAction typeAction,
        @Positive Long idEntiteCible,
        @NotBlank @Size(max = 1000) String motif
) {
    @JsonIgnore
    @AssertTrue(message = "La cible est obligatoire sauf pour AUCUNE_ACTION, où elle doit être absente")
    public boolean isCibleValide() {
        return typeAction == null || (typeAction == TypeAction.AUCUNE_ACTION) == (idEntiteCible == null);
    }
}
