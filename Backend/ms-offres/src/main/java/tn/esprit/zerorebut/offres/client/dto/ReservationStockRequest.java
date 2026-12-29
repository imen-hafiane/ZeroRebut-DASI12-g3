package tn.esprit.zerorebut.offres.client.dto;

/** Corps attendu par MS1 : POST /api/v1/stocks/{id}/reserver-offre */
public record ReservationStockRequest(
        Double quantite,
        String referenceExterne,
        String motif,
        String auteur,
        String idCommercant
) {
}
