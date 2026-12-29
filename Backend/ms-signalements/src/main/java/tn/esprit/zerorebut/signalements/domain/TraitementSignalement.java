package tn.esprit.zerorebut.signalements.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tn.esprit.zerorebut.signalements.exception.RegleMetierException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "traitements_signalement")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TraitementSignalement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTraitement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_signalement")
    private Signalement signalement;

    @Column(nullable = false, length = 64)
    private String idAdministrateur;

    @Column(nullable = false)
    private LocalDateTime dateTraitement;

    @Column(length = 1000)
    private String commentaire;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Decision decision;

    @OneToMany(mappedBy = "traitement", cascade = CascadeType.PERSIST)
    @OrderBy("idAction")
    private List<ActionCorrective> actions = new ArrayList<>();

    TraitementSignalement(Signalement signalement, String idAdministrateur, Decision decision, String commentaire) {
        this.signalement = signalement;
        this.idAdministrateur = idAdministrateur;
        this.decision = decision;
        this.commentaire = commentaire;
        this.dateTraitement = LocalDateTime.now();
    }

    public ActionCorrective demander(TypeAction type, Long cible, String motif) {
        if (decision != Decision.ACCEPTE) {
            throw new RegleMetierException("Une action corrective nécessite un signalement accepté");
        }
        if (type == TypeAction.SUSPENDRE_OFFRE && !Objects.equals(cible, signalement.getIdOffre())) {
            throw new RegleMetierException("La cible doit correspondre à l'offre signalée");
        }
        for (ActionCorrective action : actions) {
            if (action.getStatut() == StatutAction.ECHOUEE) {
                continue;
            }
            if (type == TypeAction.AUCUNE_ACTION || action.getTypeAction() == TypeAction.AUCUNE_ACTION
                    || (action.getTypeAction() == type && Objects.equals(action.getIdEntiteCible(), cible))) {
                throw new RegleMetierException("Une action identique ou incompatible existe déjà");
            }
        }
        ActionCorrective action = new ActionCorrective(this, type, cible, motif);
        actions.add(action);
        return action;
    }
}
