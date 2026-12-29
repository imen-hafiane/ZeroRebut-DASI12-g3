package tn.esprit.zerorebut.msdons.dto;

import jakarta.validation.constraints.*;
import tn.esprit.zerorebut.msdons.entity.StatutDon;
import tn.esprit.zerorebut.msdons.entity.TypeDon;

import java.time.LocalDateTime;

public class DonDTO {

    private Long id;

    @NotBlank(message = "Le titre du don est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être positive")
    private Integer quantite;

    @NotBlank(message = "L'unité de mesure est obligatoire")
    @Size(max = 50, message = "L'unité ne doit pas dépasser 50 caractères")
    private String unite;

    private TypeDon typeDon = TypeDon.ALIMENTAIRE;

    // Pas de valeur par défaut : une mise à jour sans statut doit conserver le statut actuel
    private StatutDon statut;

    @NotBlank(message = "L'ID du donateur est obligatoire")
    @Size(max = 64, message = "L'ID du donateur ne doit pas dépasser 64 caractères")
    private String donateurId;

    @Size(max = 200, message = "Le nom du donateur ne doit pas dépasser 200 caractères")
    private String donateurNom;

    @Size(max = 500, message = "L'adresse ne doit pas dépasser 500 caractères")
    private String adresseCollecte;

    private LocalDateTime dateCreation;

    private LocalDateTime dateExpiration;

    private LocalDateTime dateReservation;

    private String reserveParId;

    private String reserveParNom;

    @Positive(message = "L'ID de l'article de stock doit être positif")
    private Long idArticleStock;

    /** En lecture seule : à transmettre à MS5 pour planifier la collecte. */
    private Long idAttributionDon;

    // Constructeurs
    public DonDTO() {}

    public DonDTO(Long id, String titre, String description, Integer quantite, String unite,
                  TypeDon typeDon, StatutDon statut, String donateurId, String donateurNom,
                  String adresseCollecte, LocalDateTime dateCreation, LocalDateTime dateExpiration,
                  LocalDateTime dateReservation, String reserveParId, String reserveParNom) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.quantite = quantite;
        this.unite = unite;
        this.typeDon = typeDon;
        this.statut = statut;
        this.donateurId = donateurId;
        this.donateurNom = donateurNom;
        this.adresseCollecte = adresseCollecte;
        this.dateCreation = dateCreation;
        this.dateExpiration = dateExpiration;
        this.dateReservation = dateReservation;
        this.reserveParId = reserveParId;
        this.reserveParNom = reserveParNom;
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
