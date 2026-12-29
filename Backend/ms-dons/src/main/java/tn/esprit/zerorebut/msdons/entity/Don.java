package tn.esprit.zerorebut.msdons.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dons")
public class Don {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre du don est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    @Column(nullable = false, length = 200)
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être positive")
    @Column(nullable = false)
    private Integer quantite;

    @NotBlank(message = "L'unité de mesure est obligatoire")
    @Size(max = 50, message = "L'unité ne doit pas dépasser 50 caractères")
    @Column(nullable = false, length = 50)
    private String unite; // ex: kg, unités, litres

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TypeDon typeDon = TypeDon.ALIMENTAIRE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private StatutDon statut = StatutDon.DISPONIBLE;

    /** Identifiant Keycloak (sub) du donateur. */
    @NotBlank(message = "L'ID du donateur est obligatoire")
    @Column(nullable = false, length = 64)
    private String donateurId;

    @Size(max = 200, message = "Le nom du donateur ne doit pas dépasser 200 caractères")
    @Column(length = 200)
    private String donateurNom;

    @Size(max = 500, message = "L'adresse ne doit pas dépasser 500 caractères")
    @Column(length = 500)
    private String adresseCollecte;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dateCreation;

    @Column
    private LocalDateTime dateExpiration;

    @Column
    private LocalDateTime dateReservation;

    /** Identifiant Keycloak (sub) du bénéficiaire. */
    @Column(length = 64)
    private String reserveParId;

    @Size(max = 200, message = "Le nom du bénéficiaire ne doit pas dépasser 200 caractères")
    @Column(length = 200)
    private String reserveParNom;

    /** Article de MS1 d'où provient le don (null si le don ne vient pas du stock). */
    @Column(updatable = false)
    private Long idArticleStock;

    /** Attribution en cours (null si le don n'est pas réservé), référence de la collecte dans MS5. */
    private Long idAttributionDon;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }

    // Constructeurs
    public Don() {}

    public Don(String titre, String description, Integer quantite, String unite, TypeDon typeDon,
               String donateurId, String donateurNom, String adresseCollecte) {
        this.titre = titre;
        this.description = description;
        this.quantite = quantite;
        this.unite = unite;
        this.typeDon = typeDon;
        this.donateurId = donateurId;
        this.donateurNom = donateurNom;
        this.adresseCollecte = adresseCollecte;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public void setQuantite(Integer quantite) {
        this.quantite = quantite;
    }

    public String getUnite() {
        return unite;
    }

    public void setUnite(String unite) {
        this.unite = unite;
    }

    public TypeDon getTypeDon() {
        return typeDon;
    }

    public void setTypeDon(TypeDon typeDon) {
        this.typeDon = typeDon;
    }

    public StatutDon getStatut() {
        return statut;
    }

    public void setStatut(StatutDon statut) {
        this.statut = statut;
    }

    public String getDonateurId() {
        return donateurId;
    }

    public void setDonateurId(String donateurId) {
        this.donateurId = donateurId;
    }

    public String getDonateurNom() {
        return donateurNom;
    }

    public void setDonateurNom(String donateurNom) {
        this.donateurNom = donateurNom;
    }

    public String getAdresseCollecte() {
        return adresseCollecte;
    }

    public void setAdresseCollecte(String adresseCollecte) {
        this.adresseCollecte = adresseCollecte;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(LocalDateTime dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDateTime dateReservation) {
        this.dateReservation = dateReservation;
    }

    public String getReserveParId() {
        return reserveParId;
    }

    public void setReserveParId(String reserveParId) {
        this.reserveParId = reserveParId;
    }

    public String getReserveParNom() {
        return reserveParNom;
    }

    public void setReserveParNom(String reserveParNom) {
        this.reserveParNom = reserveParNom;
    }

    public Long getIdArticleStock() {
        return idArticleStock;
    }

    public void setIdArticleStock(Long idArticleStock) {
        this.idArticleStock = idArticleStock;
    }

    public Long getIdAttributionDon() {
        return idAttributionDon;
    }

    public void setIdAttributionDon(Long idAttributionDon) {
        this.idAttributionDon = idAttributionDon;
    }
}
