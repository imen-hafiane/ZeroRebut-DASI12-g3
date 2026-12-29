# 🎁 ZeroRebut - Plateforme de Gestion des Dons

[![CI](https://github.com/imen-hafiane/ZeroRebut-DASI12-g3/actions/workflows/ci.yml/badge.svg)](https://github.com/imen-hafiane/ZeroRebut-DASI12-g3/actions/workflows/ci.yml)

Une application web complète pour la gestion et le partage des dons alimentaires et non-alimentaires, développée avec **Angular** (Frontend) et **Spring Boot** (Backend microservices).

## 🏗️ Architecture

### Backend Microservices (Spring Boot)
- **Config Server** (port 8888) - Configuration centralisée
- **Eureka Server** (port 8761) - Service discovery
- **API Gateway** (port 8080) - Routage des requêtes
- **ms-dons** (port 8084) - Microservice de gestion des dons

### Frontend (Angular 18)
- **Port 4200** - Application web responsive
- Interfacecomplet pour CRUD des dons
- Filtrage avancé et recherche
- Formulaires validés
- Design modern et intuitif

## 📋 Fonctionnalités

✅ **Gestion Complète des Dons**
- Créer, lire, modifier, supprimer des dons
- Filtrer par type, statut, donateur, bénéficiaire
- Recherche par libellé et description
- Gestion des informations donateur et bénéficiaire

✅ **API REST Complète**
- 11 endpoints fonctionnels
- Validation des données
- Gestion centralisée des erreurs
- Données dans MySQL

✅ **Interface Utilisateur**
- Navigation claire et intuitive
- Pages : Accueil, Liste, Détail, Créer/Modifier
- Filtres et recherche en temps réel
- Responsive design (mobile, tablet, desktop)

## 🚀 Démarrage Rapide

### Prérequis
- Node.js 18+ et npm
- Java 17+
- Maven
- MySQL 8.0

### 1. Backend - Démarrer les services

```bash
# Terminal 1 - Config Server
cd Backend/config-server
mvn spring-boot:run

# Terminal 2 - Eureka Server
cd Backend/eureka-server
mvn spring-boot:run

# Terminal 3 - API Gateway
cd Backend/api-gateway
mvn spring-boot:run

# Terminal 4 - ms-dons
cd Backend/ms-dons
mvn spring-boot:run
```

**Vérification**:
- Config Server: http://localhost:8888
- Eureka: http://localhost:8761
- API Gateway: http://localhost:8080
- ms-dons: http://localhost:8084/api/dons

### 2. Frontend - Démarrer l'application Angular

```bash
cd Frontend

# Installer les dépendances (première fois)
npm install

# Lancer le serveur de développement
npm start
# ou
ng serve -o
```

L'application s'ouvrira automatiquement sur http://localhost:4200

## 📂 Structure du Projet

```
ZeroRebut-DASI12-g3/
├── Backend/
│   ├── config-server/          # Configuration centralisée
│   ├── eureka-server/          # Service discovery
│   ├── api-gateway/            # API Gateway
│   └── ms-dons/                # Microservice dons
├── Frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── core/           # Services, models, interceptors
│   │   │   ├── features/       # Pages des dons, home
│   │   │   ├── shared/         # Navbar, composants réutilisables
│   │   │   ├── app.component.ts
│   │   │   ├── app.config.ts
│   │   │   └── app.routes.ts
│   │   ├── styles.css          # Styles globaux
│   │   ├── index.html
│   │   └── main.ts
│   ├── angular.json
│   ├── package.json
│   └── tsconfig.json
├── Documentation/              # Guides et documentation
├── .gitignore
└── README.md
```

## 🔗 Routes Principales

| Route | Description |
|-------|-----------|
| `/` | Accueil |
| `/dons` | Liste tous les dons |
| `/dons/new` | Créer un nouveau don |
| `/dons/:id` | Détail d'un don |
| `/dons/:id/edit` | Modifier un don |

## 📡 API Endpoints (ms-dons)

```
GET    /api/dons                          # Récupérer tous les dons
GET    /api/dons/{id}                     # Récupérer un don par ID
GET    /api/dons/statut/{statut}          # Filtrer par statut
GET    /api/dons/type/{type}              # Filtrer par type
GET    /api/dons/donateur/{email}         # Filtrer par donateur
GET    /api/dons/beneficiaire/{email}     # Filtrer par bénéficiaire
POST   /api/dons                          # Créer un don
PUT    /api/dons/{id}                     # Modifier un don
DELETE /api/dons/{id}                     # Supprimer un don
```

## 🛠️ Configuration

### Frontend (src/app/core/interceptors/api.interceptor.ts)
```typescript
// URL de l'API Gateway
const gatewayUrl = 'http://localhost:8080';
```

### Backend (config-server/src/main/resources/config/ms-dons.yml)
Base MySQL `db_dons`, créée automatiquement. Connexion par les variables `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_USER` et `MYSQL_PASSWORD`.

## 🗄️ Bases de données

| Service | Base |
|---|---|
| ms-stocks, ms-offres, ms-reservations, ms-dons, ms-collecte, ms-signalements | MySQL : `db_stocks`, `db_offres`, `db_reservations`, `db_dons`, `db_collectes`, `db_signalements` |
| ms-notifications | MongoDB : `db_notifications` |

Chaque microservice a sa propre base : aucun ne lit directement celle d'un autre.

## 🧪 Tests

### Tester l'API avec curl
```bash
# Récupérer tous les dons
curl http://localhost:8080/api/dons

# Créer un don
curl -X POST http://localhost:8080/api/dons \
  -H "Content-Type: application/json" \
  -d '{...}'

# Récupérer un don
curl http://localhost:8080/api/dons/1
```

### Avec Postman
- Importez la collection: `Backend/ms-dons/postman-collection.json`
- Testez les 20+ endpoints pré-configurés

### Frontend
```bash
ng test     # Lancer les tests unitaires
ng e2e      # Tests end-to-end
```

## 📚 Documentation

Voir le dossier `Documentation/`:
- `README-LANCEMENT.md` - Guide complet de démarrage
- `QUICK-START.md` - Démarrage en 5 minutes
- `ARCHITECTURE.md` - Diagrammes et architecture
- `README.md` - Documentation du ms-dons

## ⚙️ Troubleshooting

| Problème | Solution |
|----------|----------|
| Port en utilisation | Changer le port ou tuer le processus |
| Erreur CORS | Vérifier la configuration API Gateway |
| Base de données vide | Vérifier data.sql, redémarrer ms-dons |
| Angular ne démarre pas | `npm install`, vérifier Node.js 18+ |
| API non accessible | Vérifier que Config Server et ms-dons sont en cours |

## 🤝 Contribution

1. Créer une branche feature: `git checkout -b feature/ma-feature`
2. Committer: `git commit -m "feat: description"`
3. Pousser: `git push origin feature/ma-feature`
4. Créer une Pull Request

## 📝 Commits

Format standard:
- `feat(ms-dons): nouvelle fonctionnalité`
- `fix(frontend): correction du bug`
- `docs(architecture): mise à jour documentation`
- `refactor(service): restructuration du code`

## 📄 Licence

Ce projet est destiné à des fins éducatives (DASI12 - Esprit).

## 👥 Équipe

- **Frontend**: Développement Angular (dons)
- **Backend ms-dons**: Microservice complet + 11 endpoints
- **Infrastructure**: Config Server, Eureka, API Gateway
- **Autres microservices**: Travail des autres membres

## 📞 Support

Pour plus d'informations, consulter:
- `Documentation/README-LANCEMENT.md`
- `Backend/ms-dons/README.md`
- Code source avec comments détaillés

---

**🎉 Prêt à utiliser! Lancez `npm start` dans le Frontend et profitez de la plateforme ZeroRebut!**

## 🐳 Tout lancer avec Docker Compose

Seul Docker Desktop est nécessaire. Le premier lancement est long (images et dépendances à télécharger).

```
docker compose up -d --build
docker compose ps
```

Quand tous les services sont `healthy` : gateway http://localhost:8090, Eureka http://localhost:8761, Keycloak http://localhost:8180, RabbitMQ http://localhost:15672, MySQL sur le port 3307.

`docker compose down` arrête tout ; `docker compose down -v` efface aussi les données.

## 📖 Documentation des API (Swagger centralisé)

http://localhost:8090/swagger-ui.html regroupe les API de tous les services :

1. Choisir le service dans la liste en haut à droite.
2. **Authorize** > `keycloak` > cocher `openid` > se connecter (ex. `commercant` / `commercant`).
3. Ouvrir une API > **Try it out** > **Execute**. L'appel passe par la gateway, avec les droits du compte.

## 🧪 Tester le backend (Windows)

Prérequis : Java 17, Node.js 20.19+, Docker Desktop, MySQL sur le port 3306.

```powershell
powershell -ExecutionPolicy Bypass -File scripts\tests.ps1      # tests de chaque service
docker compose -f docker-compose.dev.yml up -d                  # RabbitMQ, MongoDB et Keycloak
powershell -ExecutionPolicy Bypass -File scripts\demarrer.ps1   # une fenêtre par service
powershell -ExecutionPolicy Bypass -File scripts\scenario.ps1   # scénario complet via la gateway
```
