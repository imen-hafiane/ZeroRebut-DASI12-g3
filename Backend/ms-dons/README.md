# Microservice ms-dons - ZeroRebut

## 📝 Description

Microservice de gestion des dons alimentaires et non-alimentaires pour la plateforme ZeroRebut.

## 🏗️ Architecture

- **Framework** : Spring Boot 3.3.6
- **Java** : 17
- **Base de données** : MySQL 8.0
- **Spring Cloud** : 2023.0.3
- **Port** : 8084

## 🔧 Dépendances

- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Validation
- Spring Boot Starter Actuator
- MySQL Connector J
- Spring Cloud Starter Netflix Eureka Client
- Spring Cloud Starter Config

## 📦 Structure du Code

```
src/main/java/tn/esprit/zerorebut/msdons/
├── MsDonsApplication.java       # Point d'entrée
├── controller/
│   └── DonController.java       # API REST
├── service/
│   └── DonService.java          # Logique métier
├── repository/
│   └── DonRepository.java       # Accès données
├── entity/
│   ├── Don.java                 # Entité JPA
│   ├── TypeDon.java             # Enum
│   └── StatutDon.java           # Enum
├── dto/
│   └── DonDTO.java              # Data Transfer Object
├── mapper/
│   └── DonMapper.java           # Conversion Entity/DTO
└── exception/
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java
```

## 🗄️ Modèle de Données

### Entité Don

| Champ             | Type          | Description                        |
|-------------------|---------------|------------------------------------|
| id                | Long          | Identifiant unique (auto)          |
| titre             | String        | Titre du don                       |
| description       | String        | Description détaillée              |
| quantite          | Integer       | Quantité disponible                |
| unite             | String        | Unité de mesure (kg, unités, etc.) |
| typeDon           | TypeDon       | ALIMENTAIRE / NON_ALIMENTAIRE / MIXTE |
| statut            | StatutDon     | DISPONIBLE / RESERVE / COLLECTE / DISTRIBUE / ANNULE |
| donateurId        | String        | Identifiant Keycloak du donateur   |
| donateurNom       | String        | Nom du donateur                    |
| adresseCollecte   | String        | Adresse pour la collecte           |
| dateCreation      | LocalDateTime | Date de création (auto)            |
| dateExpiration    | LocalDateTime | Date d'expiration (optionnelle)    |
| dateReservation   | LocalDateTime | Date de réservation                |
| reserveParId      | String        | Identifiant Keycloak du bénéficiaire |
| reserveParNom     | String        | Nom du bénéficiaire                |
| idArticleStock    | Long          | Article de ms-stocks d'où vient le don (optionnel) ; sa quantité est retirée du stock à la création |

## 🌐 Endpoints API

Base URL : `http://localhost:8084/api/dons` (ou via Gateway : `http://localhost:8090/api/dons`)

### Liste des endpoints

| Méthode | Endpoint                              | Description                      |
|---------|---------------------------------------|----------------------------------|
| GET     | /api/dons                             | Récupère tous les dons           |
| GET     | /api/dons/{id}                        | Récupère un don par ID           |
| GET     | /api/dons/statut/{statut}             | Filtre par statut                |
| GET     | /api/dons/type/{typeDon}              | Filtre par type                  |
| GET     | /api/dons/donateur/{donateurId}       | Dons d'un donateur spécifique    |
| GET     | /api/dons/beneficiaire/{beneficiaireId} | Dons réservés par bénéficiaire |
| POST    | /api/dons                             | Crée un nouveau don              |
| PUT     | /api/dons/{id}                        | Met à jour un don                |
| PUT     | /api/dons/{id}/reserver               | Réserve un don                   |
| PUT     | /api/dons/{id}/annuler-reservation    | Annule une réservation           |
| DELETE  | /api/dons/{id}                        | Supprime un don                  |

### Exemples de requêtes

#### Créer un don
```json
POST /api/dons
Content-Type: application/json

{
  "titre": "Pain frais",
  "description": "5 baguettes à récupérer aujourd'hui",
  "quantite": 5,
  "unite": "unités",
  "typeDon": "ALIMENTAIRE",
  "donateurId": "1",
  "idArticleStock": 1,
  "donateurNom": "Boulangerie Martin",
  "adresseCollecte": "12 rue de Paris, 75001 Paris"
}
```

#### Réserver un don
```json
PUT /api/dons/1/reserver
Content-Type: application/json

{
  "beneficiaireId": "10",
  "beneficiaireNom": "Association Les Restos"
}
```

## ⚙️ Configuration

### Variables d'environnement

| Variable      | Défaut    | Description                     |
|---------------|-----------|---------------------------------|
| MYSQL_USER    | root      | Utilisateur MySQL               |
| MYSQL_PASSWORD | (vide)    | Mot de passe MySQL              |
| MYSQL_HOST    | localhost | Hôte de la base de données      |
| MYSQL_PORT    | 3306      | Port MySQL                      |
| CONFIG_HOST   | localhost | Hôte du Config Server           |
| EUREKA_HOST   | localhost | Hôte du serveur Eureka          |

### Configuration MySQL

La configuration est centralisée dans le Config Server :
`config-server/src/main/resources/config/ms-dons.yml`

## 🚀 Démarrage

### Prérequis
1. Config Server doit être démarré (port 8888)
2. Eureka Server doit être démarré (port 8761)
3. MySQL doit être en cours d'exécution

### Démarrage manuel

```powershell
# Avec Maven wrapper
.\mvnw.cmd spring-boot:run

# Avec variables d'environnement
$env:DB_USER="votre_user"
$env:DB_PASSWORD="votre_password"
.\mvnw.cmd spring-boot:run
```

### Vérification

- Health check : http://localhost:8084/actuator/health
- Liste des dons : http://localhost:8084/api/dons
- Eureka : Vérifier l'enregistrement sur http://localhost:8761

## 🧪 Tests

```powershell
.\mvnw.cmd test
```

## 📚 Documentation Technique

### Validation

Les DTO utilisent les annotations Jakarta Validation :
- `@NotBlank` : champs obligatoires non vides
- `@NotNull` : champs obligatoires
- `@Positive` : valeurs positives
- `@Size` : limites de taille

### Gestion des erreurs

Le `GlobalExceptionHandler` gère :
- `ResourceNotFoundException` → 404
- `IllegalStateException` → 400
- `MethodArgumentNotValidException` → 400 avec détails
- `Exception` générique → 500

### Enregistrement Eureka

Le service s'enregistre automatiquement dans Eureka au démarrage avec :
- Nom : `ms-dons`
- Instance ID basée sur l'adresse IP
- Health check : `/actuator/health`

## 🔒 Sécurité

⚠️ **Important** :
- Ne JAMAIS committer de mots de passe en dur
- Utiliser les variables d'environnement en production
- Le fichier `.env` est ignoré par Git

## 📈 Métriques et Monitoring

Endpoints Actuator disponibles :
- `/actuator/health` : État de santé
- `/actuator/info` : Informations sur l'application

## 🐛 Dépannage

### Erreur : "Access denied for user 'root'@'localhost'"
**Solution** : Configurez correctement `DB_USER` et `DB_PASSWORD`

### Erreur : "Could not connect to MySQL"
**Solution** : Vérifiez que MySQL est démarré et accessible

### Erreur : "Connection refused: config-server"
**Solution** : Démarrez le Config Server avant ms-dons

### Erreur : "Could not register with Eureka"
**Solution** : Vérifiez qu'Eureka est accessible sur le port 8761

## 👥 Auteurs

Équipe ZeroRebut - DASI12-g3
