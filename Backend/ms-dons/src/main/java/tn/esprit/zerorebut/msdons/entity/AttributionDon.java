package tn.esprit.zerorebut.msdons.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Attribution d'un don à un bénéficiaire. Un don annulé puis réservé à nouveau
 * reçoit une nouvelle attribution : MS5 refuse deux bénéficiaires pour une même référence.
 */
@Entity
@Table(name = "attributions_don")
public class AttributionDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idDon;

    @Column(nullable = false, length = 64)
    private String idBeneficiaire;

    @Column(nullable = false)
    private LocalDateTime dateAttribution;

    protected AttributionDon() {
    }

    public AttributionDon(Long idDon, String idBeneficiaire) {
        this.idDon = idDon;
        this.idBeneficiaire = idBeneficiaire;
        this.dateAttribution = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }
}
