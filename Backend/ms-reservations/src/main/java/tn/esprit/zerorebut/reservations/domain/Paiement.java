
package tn.esprit.zerorebut.reservations.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPaiement;

    @Column(precision = 13, scale = 3)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    private ModePaiement mode;

    @Enumerated(EnumType.STRING)
    private StatutPaiement statut;

    private LocalDateTime datePaiement;

    // Un paiement appartient à une seule commande
    @OneToOne
    @JoinColumn(name = "id_commande", unique = true)
    private Commande commande;
}
