# ZeroRebut · Plateforme anti-gaspillage alimentaire

Projet AWD · Classe 4DAS-I12 · Groupe 3 · ESPRIT 2026-2027

## Description
Plateforme en microservices qui met en relation **commerçants**, **consommateurs** et **associations** : gestion des stocks et alertes péremption, paniers à prix réduits, dons alimentaires, collecte par QR code et signalements.

## Infrastructure & Microservices

| Service | Port | Base / Rôle |
| --- | --- | --- |
| **Eureka Server** | `8761` | Annuaire des microservices |
| **Config Server** | `8888` | Configuration centralisée |
| **API Gateway** | `8080` | Routage + sécurité JWT Keycloak |
| **Keycloak** | `8180` | Authentification & rôles (`foodsave`) |
| **RabbitMQ** | `5672` / `15672` | Messagerie asynchrone |
| **MS1 · Stocks** (`ms-stocks`) | `8081` | MySQL (`db_stocks`) |
| **MS2 · Offres** (`ms-offres`) | `8082` | MySQL (`db_offres`) |
| **MS3 · Réservations** (`ms-reservations`) | `8083` | MySQL (`db_reservations`) |
| **MS4 · Dons** (`ms-dons`) | `8084` | MySQL (`db_dons`) |
| **MS5 · Collecte** (`ms-collecte`) | `8085` | MySQL (`db_collectes`) |
| **MS6 · Signalements** (`ms-signalements`) | `8086` | MySQL (`db_signalements`) |
| **MS7 · Notifications** (`ms-notifications`) | `8087` | MongoDB (`db_notifications`) |

## Technologies
Java 17 · Spring Boot 3.3.6 · Spring Cloud (Gateway, Eureka, Config, OpenFeign) · RabbitMQ · Keycloak · MySQL · MongoDB · Angular · Docker · Swagger (OpenAPI)

## Lancement rapide
1. **Docker (RabbitMQ + Keycloak)** :
   ```powershell
   docker compose -f docker-compose.dev.yml up -d rabbitmq keycloak
   ```
2. **Backend (dans l'ordre)** :
   - `eureka-server` (`8761`)
   - `config-server` (`8888`)
   - `api-gateway` (`8080`) et les microservices (`ms-stocks`, `ms-offres`, etc.)

## Liens utiles en local
- **Eureka** : http://localhost:8761
- **Keycloak** : http://localhost:8180 (`admin` / `admin`)
- **RabbitMQ** : http://localhost:15672 (`guest` / `guest`)
- **MS1 Stocks (UI & Swagger)** : http://localhost:8081/ · http://localhost:8081/swagger-ui.html

## Structure du dépôt
- `Backend/` : microservices, `api-gateway`, `eureka-server`, `config-server`
- `Frontend/` : application Angular
- `Documentation/` : diagrammes, templates et dossier technique
- `infra/keycloak/` : configuration du realm `foodsave`
- `docker-compose.dev.yml` : infrastructure Docker locale
