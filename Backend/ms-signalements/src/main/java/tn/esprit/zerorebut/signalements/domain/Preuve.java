package tn.esprit.zerorebut.signalements.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "preuves")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Preuve {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPreuve;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_signalement")
    private Signalement signalement;

    @Column(nullable = false, length = 2048)
    private String urlFichier;

    @Column(nullable = false, length = 64)
    private String typeFichier;

    @Column(nullable = false)
    private LocalDateTime dateAjout;

    Preuve(Signalement signalement, String urlFichier, String typeFichier) {
        this.signalement = signalement;
        this.urlFichier = urlFichier;
        this.typeFichier = typeFichier;
        this.dateAjout = LocalDateTime.now();
    }
}
