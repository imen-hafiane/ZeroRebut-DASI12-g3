package tn.esprit.zerorebut.msdons.messaging;

/** L'attribution d'un don est annulée : MS5 annule la collecte préparée. */
public record AttributionDonAnnulee(Long idAttributionDon) {

    public static final String ROUTING_KEY = "AttributionDonAnnulee";
}
