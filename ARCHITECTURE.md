# 🏗️ Architecture - ZeroRebut (ms-dons)

## Vue d'Ensemble du Système

```
┌─────────────────────────────────────────────────────────────────────┐
│                         UTILISATEUR / CLIENT                         │
│                      (Navigateur / Postman / etc.)                   │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
                                │ HTTP
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        FRONTEND (Angular)                            │
│                         Port: 4200                                   │
│                                                                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐              │
│  │ Liste Dons   │  │ Créer Don    │  │ Réserver Don │              │
│  └──────────────┘  └──────────────┘  └──────────────┘              │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
                                │ HTTP (CORS activé)
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                       API GATEWAY (Spring Cloud)                     │
│                            Port: 8080                                │
│                                                                       │
│  ┌────────────────────────────────────────────────────────┐         │
│  │  Routes:                                                │         │
│  │  • /api/dons/** → lb://ms-dons                         │         │
│  │  • /api/demandes/** → lb://ms-dons                     │         │
│  │  • (autres microservices...)                           │         │
│  └────────────────────────────────────────────────────────┘         │
│                                                                       │
│  ┌────────────────────────────────────────────────────────┐         │
│  │  CORS: http://localhost:4200                           │         │
│  │  Load Balancing: Eureka Discovery                      │         │
│  └────────────────────────────────────────────────────────┘         │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
                                │ Load-balanced (lb://)
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                      EUREKA SERVER (Service Discovery)               │
│                            Port: 8761                                │
│                                                                       │
│  ┌────────────────────────────────────────────────────────┐         │
│  │  Services Enregistrés:                                 │         │
│  │  • ms-dons        (1 instance) ✅                       │         │
│  │  • api-gateway    (1 instance) ✅                       │         │
│  │  • (autres si démarrés)                                │         │
│  └────────────────────────────────────────────────────────┘         │
└─────────────────────────────────────────────────────────────────────┘
                                ▲
                                │ Registration & Heartbeat
                                │
        ┌───────────────────────┼───────────────────────┐
        │                       │                       │
        │                       │                       │
┌───────▼──────────┐   ┌────────▼─────────┐   ┌───────▼──────────┐
│  CONFIG SERVER   │   │     ms-dons      │   │  ms-collecte     │
│   Port: 8888     │   │   Port: 8081     │   │  Port: 8082      │
│                  │   │                  │   │  (non touché)    │
│  ┌────────────┐  │   │  ┌────────────┐ │   └──────────────────┘
│  │ Config     │  │   │  │ Controller │ │
│  │ Repo       │  │   │  │ ↓          │ │   ┌──────────────────┐
│  │ (Native)   │  │   │  │ Service    │ │   │  ms-offres       │
│  │            │  │   │  │ ↓          │ │   │  Port: 8083      │
│  │ • ms-dons  │◄─┼───┼──│ Repository │ │   │  (non touché)    │
│  │ • gateway  │  │   │  └────────────┘ │   └──────────────────┘
│  │ • common   │  │   │                  │
│  └────────────┘  │   │  ┌────────────┐ │   ┌──────────────────┐
│                  │   │  │ Entity     │ │   │  ...autres MS    │
└──────────────────┘   │  │ DTO        │ │   │  (non touchés)   │
                       │  │ Mapper     │ │   └──────────────────┘
                       │  │ Exception  │ │
                       │  └────────────┘ │
                       │                  │
                       │  ┌────────────┐ │
                       │  │ Actuator   │ │
                       │  │ Health     │ │
                       │  └────────────┘ │
                       └────────┬─────────┘
                                │
                                │ JDBC
                                ▼
                    ┌────────────────────────┐
                    │      MySQL 8.0         │
                    │      Port: 3306        │
                    │                        │
                    │  ┌──────────────────┐  │
                    │  │ zerorebut_dons   │  │
                    │  │                  │  │
                    │  │  Table: dons     │  │
                    │  │  - id (PK)       │  │
                    │  │  - titre         │  │
                    │  │  - description   │  │
                    │  │  - quantite      │  │
                    │  │  - unite         │  │
                    │  │  - type_don      │  │
                    │  │  - statut        │  │
                    │  │  - donateur_id   │  │
                    │  │  - ...           │  │
                    │  └──────────────────┘  │
                    └────────────────────────┘
```

