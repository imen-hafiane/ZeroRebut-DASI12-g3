package tn.esprit.zerorebut.reservations.messaging;

/** Une réservation confirmée est annulée : MS5 annule la collecte préparée. */
public record ReservationAnnulee(Long idReservation) {

    public static final String ROUTING_KEY = "ReservationAnnulee";
}
