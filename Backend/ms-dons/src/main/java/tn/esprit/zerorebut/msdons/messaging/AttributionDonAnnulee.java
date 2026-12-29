package tn.esprit.zerorebut.msdons.messaging;

/** L'attribution d'un don est annulée : MS5 annule la collecte préparée, MS7 prévient les utilisateurs. */
public record AttributionDonAnnulee(Long idAttributionDon, Long idDon, String idBeneficiaire, String idCommercant) {

    public static final String ROUTING_KEY = "AttributionDonAnnulee";
}
