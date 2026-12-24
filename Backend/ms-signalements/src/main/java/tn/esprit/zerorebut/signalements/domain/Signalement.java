package tn.esprit.zerorebut.signalements.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import tn.esprit.zerorebut.signalements.exception.RegleMetierException;
import tn.esprit.zerorebut.signalements.exception.RessourceIntrouvableException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "signalements", indexes = {
        @Index(name = "idx_signalement_auteur", columnList = "idUtilisateur"),
        @Index(name = "idx_signalement_statut", columnList = "statut")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Signalement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSignalement;

    @Column(nullable = false, updatable = false, length = 64)
    private String idUtilisateur;

    private Long idOffre;
    private Long idCollecte;
    private Long idProduit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private TypeSignalement type;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateSignalement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private StatutSignalement statut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Priorite priorite;

    @OneToMany(mappedBy = "signalement", cascade = CascadeType.PERSIST, orphanRemoval = true)
    @OrderBy("idPreuve")
    private List<Preuve> preuves = new ArrayList<>();

    @OneToMany(mappedBy = "signalement", cascade = CascadeType.PERSIST)
    @OrderBy("idTraitement")
    private List<TraitementSignalement> traitements = new ArrayList<>();

    public Signalement(String idUtilisateur, Long idOffre, Long idCollecte, Long idProduit,
                       TypeSignalement type, String description, Priorite priorite) {
        this.idUtilisateur = idUtilisateur;
        this.idOffre = idOffre;
        this.idCollecte = idCollecte;
        this.idProduit = idProduit;
        this.type = type;
        this.description = description.strip();
        this.priorite = priorite == null ? Priorite.MOYENNE : priorite;
        this.statut = StatutSignalement.SOUMIS;
        this.dateSignalement = LocalDateTime.now();
    }

    public void modifier(String description, Priorite priorite) {
        verifierModifiable();
        this.description = description.strip();
        if (priorite != null) {
            this.priorite = priorite;
        }
    }

    public Preuve ajouterPreuve(String urlFichier, String typeFichier) {
        verifierModifiable();
        Preuve preuve = new Preuve(this, urlFichier, typeFichier);
        preuves.add(preuve);
        return preuve;
    }

    public void supprimerPreuve(Long idPreuve) {
        verifierModifiable();
        if (!preuves.removeIf(preuve -> idPreuve.equals(preuve.getIdPreuve()))) {
            throw new RessourceIntrouvableException("Preuve", idPreuve);
        }
    }

    public void examiner() {
        verifierModifiable();
        statut = StatutSignalement.EN_COURS;
    }

    public TraitementSignalement traiter(String idAdministrateur, Decision decision, String commentaire) {
        if (statut != StatutSignalement.SOUMIS && statut != StatutSignalement.EN_COURS) {
            throw new RegleMetierException("Ce signalement a déjà fait l'objet d'une décision");
        }
        statut = switch (decision) {
            case ACCEPTE -> StatutSignalement.RESOLU;
            case REJETE -> StatutSignalement.REJETE;
        };
        TraitementSignalement traitement = new TraitementSignalement(this, idAdministrateur, decision, commentaire);
        traitements.add(traitement);
        return traitement;
    }

    private void verifierModifiable() {
        if (statut != StatutSignalement.SOUMIS) {
            throw new RegleMetierException("Seul un signalement au statut SOUMIS peut être modifié");
        }
    }
}
