package tn.esprit.zerorebut.signalements.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tn.esprit.zerorebut.signalements.exception.RegleMetierException;

import java.time.LocalDateTime;

@Entity
@Table(name = "actions_correctives")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionCorrective {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_traitement")
    private TraitementSignalement traitement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TypeAction typeAction;

    private Long idEntiteCible;

    @Column(nullable = false)
    private LocalDateTime dateAction;

    @Column(nullable = false, length = 1000)
    private String motif;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private StatutAction statut;

    ActionCorrective(TraitementSignalement traitement, TypeAction type, Long cible, String motif) {
        this.traitement = traitement;
        this.typeAction = type;
        this.idEntiteCible = cible;
        this.motif = motif.strip();
        this.dateAction = LocalDateTime.now();
        this.statut = StatutAction.DEMANDEE;
    }

    public void confirmerExecution(boolean succes) {
        if (statut != StatutAction.DEMANDEE) {
            throw new RegleMetierException("L'exécution de cette action a déjà été enregistrée");
        }
        statut = succes ? StatutAction.EXECUTEE : StatutAction.ECHOUEE;
    }
}
