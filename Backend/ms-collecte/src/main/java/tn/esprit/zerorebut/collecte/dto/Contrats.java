package tn.esprit.zerorebut.collecte.dto;

import tn.esprit.zerorebut.collecte.domain.StatutCollecte;
import tn.esprit.zerorebut.collecte.domain.TypeCollecte;

import jakarta.validation.constraints.*;
import java.time.Instant;

public final class Contrats {
    public record Creneau(@NotNull Instant dateDebut, @NotNull Instant dateFin, @Min(1) int capaciteMax) {}
    public record Planification(@NotNull TypeCollecte type, @Positive Long idReservation,
            @Positive Long idAttributionDon, @NotBlank @Size(max=64) String idBeneficiaire,
            @NotBlank @Size(max=64) String idCommercant, @NotNull @Positive Long idCreneau) {}
    public record Scan(@NotBlank String token, @NotBlank @Size(max=64) String idAgent, @Size(max=255) String commentaire) {}
    public record Vue(Long idCollecte, TypeCollecte type, Long idReservation, Long idAttributionDon,
            Long idCreneau, String idBeneficiaire, String idCommercant, StatutCollecte statut,
            Instant dateDebut, Instant dateFin) {}
}