---

## Flux de Données - Exemple : Créer un Don

```
1. FRONTEND
   │
   │ POST /api/dons
   │ Body: { titre: "Pain", quantite: 10, ... }
   ▼
2. API GATEWAY (8080)
   │
   │ Résout "ms-dons" via Eureka
   │ Route vers l'instance disponible
   ▼
3. ms-dons - DonController (8081)
   │
   │ @PostMapping("/api/dons")
   │ @Valid DonDTO
   ▼
4. ms-dons - DonService
   │
   │ Validation métier
   │ Conversion DTO → Entity
   ▼
5. ms-dons - DonRepository
   │
   │ save(don)
   ▼
6. MySQL
   │
   │ INSERT INTO dons (...)
   │ RETURN id généré
   ▼
7. RESPONSE
   │
   │ 201 Created
   │ Body: { id: 1, titre: "Pain", statut: "DISPONIBLE", ... }
   │
   └─► Frontend affiche le nouveau don
```

---

## Flux de Configuration

```
1. DÉMARRAGE ms-dons
   │
   │ Lecture de application.yml local
   │ spring.config.import=configserver:http://localhost:8888
   ▼
2. CONNEXION au Config Server
   │
   │ GET http://localhost:8888/ms-dons/default
   ▼
3. Config Server
   │
   │ Lecture de config/ms-dons.yml
   │ Lecture de config/application.yml (commun)
   │ Résolution des variables d'environnement
   │   - ${DB_USER:root}
   │   - ${DB_PASSWORD:}
   ▼
4. RETOUR de la Config
   │
   │ JSON avec toutes les propriétés
   │ - spring.datasource.url
   │ - spring.datasource.username
   │ - spring.datasource.password
   │ - spring.jpa.*
   ▼
5. ms-dons APPLIQUE la Config
   │
   │ Connexion à MySQL
   │ Création des tables (ddl-auto: update)
   │ Insertion des données (data.sql)
   ▼
6. ENREGISTREMENT dans Eureka
   │
   │ POST http://localhost:8761/eureka/apps/MS-DONS
   │ Heartbeat toutes les 30 secondes
   ▼
7. ms-dons PRÊT
   │
   └─► Accepte les requêtes HTTP
```

---

## Architecture Interne de ms-dons

```
┌─────────────────────────────────────────────────────────┐
│                      ms-dons                             │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │            LAYER: REST Controller               │    │
│  │                                                 │    │
│  │  DonController                                  │    │
│  │  ├─ @GetMapping("/api/dons")                   │    │
│  │  ├─ @PostMapping("/api/dons")                  │    │
│  │  ├─ @PutMapping("/api/dons/{id}")              │    │
│  │  ├─ @DeleteMapping("/api/dons/{id}")           │    │
│  │  └─ ... (11 endpoints au total)                │    │
│  └────────────┬───────────────────────────────────┘    │
│               │ DonDTO (validation)                     │
│               ▼                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │            LAYER: Service                       │    │
│  │                                                 │    │
│  │  DonService                                     │    │
│  │  ├─ getAllDons()                               │    │
│  │  ├─ createDon(dto)                             │    │
│  │  ├─ reserverDon(id, beneficiaire)              │    │
│  │  ├─ annulerReservation(id)                     │    │
│  │  └─ ... (logique métier)                       │    │
│  └────────────┬───────────────────────────────────┘    │
│               │ Don (Entity)                            │
│               ▼                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │            LAYER: Repository                    │    │
│  │                                                 │    │
│  │  DonRepository extends JpaRepository            │    │
│  │  ├─ findByStatut(statut)                       │    │
│  │  ├─ findByTypeDon(type)                        │    │
│  │  ├─ findByDonateurId(id)                       │    │
│  │  └─ ... (méthodes de recherche)                │    │
│  └────────────┬───────────────────────────────────┘    │
│               │ SQL                                     │
│               ▼                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │            DATABASE: MySQL                      │    │
│  │                                                 │    │
│  │  Table: dons                                    │    │
│  │  - 15 colonnes                                  │    │
│  │  - Primary Key: id (auto_increment)            │    │
│  │  - Indexes: statut, type_don, donateur_id      │    │
│  └─────────────────────────────────────────────────┘    │
│                                                          │
│  ┌────────────────────────────────────────────────┐    │
│  │            CROSS-CUTTING                        │    │
│  │                                                 │    │
│  │  GlobalExceptionHandler                         │    │
│  │  ├─ ResourceNotFoundException → 404            │    │
│  │  ├─ IllegalStateException → 400                │    │
│  │  ├─ MethodArgumentNotValidException → 400      │    │
│  │  └─ Exception → 500                            │    │
│  │                                                 │    │
│  │  DonMapper                                      │    │
│  │  ├─ toDTO(entity)                              │    │
│  │  ├─ toEntity(dto)                              │    │
│  │  └─ updateEntityFromDTO(dto, entity)           │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

---

## Ports et Services

| Service        | Port | Protocole | Statut              |
|----------------|------|-----------|---------------------|
| Config Server  | 8888 | HTTP      | ✅ Running          |
| Eureka Server  | 8761 | HTTP      | ✅ Running          |
| ms-dons        | 8081 | HTTP      | ⚠️ Needs MySQL     |
| API Gateway    | 8080 | HTTP      | ⏸️ Ready to start  |
| MySQL          | 3306 | TCP       | ✅ Running          |
| Frontend       | 4200 | HTTP      | ⏸️ Not created     |

---

## Technologies Utilisées

### Backend

```
Java 17
└── Spring Boot 3.3.6
    ├── Spring Web (REST API)
    ├── Spring Data JPA (ORM)
    ├── Spring Validation (Jakarta Validation)
    ├── Spring Actuator (Monitoring)
    └── Spring Cloud 2023.0.3
        ├── Config Client (Configuration)
        ├── Eureka Client (Service Discovery)
        └── Gateway (Routage)
