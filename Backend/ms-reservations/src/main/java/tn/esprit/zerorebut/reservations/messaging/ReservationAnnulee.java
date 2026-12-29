package tn.esprit.zerorebut.reservations.messaging;

/** Une réservation confirmée est annulée : MS5 annule la collecte préparée, MS7 prévient les utilisateurs. */
public record ReservationAnnulee(Long idReservation, String idBeneficiaire, String idCommercant) {

    public static final String ROUTING_KEY = "ReservationAnnulee";
}
