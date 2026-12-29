
package tn.esprit.zerorebut.reservations.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    private String idClient;

    private Long idOffre;

    // Commerçant de l'offre, renseigné par MS2 au moment de la réservation
    @Column(length = 64)
    private String idCommercant;

    private Integer quantite;

    private LocalDateTime dateReservation;

    private LocalDateTime dateExpiration;

    @Enumerated(EnumType.STRING)
    private StatutReservation statut;

    // Une réservation peut générer plusieurs commandes
    @OneToMany(mappedBy = "reservation")
    @JsonIgnore
    private List<Commande> commandes = new ArrayList<>();

    // Une réservation peut subir au maximum une annulation
    @OneToOne
    @JoinColumn(name = "id_reservation_annulation", unique = true)
    private Annulation annulation;
}
