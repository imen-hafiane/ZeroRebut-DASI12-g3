# ZeroRebut · Plateforme anti-gaspillage alimentaire

[![CI](https://github.com/imen-hafiane/ZeroRebut-DASI12-g3/actions/workflows/ci.yml/badge.svg)](https://github.com/imen-hafiane/ZeroRebut-DASI12-g3/actions/workflows/ci.yml)

Projet Applications Web Distribuées · Classe 4DAS-I12 · Groupe 3 · ESPRIT 2026-2027

ZeroRebut met en relation des **commerçants**, des **consommateurs** et des **associations** : vente de paniers à prix réduit, dons alimentaires et retrait sécurisé par QR code.

## Sommaire

1. [Architecture](#architecture)
2. [Microservices](#microservices)
3. [Technologies](#technologies)
4. [Démarrage rapide](#démarrage-rapide)
5. [Comptes de démonstration](#comptes-de-démonstration) et [parcours à essayer](#parcours-à-essayer)
6. [Documentation des API](#documentation-des-api)
7. [Sécurité](#sécurité)
8. [Communication entre les microservices](#communication-entre-les-microservices)
9. [Tests](#tests)
10. [Développement sans Docker](#développement-sans-docker)
11. [Structure du dépôt](#structure-du-dépôt)
12. [Problèmes fréquents](#problèmes-fréquents)
13. [Contribuer](#contribuer)
14. [Équipe](#équipe)

## Architecture

```mermaid
flowchart TB
    front["Frontend Angular"] --> gateway
    front -. connexion .-> keycloak["Keycloak"]
    gateway["API Gateway"]
    gateway -. vérifie le jeton .-> keycloak

    gateway --> stocks["MS1 Stocks"]
    gateway --> offres["MS2 Offres"]
    gateway --> reservations["MS3 Réservations"]
    gateway --> dons["MS4 Dons"]
    gateway --> collecte["MS5 Collecte"]
    gateway --> signalements["MS6 Signalements"]
    gateway --> notifications["MS7 Notifications"]

    offres & reservations & dons & collecte & signalements ==> rabbit{{"RabbitMQ"}}
    rabbit ==> collecte & notifications

    stocks & offres & reservations & dons & collecte & signalements --- mysql[("MySQL")]
    notifications --- mongo[("MongoDB")]
```

Tous les services s'inscrivent dans **Eureka** et lisent leur configuration dans le **Config Server**. Les appels directs entre services (OpenFeign) sont détaillés [plus bas](#communication-entre-les-microservices).

## Microservices

| Service | Rôle | Port | Base |
|---|---|---|---|
| frontend | Application Angular | 4200 | |
| config-server | Configuration centralisée | 8888 | |
| eureka-server | Annuaire des services | 8761 | |
| api-gateway | Point d'entrée unique, sécurité, Swagger | 8090 | |
| ms-stocks (MS1) | Articles, péremption, mouvements de stock | 8081 | MySQL `db_stocks` |
| ms-offres (MS2) | Paniers à prix réduit et leur cycle de vie | 8082 | MySQL `db_offres` |
| ms-reservations (MS3) | Réservations, commandes, paiement sur place | 8083 | MySQL `db_reservations` |
| ms-dons (MS4) | Dons aux associations | 8084 | MySQL `db_dons` |
| ms-collecte (MS5) | Créneaux, QR code de retrait, remise | 8085 | MySQL `db_collectes` |
| ms-signalements (MS6) | Signalements et actions correctives | 8086 | MySQL `db_signalements` |
| ms-notifications (MS7) | Notifications et historique des événements | 8087 | MongoDB `db_notifications` |

Chaque microservice a sa propre base : aucun ne lit celle d'un autre.

## Technologies

| Domaine | Outils |
|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Cloud (Gateway, Config, Eureka, OpenFeign) |
| Microservice MS7 | Node.js 22, NestJS 11, Mongoose |
| Frontend | Angular 20, keycloak-js, nginx |
| Données | MySQL 8, MongoDB 7 |
| Messages | RabbitMQ 3 |
| Sécurité | Keycloak 25 (OAuth2, JWT) |
| Déploiement et tests | Docker Compose, GitHub Actions |

## Démarrage rapide

Prérequis : **Docker Desktop**, avec environ 6 Go de mémoire disponible.

```
git clone https://github.com/imen-hafiane/ZeroRebut-DASI12-g3.git
cd ZeroRebut-DASI12-g3
docker compose up -d --build
docker compose ps
```

Le premier lancement est long (images et dépendances à télécharger). L'application est prête quand les services sont `healthy`. Pour la remplir avec des articles, des offres et un don :

```
powershell -ExecutionPolicy Bypass -File scripts\donnees-demo.ps1
```

| Adresse | Contenu | Connexion |
|---|---|---|
| **http://localhost:4200** | **Application** | comptes de démonstration |
| http://localhost:8090/swagger-ui.html | API de tous les services | comptes de démonstration |
| http://localhost:8761 | Eureka | |
| http://localhost:8180 | Console Keycloak | `admin` / `admin` |
| http://localhost:15672 | RabbitMQ | `guest` / `guest` |
| `localhost:3307` | MySQL | `root` / `root` |
| `mongodb://localhost:27017` | MongoDB | |

| Action | Commande |
|---|---|
| Voir les journaux d'un service | `docker compose logs -f ms-offres` |
| Reconstruire après un changement de code | `docker compose up -d --build` |
| Arrêter | `docker compose down` |
| Arrêter et effacer les données | `docker compose down -v` |

## Comptes de démonstration

| Utilisateur | Mot de passe | Rôle | Peut notamment |
|---|---|---|---|
| `commercant` | `commercant` | COMMERCANT | gérer son stock, ses offres et ses dons |
| `consommateur` | `consommateur` | CONSOMMATEUR | réserver et commander des paniers |
| `association` | `association` | ASSOCIATION | réserver des dons, planifier une collecte |
| `admin` | `admin` | ADMIN | traiter les signalements, gérer les comptes, voir l'historique |

Ces comptes et mots de passe servent uniquement au développement local.

Une inscription depuis le site crée un compte **consommateur**. L'administrateur peut ensuite lui donner le rôle commerçant ou association dans la page **Comptes** ; il s'applique à la prochaine connexion.

## Parcours à essayer

1. `consommateur` réserve un panier.
2. `commercant` confirme la réservation et ouvre un créneau de retrait.
3. `consommateur` commande, choisit le créneau et affiche son QR code.
4. `commercant` accepte la commande, encaisse, puis valide le code de retrait.
5. `consommateur` signale un problème, `admin` accepte et suspend l'offre.

Chaque étape crée des notifications pour les personnes concernées.

## Documentation des API

La page http://localhost:8090/swagger-ui.html regroupe les API des 7 microservices.

1. Choisir le service dans la liste en haut à droite.
2. **Authorize** > `keycloak` > cocher `openid` > se connecter.
3. Ouvrir une API > **Try it out** > **Execute**.

L'appel passe par la gateway, avec les droits du compte connecté.

## Sécurité

- **Keycloak** gère les comptes, les rôles et la page de connexion, avec un thème aux couleurs du front (`infra/keycloak-themes`). Le front utilise PKCE et ne voit jamais les mots de passe.
- **La gateway** vérifie le jeton JWT et le rôle de chaque requête : `401` sans jeton, `403` si le rôle ne suffit pas.
- **L'identité** est transmise aux services par les en-têtes `X-User-Id` et `X-User-Roles`. La gateway supprime ceux envoyés par le client.
- **Chaque service** vérifie le propriétaire : un commerçant ne modifie que ses offres, un client ne voit que ses réservations.
- **Avec Docker Compose**, les microservices ne sont pas accessibles directement, seulement par la gateway.

## Communication entre les microservices

### Synchrone : OpenFeign

| De | Vers | Scénario |
|---|---|---|
| ms-offres | ms-stocks | Publier une offre réserve les articles ; la désactiver les libère |
| ms-reservations | ms-offres | Réserver retire des paniers ; annuler ou expirer les rend |
| ms-dons | ms-stocks | Créer un don retire les articles du stock ; l'annuler les rend |
| ms-signalements | ms-offres | Suspendre une offre signalée |
| ms-signalements | ms-stocks | Bloquer un lot signalé |

### Asynchrone : RabbitMQ (échange `zerorebut.events`)

| Émetteur | Événements | Consommateurs |
|---|---|---|
| ms-reservations | `ReservationConfirmee`, `ReservationAnnulee` | ms-collecte, ms-notifications |
| ms-dons | `DonAttribue`, `AttributionDonAnnulee` | ms-collecte, ms-notifications |
| ms-collecte | `CollectePlanifiee`, `RemiseConfirmee`, `CollecteNonRecuperee` | ms-notifications |
| ms-offres | `offre.publiee`, `offre.suspendue`, `offre.epuisee`, `offre.desactivee` | ms-notifications |
| ms-signalements | `SignalementSoumis`, `SignalementTraite`, `ActionCorrectiveDemandee` | ms-notifications |

## Tests

Sous Windows, depuis la racine du projet :

| Commande | Vérifie | Prérequis |
|---|---|---|
| `powershell -ExecutionPolicy Bypass -File scripts\tests.ps1` | Tests de chaque service | Java 17, Node.js 20.19+ |
| `powershell -ExecutionPolicy Bypass -File scripts\scenario.ps1` | Parcours complet par la gateway : connexion, rôles, Feign, RabbitMQ, Swagger | application démarrée |

**GitHub Actions** lance les deux à chaque push (`.github/workflows/ci.yml`).

## Développement sans Docker

Pour lancer les services depuis le PC et garder l'infrastructure dans Docker. Prérequis : Java 17, Node.js 20.19+ et MySQL sur le port 3306.

```powershell
docker compose -f docker-compose.dev.yml up -d
$env:MYSQL_PASSWORD = "mot_de_passe_root"   # inutile si root n'a pas de mot de passe
powershell -ExecutionPolicy Bypass -File scripts\demarrer.ps1
```

Une fenêtre s'ouvre par service. Pour un lancement manuel, l'ordre est : config-server, eureka-server, microservices, api-gateway.

| Variable | Défaut | Rôle |
|---|---|---|
| `MYSQL_HOST`, `MYSQL_PORT` | `localhost`, `3306` | MySQL |
| `MYSQL_USER`, `MYSQL_PASSWORD` | `root`, vide | Compte MySQL |
| `RABBITMQ_HOST`, `MONGO_HOST` | `localhost` | RabbitMQ, MongoDB |
| `CONFIG_HOST`, `EUREKA_HOST` | `localhost` | Config Server, Eureka |
| `KEYCLOAK_ISSUER` | `http://localhost:8180/realms/foodsave` | Realm Keycloak |
| `MS5_QR_SECRET` | valeur de développement | Signature des QR codes, 32 octets minimum |

### Front seul

Avec le backend démarré et le conteneur `frontend` arrêté (`docker compose stop frontend`) :

```
cd Frontend
npm ci
npm start
```

`npm start` envoie les appels `/api` à la gateway (`proxy.conf.json`), comme nginx dans Docker : il n'y a pas de problème de CORS.

## Structure du dépôt

```
ZeroRebut-DASI12-g3/
├── Backend/
│   ├── config-server/        configuration de tous les services (resources/config)
│   ├── eureka-server/
│   ├── api-gateway/
│   ├── ms-stocks/ ... ms-signalements/   microservices Spring Boot
│   ├── ms-notifications/     microservice NestJS
│   └── Dockerfile            image commune aux services Spring Boot
├── Frontend/                 application Angular
│   └── src/app/
│       ├── coeur/            connexion, rôles, appels API, modèles
│       ├── partage/          composants réutilisés
│       └── pages/            une page par fichier, par rôle
├── infra/
│   ├── keycloak/             realm importé au démarrage
│   ├── keycloak-themes/      thème de connexion
│   └── mysql/                script de migration
├── scripts/                  tests, démarrage et scénario complet
├── .github/workflows/        intégration continue
├── docker-compose.yml        application complète
└── docker-compose.dev.yml    infrastructure seule
```

Documentation par service : [ms-dons](Backend/ms-dons/README.md), [ms-signalements](Backend/ms-signalements/README.md), [ms-notifications](Backend/ms-notifications/README.md).

## Problèmes fréquents

| Problème | Solution |
|---|---|
| `port is already allocated` | Fermer les services lancés avec `demarrer.ps1`, ou `docker compose down` |
| Un service n'est pas `healthy` | `docker compose logs --tail 40 nom-du-service` |
| Keycloak ne répond pas | Attendre une minute après son démarrage |
| Réponse `401` | Jeton absent ou expiré : se reconnecter |
| Réponse `403` | Le rôle du compte ne permet pas cette action |
| Un nouveau compte Keycloak reçoit `403` partout | Lui attribuer un rôle dans la console Keycloak |
| Le realm modifié n'est pas pris en compte | `docker compose up -d --force-recreate keycloak` (efface les comptes ajoutés à la main) |

## Contribuer

1. Partir de `main` à jour : `git checkout main`, `git pull`, puis `git checkout -b feature/ma-fonctionnalite`.
2. Lancer `scripts\tests.ps1` avant de pousser.
3. Ouvrir une pull request vers `main` et attendre que la CI soit verte.

Messages de commit : `type(service): description`, par exemple `feat(ms-offres): filtre par catégorie`. Types utilisés : `feat`, `fix`, `docs`, `test`, `ci`.

## Équipe

| Membre | Partie principale |
|---|---|
| Nour Wesleti | MS1 Stocks |
| Imen Hafiane | MS2 Offres, intégration |
| Hiba Boussi | MS3 Réservations |
| Ghalia Ouanane | MS4 Dons |
| Mohamed Ali Dahmani | MS5 Collecte |
| Salma Hadded (`pokemon2780`) | MS6 Signalements |
| Equipe | MS7 Notifications |

Projet réalisé à des fins pédagogiques à ESPRIT.
