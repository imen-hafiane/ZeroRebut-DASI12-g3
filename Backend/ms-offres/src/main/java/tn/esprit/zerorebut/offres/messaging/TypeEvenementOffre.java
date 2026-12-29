package tn.esprit.zerorebut.offres.messaging;

/** Événements publiés par MS2, avec leur routing key. */
public enum TypeEvenementOffre {
    OFFRE_PUBLIEE("offre.publiee"),
    OFFRE_SUSPENDUE("offre.suspendue"),
    OFFRE_EPUISEE("offre.epuisee"),
    OFFRE_DESACTIVEE("offre.desactivee");

    private final String routingKey;

    TypeEvenementOffre(String routingKey) {
        this.routingKey = routingKey;
    }

    public String routingKey() {
        return routingKey;
    }
}
