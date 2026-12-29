package tn.esprit.zerorebut.collecte.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"type", "reference_externe"}))
public class Collecte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @Enumerated(EnumType.STRING) public TypeCollecte type;
    @Column(name = "reference_externe", nullable = false) public Long referenceExterne;
    @Column(length = 64) public String idBeneficiaire;
    @Column(length = 64) public String idCommercant;
    public Instant dateCreation;
    @Enumerated(EnumType.STRING) public StatutCollecte statut;
    @ManyToOne public CreneauCollecte creneau;
}
