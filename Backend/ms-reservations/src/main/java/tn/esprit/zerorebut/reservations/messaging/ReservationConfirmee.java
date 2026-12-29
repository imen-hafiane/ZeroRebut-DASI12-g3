package tn.esprit.zerorebut.reservations.messaging;

/** Contrat attendu par MS5 · Collecte (routing key ReservationConfirmee). */
public record ReservationConfirmee(Long idReservation, String idBeneficiaire, String idCommercant) {

    public static final String ROUTING_KEY = "ReservationConfirmee";
}
