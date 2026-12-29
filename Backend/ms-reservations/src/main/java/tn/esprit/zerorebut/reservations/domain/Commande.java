
package tn.esprit.zerorebut.reservations.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCommande;

    private String numeroCommande;

    private LocalDateTime dateCommande;

    @Column(precision = 13, scale = 3)
    private BigDecimal montantTotal;

    @Enumerated(EnumType.STRING)
    private StatutCommande statut;

    // Plusieurs commandes peuvent appartenir à une réservation
    @ManyToOne
    @JoinColumn(name = "id_reservation")
    @JsonIgnore
    private Reservation reservation;

    // Une commande possède au maximum un paiement
    @OneToOne(mappedBy = "commande")
    @JsonIgnore
    private Paiement paiement;

    // Visible dans le JSON à la place de la réservation complète
    public Long getIdReservation() {
        return reservation == null ? null : reservation.getIdReservation();
    }

    // Renseigner automatiquement la date avant l'enregistrement
    @PrePersist
    public void initialiserDateCommande() {
        if (dateCommande == null) {
            dateCommande = LocalDateTime.now();
        }
    }
}
