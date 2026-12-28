package tn.esprit.zerorebut.collecte.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class QRCodeRetrait {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @OneToOne(optional = false) public Collecte collecte;
    public String nonce;
    public String tokenHash;
    public Instant dateGeneration;
    public Instant dateExpiration;
    public boolean utilise;
}
