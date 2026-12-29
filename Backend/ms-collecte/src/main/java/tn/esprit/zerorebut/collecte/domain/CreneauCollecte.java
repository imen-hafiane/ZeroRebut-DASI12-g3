package tn.esprit.zerorebut.collecte.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class CreneauCollecte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @com.fasterxml.jackson.annotation.JsonProperty("idCreneau")
    public Long id;
    /** Commerçant qui ouvre le créneau (identifiant Keycloak). */
    @Column(length = 64) public String idCommercant;
    public Instant dateDebut;
    public Instant dateFin;
    public int capaciteMax;
    public int placesReservees;
}
