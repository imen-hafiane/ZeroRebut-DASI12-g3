package tn.esprit.zerorebut.collecte.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class EvenementSortant {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String nom;
    public Long idCollecte;
    public Instant dateEvenement;
}
