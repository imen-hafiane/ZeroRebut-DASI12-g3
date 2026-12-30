# ZeroRebut · Plateforme anti-gaspillage alimentaire

Projet AWD · Classe 4DAS-I12 · Groupe 3 · ESPRIT 2026-2027

## Description du projet & focus sur MS1 (Gestion des Stocks)

**ZeroRebut** est une plateforme en architecture microservices qui met en relation **commerçants**, **consommateurs** et **associations** afin de réduire le gaspillage alimentaire : les commerçants peuvent valoriser leurs invendus via des paniers à prix réduits ou des dons alimentaires, tandis que la récupération est sécurisée par QR code et encadrée par un module de signalements.

Au cœur de cette chaîne, le microservice **MS1 · Gestion des Stocks (`ms-stocks`, port 8081)** constitue le point de départ du cycle de vie des produits : il gère l'inventaire des commerçants dans MySQL (`db_stocks`) à travers deux tables liées (`articles_stock` et `mouvements_stock` en relation One-to-Many) afin d'assurer la traçabilité complète de chaque entrée, ajustement, réservation, libération ou mise au rebut. Il calcule automatiquement l'état des produits selon leur date limite de consommation (`PROCHE_PEREMPTION`, `PERIME`), détecte les seuils critiques de quantité et fournit aux autres microservices — notamment **MS2 (`ms-offres`)** via OpenFeign et **MS4 (`ms-dons`)** — les opérations de réservation et de compensation de stock, tout en étant exposé derrière l'**API Gateway** sécurisée par **Keycloak**, découvert via **Eureka** et configuré par **Config Server**.

## Équipe et microservices

| Service | Port | Base / Rôle |
| --- | --- | --- |
| Eureka Server | 8761 | Annuaire de découverte des microservices |
| Config Server | 8888 | Configuration centralisée |
| API Gateway | 8080 | Routage et sécurité JWT Keycloak |
| Keycloak | 8180 | Authentification et rôles (`foodsave`) |
| RabbitMQ | 5672 / 15672 | Messagerie asynchrone |
| MS1 · Stocks | 8081 | MySQL (`db_stocks`) · Stocks, alertes DLC et mouvements |
| MS2 · Offres | 8082 | MySQL (`db_offres`) · Paniers anti-gaspillage |
| MS3 · Réservations | 8083 | MySQL (`db_reservations`) · Commandes et paiements |
| MS4 · Dons | 8084 | MySQL (`db_dons`) · Dons aux associations |
| MS5 · Collecte | 8085 | MySQL (`db_collectes`) · Créneaux et QR codes |
| MS6 · Signalements | 8086 | MySQL (`db_signalements`) · Signalements et actions correctives |
| MS7 · Notifications | 8087 | MongoDB (`db_notifications`) · Notifications et historique |

## Endpoints principaux de MS1 · Stocks (`/api/v1/stocks`)

| Opération | Endpoints |
| --- | --- |
| CRUD articles | `GET /`, `GET /{id}`, `GET /commercant/{idCommercant}`, `POST /`, `PUT /{id}`, `DELETE /{id}` |
| Alertes anti-gaspillage | `GET /commercant/{id}/alertes-peremption`, `GET /commercant/{id}/seuil-critique`, `GET /commercant/{id}/synthese` |
| Inter-microservices & Traçabilité | `POST /{id}/reserver-offre`, `POST /{id}/reserver-don`, `POST /{id}/liberer`, `POST /{id}/rebuter`, `GET /{id}/mouvements` |
| Documentation & Santé | `/swagger-ui.html` (OpenAPI), `/actuator/health` (`StockHealthIndicator`), `/` (interface web) |

## Technologies
Java 17 · Spring Boot 3.3.6 · Spring Cloud (Gateway, Eureka, Config, OpenFeign) · RabbitMQ · Keycloak · MySQL · MongoDB · H2 · Swagger / OpenAPI · Angular · Docker

## Démarrage rapide
1. Lancer RabbitMQ et Keycloak avec Docker : `docker compose -f docker-compose.dev.yml up -d rabbitmq keycloak`
2. Démarrer `eureka-server` (8761), puis `config-server` (8888), puis `api-gateway` (8080) et les microservices (dont `ms-stocks` sur `8081`).
3. Tester `ms-stocks` (sur H2 en mémoire) : `cd Backend/ms-stocks && .\mvnw.cmd test`

## Structure du dépôt
- `Backend/` : microservices (`ms-stocks` à `ms-notifications`), `api-gateway`, `eureka-server`, `config-server`
- `Frontend/` : application Angular
- `Documentation/` : présentation, diagrammes et dossier technique
- `infra/keycloak/` : configuration du realm Keycloak (`foodsave-realm.json`)
- `docker-compose.dev.yml` : infrastructure Docker locale
