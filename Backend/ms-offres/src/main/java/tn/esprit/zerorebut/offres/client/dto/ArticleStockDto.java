package tn.esprit.zerorebut.offres.client.dto;

/** Sous-ensemble de la réponse de MS1 : seuls les champs utiles au MS2 (les autres sont ignorés). */
public record ArticleStockDto(
        Long id,
        String nom,
        Double quantiteDisponible
) {
}
