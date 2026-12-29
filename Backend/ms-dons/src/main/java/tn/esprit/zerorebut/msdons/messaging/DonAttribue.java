package tn.esprit.zerorebut.msdons.messaging;

/** Contrat attendu par MS5 · Collecte (routing key DonAttribue). */
public record DonAttribue(Long idAttributionDon, Long idDon, String idBeneficiaire, String idCommercant) {

    public static final String ROUTING_KEY = "DonAttribue";
}
