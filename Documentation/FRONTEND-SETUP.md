# 🌐 Setup du Frontend Angular - ZeroRebut

Guide complet pour installer et lancer le frontend Angular 18 pour le ms-dons.

## ✅ Prérequis

- **Node.js** 18+ (vérifier avec `node -v`)
- **npm** 9+ (vérifier avec `npm -v`)
- **Angular CLI** 18+

## 🔧 Installation

### Étape 1 : Vérifier les prérequis

```bash
node -v         # Doit afficher v18.0.0 ou supérieur
npm -v          # Doit afficher 9.0.0 ou supérieur
ng version      # Si Angular CLI est installé
```

### Étape 2 : Installer Angular CLI (si nécessaire)

```bash
npm install -g @angular/cli@latest
```

### Étape 3 : Installer les dépendances du projet

```bash
cd Frontend

# Option A : Installation standard
npm install

# Option B : Si problèmes avec npm, utiliser npx
npx npm@latest install

# Option C : Si problèmes de peer dependencies
npm install --legacy-peer-deps

# Option D : Clean install (nucléaire)
rm -r node_modules package-lock.json
npm cache clean --force
npm install
```

### Étape 4 : Vérifier l'installation

```bash
# Check que les dépendances sont installées
ls node_modules | grep @angular

# Vérifier que les fichiers sources sont présents
ls src/app/
# Doit afficher: app.component.ts, app.config.ts, app.routes.ts, core/, features/, shared/
```

## 🚀 Lancer le Frontend

### Avec npm

```bash
cd Frontend

# Lancer le serveur de dev
npm start
# ou
npm run start

# Lancer et ouvrir navigateur automatiquement
ng serve -o
```

### Avec Angular CLI directement

```bash
ng serve --open
# ou sans ouvrir le navigateur
ng serve
```

Le serveur démarrera sur **http://localhost:4200**

## ✅ Vérification du Lancement

Après le lancement, vérifier:

1. **Angular est démarré** : Voir "✔ Compiled successfully" dans le terminal
2. **Accès au site** : http://localhost:4200 s'ouvre dans le navigateur
3. **Navbar visible** : Logo et menu visibles en haut
4. **Page d'accueil** : Voir le formulaire d'accueil avec boutons

## 🔗 Configuration du Backend

Avant de tester l'API, assurer que:

1. **Config Server** est en cours: http://localhost:8888
2. **Eureka** est en cours: http://localhost:8761
3. **API Gateway** est en cours: http://localhost:8080
4. **ms-dons** est en cours: http://localhost:8081

L'URL de l'API Gateway est configurée dans:
```
Frontend/src/app/core/interceptors/api.interceptor.ts
const gatewayUrl = 'http://localhost:8080';
```

## 📋 Pages Disponibles

Après lancement, les pages suivantes sont accessibles:

| URL | Description |
|-----|-----------|
| http://localhost:4200 | Redirect vers /home |
| http://localhost:4200/home | 🏠 Accueil avec présentation |
| http://localhost:4200/dons | 📋 Liste tous les dons |
| http://localhost:4200/dons/new | ➕ Créer un nouveau don |
| http://localhost:4200/dons/1 | 👁️ Détail d'un don |
| http://localhost:4200/dons/1/edit | ✏️ Modifier un don |

## 🧪 Tester l'Application

### 1. Vérifier la connexion à l'API

```bash
# Dans le terminal, vous verrez:
# "API Response: http://localhost:8080/api/dons 200"
```

### 2. Tester depuis le navigateur

1. Aller à http://localhost:4200/dons
2. Voir la liste des 5 dons pré-chargés
3. Filtrer par type, statut, ou rechercher
4. Cliquer sur un don pour voir les détails
5. Modifier ou supprimer un don
6. Créer un nouveau don

### 3. Vérifier les erreurs en console

```bash
# Dans le terminal où ng serve tourne:
# Voir les erreurs d'API ou de compilation

# Dans la console du navigateur (F12):
# Voir les requêtes HTTP et réponses
```

## 🛠️ Troubleshooting

### Problème: "Module not found" ou "Cannot find angular"

**Solution**:
```bash
rm -r node_modules
npm cache clean --force
npm install
```

### Problème: Port 4200 déjà en utilisation

**Solution**:
```bash
# Lancer sur un autre port
ng serve --port 4300 --open
```

### Problème: "Cannot GET /api/dons" - API not responding

**Solution**:
1. Vérifier que API Gateway est en cours: `curl http://localhost:8080`
2. Vérifier que ms-dons est en cours: `curl http://localhost:8081/api/dons`
3. Vérifier que Config Server a la bonne config

### Problème: CORS errors

**Solution**:
1. Vérifier la configuration CORS dans API Gateway
2. Vérifier que les requêtes passent par http://localhost:8080 (gateway)

### Problème: "No provider for HttpClient"

**Solution**:
Cet error ne devrait pas arriver (HttpClient est configuré dans app.config.ts).
Si erreur, reconstruire avec:
```bash
npm install
ng build
ng serve
```

## 📦 Structure des fichiers créés

```
Frontend/src/app/
├── app.component.ts              # Component racine avec router
├── app.config.ts                 # Configuration Angular
├── app.routes.ts                 # Routes de l'app
├── core/
│   ├── models/
│   │   └── don.model.ts          # Model Don, TypeDon, StatutDon
│   ├── services/
│   │   └── dons.service.ts       # Service API pour dons
│   └── interceptors/
│       └── api.interceptor.ts    # Interceptor pour requêtes HTTP
├── features/
│   ├── home/
│   │   └── home.component.ts     # Page d'accueil
│   └── dons/
│       └── pages/
│           ├── dons-list/
│           │   └── dons-list.component.ts       # Liste avec filtres
│           ├── dons-form/
│           │   └── dons-form.component.ts       # Créer/Modifier
│           └── dons-detail/
│               └── dons-detail.component.ts     # Détail d'un don
└── shared/
    └── components/
        └── navbar/
            └── navbar.component.ts   # Barre de navigation
```

## 🎨 Customisation

### Changer la couleur primaire

Modifier dans les components (chercher `#667eea`):
```css
background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
```

### Ajouter un nouveau filtre

Modifier `dons-list.component.ts`:
1. Ajouter le champ dans le formulaire
2. Ajouter la logique de filtrage dans `applyFilters()`

### Changer l'URL de l'API

Modifier `api.interceptor.ts`:
```typescript
const gatewayUrl = 'http://localhost:8080'; // Changer ici
```

## 📚 Ressources

- [Angular Documentation](https://angular.io/docs)
- [Angular CLI Commands](https://angular.io/cli)
- [RxJS Documentation](https://rxjs.dev/)
- [TypeScript Handbook](https://www.typescriptlang.org/docs/)

## ✅ Checklist avant production

- [ ] Vérifier que tous les endpoints fonctionnent
- [ ] Tester la création, modification, suppression de dons
- [ ] Vérifier les filtres et recherche
- [ ] Tester sur mobile et tablet
- [ ] Vérifier les logs du navigateur (F12)
- [ ] Mettre à jour les URLs pour production
- [ ] Générer le build production: `ng build --configuration production`
- [ ] Déployer le contenu de `dist/` sur le serveur web

## 🚀 Build pour Production

```bash
# Générer le build optimisé
ng build --configuration production

# Le résultat est dans dist/zerorebut-dons/
# Déployer cette dossier sur un serveur web (nginx, apache, etc.)
```

---

**Besoin d'aide?** Consulter:
- `README.md` - Vue d'ensemble du projet
- `Documentation/README-LANCEMENT.md` - Guide complet
- Backend logs pour erreurs API
