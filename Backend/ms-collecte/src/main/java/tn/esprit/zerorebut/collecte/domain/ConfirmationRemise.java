package tn.esprit.zerorebut.collecte.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class ConfirmationRemise {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @OneToOne(optional = false) public Collecte collecte;
    public Instant dateRemise;
    public Long idAgent;
    public String commentaire;
}
