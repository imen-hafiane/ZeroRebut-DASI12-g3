package tn.esprit.zerorebut.signalements.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import tn.esprit.zerorebut.signalements.domain.Priorite;
import tn.esprit.zerorebut.signalements.domain.TypeSignalement;

public record SignalementRequest(
        @Positive Long idOffre,
        @Positive Long idCollecte,
        @Positive Long idProduit,
        @NotNull TypeSignalement type,
        @NotBlank @Size(max = 2000) String description,
        Priorite priorite
) {
    @JsonIgnore
    @AssertTrue(message = "Indiquez l'offre ou la collecte pour un panier, ou le produit concerné pour un produit")
    public boolean isCibleValide() {
        return type == null || (type == TypeSignalement.PANIER_NON_CONFORME
                ? idOffre != null || idCollecte != null
                : idProduit != null);
    }
}