```

### Base de Données

```
MySQL 8.0
├── Connector/J 8.3.0
├── Hibernate 6.5.3
└── HikariCP (Connection Pool)
```

### Infrastructure

```
Spring Cloud
├── Config Server (Native Backend)
├── Eureka Server (Netflix OSS)
└── Spring Cloud Gateway (Reactive)
```

---

## Patterns & Principes

### Architecture

✅ **Microservices Pattern**
- Services indépendants
- Base de données par service
- Communication via HTTP/REST
- Service discovery

✅ **API Gateway Pattern**
- Point d'entrée unique
- Routage vers microservices
- Load balancing
- CORS centralisé

✅ **Configuration Externalisée**
- Config Server centralisé
- Variables d'environnement
- Profils Spring (dev, prod, etc.)

### Code

✅ **Layered Architecture**
- Controller (présentation)
- Service (logique métier)
- Repository (accès données)

✅ **DTO Pattern**
- Séparation Entity / DTO
- Mapper pour conversion
- Validation sur DTO

✅ **Repository Pattern**
- Abstraction de la persistance
- Spring Data JPA
- Méthodes de requête personnalisées

✅ **Exception Handling**
- @ControllerAdvice
- Réponses structurées
- Codes HTTP appropriés

---

## Évolutivité

### Scalabilité Horizontale

```
API Gateway (Load Balancer)
        │
        ├─► ms-dons (instance 1) → MySQL
        ├─► ms-dons (instance 2) → MySQL
        └─► ms-dons (instance 3) → MySQL
```

Grâce à Eureka, on peut démarrer plusieurs instances de ms-dons qui seront automatiquement découvertes et load-balancées par l'API Gateway.

### Ajout de Nouveaux Microservices

```
1. Créer le microservice
2. Ajouter la config dans config-server
3. Enregistrer dans Eureka
4. Ajouter la route dans API Gateway
5. ✅ Prêt !
```

---

## Sécurité (Points à améliorer en production)

⚠️ **Actuellement** (développement local) :
- Pas d'authentification
- Pas d'autorisation
- CORS ouvert pour localhost

✅ **En production, ajouter** :
- Spring Security (OAuth2 / JWT)
- HTTPS (TLS/SSL)
- Rate Limiting
- API Keys
- Chiffrement des données sensibles
- Logs d'audit

---

**Documentation créée pour ZeroRebut - ms-dons**
