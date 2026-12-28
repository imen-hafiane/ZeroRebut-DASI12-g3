# 🌐 Frontend - ZeroRebut Dons Management

Frontend Angular 18 complet pour la gestion des dons avec interface moderne et responsive.

## 📋 Table des matières

- [Fonctionnalités](#-fonctionnalités)
- [Installation](#-installation)
- [Lancement](#-lancement)
- [Structure](#-structure-du-projet)
- [Pages & Composants](#-pages--composants)
- [API Integration](#-api-integration)
- [Configuration](#-configuration)
- [Troubleshooting](#-troubleshooting)

## ✨ Fonctionnalités

### Pages Principales
- **🏠 Accueil**: Présentation de la plateforme avec actions rapides
- **📋 Liste des Dons**: Affichage avec filtres et recherche
- **➕ Créer Don**: Formulaire complet avec validation
- **👁️ Détail Don**: Affichage complet avec actions (modifier, supprimer)
- **✏️ Modifier Don**: Pré-remplissage et mise à jour

### Fonctionnalités
✅ **CRUD Complet** - Créer, lire, modifier, supprimer des dons  
✅ **Filtrage Avancé** - Par type, statut, donateur, bénéficiaire  
✅ **Recherche** - Par libellé et description  
✅ **Formulaires Validés** - Validation côté client et serveur  
✅ **Navigation Claire** - Navbar sticky avec navigation  
✅ **Responsive Design** - Mobile, tablet, desktop  
✅ **Gestion des Erreurs** - Messages d'erreur clairs  
✅ **Interception HTTP** - Requêtes centralisées et configurables  

## 🚀 Installation

### Prérequis
- Node.js 18+ (https://nodejs.org/)
- npm 9+ (inclus avec Node.js)
- Compte GitHub (optionnel, pour utiliser gh CLI)

### Méthode 1 : Installation Automatique (Recommandée)

**Windows - Command Prompt:**
```bash
cd Frontend
install-and-run.bat
```

**Windows - PowerShell:**
```bash
cd Frontend
.\install-and-run.ps1
```

**Mac/Linux:**
```bash
cd Frontend
chmod +x install-and-run.ps1
./install-and-run.ps1
```

### Méthode 2 : Installation Manuelle

```bash
cd Frontend

# Installer les dépendances
npm install

# Si erreurs de peer dependencies:
npm install --legacy-peer-deps

# Lancer le serveur
npm start
# ou
ng serve -o
```

## 🎯 Lancement

### Démarrer le développement

```bash
npm start
# ou
npm run start
# ou
ng serve --open
```

L'application s'ouvre automatiquement sur **http://localhost:4200**

### Options de lancement

```bash
# Ouvrir dans le navigateur automatiquement
ng serve --open

# Lancer sur un port personnalisé
ng serve --port 4300 --open

# Lancer sans navigateur
ng serve

# Mode production
ng build --configuration production
```

## 📂 Structure du Projet

```
Frontend/
├── src/
│   ├── app/
│   │   ├── app.component.ts           # Component racine
│   │   ├── app.config.ts              # Configuration Angular
│   │   ├── app.routes.ts              # Routes de l'application
│   │   │
│   │   ├── core/                      # Services, models, interceptors
│   │   │   ├── models/
│   │   │   │   └── don.model.ts       # Models: Don, TypeDon, StatutDon, Personne
│   │   │   ├── services/
│   │   │   │   └── dons.service.ts    # Service API pour requêtes HTTP
│   │   │   └── interceptors/
│   │   │       └── api.interceptor.ts # Interceptor pour toutes les requêtes
│   │   │
│   │   ├── features/                  # Pages et features
│   │   │   ├── home/
│   │   │   │   └── home.component.ts  # Page d'accueil
│   │   │   └── dons/
│   │   │       └── pages/
│   │   │           ├── dons-list/
│   │   │           │   └── dons-list.component.ts       # Liste avec filtres
│   │   │           ├── dons-form/
│   │   │           │   └── dons-form.component.ts       # Créer/Modifier
│   │   │           └── dons-detail/
│   │   │               └── dons-detail.component.ts     # Détail + actions
│   │   │
│   │   └── shared/                    # Composants réutilisables
│   │       └── components/
│   │           └── navbar/
│   │               └── navbar.component.ts   # Barre de navigation
│   │
│   ├── index.html                     # HTML racine
│   ├── styles.css                     # Styles globaux
│   └── main.ts                        # Entry point Angular
│
├── angular.json                       # Configuration Angular CLI
├── tsconfig.json                      # Configuration TypeScript
├── tsconfig.app.json                  # Configuration TypeScript App
├── package.json                       # Dépendances npm
├── install-and-run.bat                # Script d'installation Windows (Batch)
├── install-and-run.ps1                # Script d'installation Windows (PowerShell)
└── README.md                          # Ce fichier
```

## 🧩 Pages & Composants

### 🏠 HomeComponent (`home.component.ts`)
- Présentation de la plateforme
- Boutons d'accès rapides
- Statistiques et features
- Steps "Comment ça marche"

### 📋 DonsListComponent (`dons-list.component.ts`)
- Affichage en grille des dons
- **Filtres**: Type, Statut, Recherche
- Actions: Voir, Modifier, Supprimer
- Gestion des états (loading, error, empty)
- Affichage du nombre de dons

### ➕ DonsFormComponent (`dons-form.component.ts`)
- Mode création et modification
- Formulaire réactif avec validation
- Sections: Don, Donateur, Bénéficiaire
- Gestion des erreurs et states
- Pré-remplissage en mode édition

### 👁️ DonsDetailComponent (`dons-detail.component.ts`)
- Affichage complet des informations
- Sections structurées par catégorie
- Contacts cliquables (email, téléphone)
- Actions: Modifier, Supprimer
- Navigation retour

### 🧭 NavbarComponent (`navbar.component.ts`)
- Barre de navigation sticky
- Logo et titre
- Menu avec liens actifs
- Design responsive

## 🔗 API Integration

### Service: DonsService (`dons.service.ts`)

**Endpoints disponibles:**
```typescript
getAllDons()                    // GET /api/dons
getDonById(id)                  // GET /api/dons/{id}
getDonsByStatus(statut)         // GET /api/dons/statut/{statut}
getDonsByType(type)             // GET /api/dons/type/{type}
getDonsByDonateur(email)        // GET /api/dons/donateur/{email}
getDonsByBeneficiaire(email)    // GET /api/dons/beneficiaire/{email}
createDon(don)                  // POST /api/dons
updateDon(id, don)              // PUT /api/dons/{id}
deleteDon(id)                   // DELETE /api/dons/{id}
searchDons(filters)             // Recherche intelligente
```

### Interceptor: apiInterceptor

- Préfixe automatique de l'URL gateway
- Ajout headers Content-Type
- Log des réponses (console)
- Gestion des erreurs

## ⚙️ Configuration

### URL API Gateway

Modifier dans `src/app/core/interceptors/api.interceptor.ts`:
```typescript
const gatewayUrl = 'http://localhost:8080';
```

### Models

Définis dans `src/app/core/models/don.model.ts`:

**Don**
```typescript
interface Don {
  id?: number;
  libelle: string;
  description: string;
  typeDon: TypeDon;
  statutDon: StatutDon;
  quantite: number;
  unite: string;
  donateur: Personne;
  beneficiaire?: Personne;
  dateCreation?: string;
  dateModification?: string;
}
```

**TypeDon & StatutDon**
```typescript
interface TypeDon {
  nom: 'ALIMENTAIRE' | 'NON_ALIMENTAIRE' | 'MEDICAL' | 'VESTIMENTAIRE'
}

interface StatutDon {
  nom: 'DISPONIBLE' | 'RESERVE' | 'LIVRE' | 'ANNULE'
}
```

**Personne**
```typescript
interface Personne {
  id?: number;
  nom: string;
  email: string;
  telephone?: string;
  adresse?: string;
}
```

### Routes

Configurées dans `src/app/app.routes.ts`:
```
/              -> Redirect /home
/home          -> Page d'accueil
/dons          -> Liste des dons
/dons/new      -> Créer don
/dons/:id      -> Détail don
/dons/:id/edit -> Modifier don
```

## 🧪 Build & Déploiement

### Development Build

```bash
npm start
# ou
ng serve
```

### Production Build

```bash
ng build --configuration production
# Résultat: dist/zerorebut-dons/
```

### Serveur Web (Nginx Example)

```nginx
server {
    listen 80;
    server_name localhost;
    
    root /var/www/zerorebut;
    
    location / {
        try_files $uri $uri/ /index.html;
    }
    
    location /api {
        proxy_pass http://localhost:8080;
    }
}
```

## 📱 Responsive Design

Le design s'adapte automatiquement:
- **Desktop** (> 768px): 3 colonnes, full layout
- **Tablet** (600-768px): 2 colonnes, reduced padding
- **Mobile** (< 600px): 1 colonne, mobile-optimized

## 🛠️ Commandes npm

```bash
npm start                    # Lancer dev server (ng serve)
npm run build               # Build pour production
npm run watch               # Watch mode (reload auto)
npm test                    # Lancer tests unitaires
npm run ng -- --version     # Version Angular CLI

# Nettoyage
rm -r node_modules
npm cache clean --force
npm install
```

## 🐛 Troubleshooting

### "Cannot find module '@angular/...'"

```bash
rm -r node_modules
npm cache clean --force
npm install
```

### Port 4200 déjà utilisé

```bash
ng serve --port 4300 --open
```

### "Cannot GET /api/dons"

Vérifier:
1. API Gateway tourne: `http://localhost:8080`
2. ms-dons tourne: `http://localhost:8081/api/dons`
3. Config Server a les bonnes settings
4. URL dans `api.interceptor.ts` est correcte

### CORS Error

Vérifier la configuration CORS dans API Gateway:
- `src/main/java/tn/esprit/zerorebut/gateway/ApiGatewayApplication.java`
- Vérifier que l'origin `http://localhost:4200` est autorisée

### Erreur "No provider for HttpClient"

Cet erreur ne devrait pas arriver. Si elle apparaît:
```bash
npm install
ng build
ng serve
```

### Formulaire ne soumet pas

- Vérifier la validation (tous les champs requis remplis)
- Vérifier la console (F12) pour les erreurs
- Vérifier que le serveur backend répond

## 📚 Documentation Complémentaire

- `../Documentation/FRONTEND-SETUP.md` - Guide d'installation détaillé
- `../README.md` - Vue d'ensemble du projet
- `../Documentation/README-LANCEMENT.md` - Guide complet
- `../Backend/ms-dons/README.md` - Documentation ms-dons

## ✅ Checklist Avant Production

- [ ] Toutes les pages chargent
- [ ] Les filtres fonctionnent
- [ ] CRUD complet fonctionne
- [ ] Pas d'erreurs console (F12)
- [ ] Design responsive OK
- [ ] Liens "Contact" cliquables
- [ ] Messages d'erreur clairs
- [ ] API Gateway configurée
- [ ] ms-dons backend prêt
- [ ] Build production testé

## 🤝 Contribution

1. Créer une branche: `git checkout -b feature/nouvelle-feature`
2. Committer: `git commit -m "feat: description"`
3. Pousser: `git push origin feature/nouvelle-feature`
4. Créer une PR

## 📞 Support

Besoin d'aide?
- Vérifier les logs du navigateur (F12)
- Consulter `FRONTEND-SETUP.md`
- Vérifier que le backend tourne correctement
- Consulter la documentation des composants

---

**🎉 Frontend prêt à utiliser! Lancez `npm start` et profitez de ZeroRebut!**

**Version**: 1.0.0  
**Angular**: 18.0.0  
**Node**: 18+  
**npm**: 9+  
