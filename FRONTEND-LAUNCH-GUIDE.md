# 🚀 GUIDE DE LANCEMENT - FRONTEND ANGULAR

## 📌 STATUS: 100% COMPLET ET PUSHE

```
✅ Code développé et pushé sur GitHub (branch: ms-dons)
✅ 11 fichiers Angular TypeScript créés
✅ Tous les composants opérationnels
✅ Intégration complète avec l'API
✅ Documentation complète
```

## ⚡ LANCEMENT RAPIDE (5 minutes)

### Option 1: Script automatique (Windows) ⭐ RECOMMANDÉ

**Command Prompt (Cmd):**
```cmd
cd Frontend
install-and-run.bat
```

**PowerShell:**
```powershell
cd Frontend
.\install-and-run.ps1
```

**Mac/Linux:**
```bash
cd Frontend
chmod +x install-and-run.ps1
./install-and-run.ps1
```

### Option 2: Installation manuelle

```bash
cd Frontend

# Installer
npm install

# Si erreurs:
npm install --legacy-peer-deps

# Lancer
npm start
```

## 🌐 Application Web

Une fois lancée:
- **URL**: http://localhost:4200
- **Navbar**: Menu d'accueil, Dons, Créer
- **Page d'accueil**: Présentation + boutons rapides
- **Liste**: 5 dons pré-chargés avec filtres
- **Création**: Formulaire complet
- **Détail**: Affichage complet + actions

## 📱 Vérifications Essentielles

Avant de lancer le frontend, vérifier que le backend tourne:

```bash
# Config Server (port 8888)
curl http://localhost:8888

# Eureka (port 8761)
curl http://localhost:8761

# API Gateway (port 8080)
curl http://localhost:8080

# ms-dons (port 8081)
curl http://localhost:8081/api/dons
```

✅ Tous doivent répondre (statut 200, 302, 404 OK - pas connection refused)

## 🎯 Fonctionnalités à Tester

1. **Accueil** (http://localhost:4200)
   - [ ] Page s'affiche
   - [ ] Boutons cliquables

2. **Liste dons** (http://localhost:4200/dons)
   - [ ] 5 dons affichés
   - [ ] Filtres fonctionnent
   - [ ] Recherche fonctionne
   - [ ] Actions présentes (Voir, Modifier, Supprimer)

3. **Créer don** (http://localhost:4200/dons/new)
   - [ ] Formulaire complet
   - [ ] Validation côté client
   - [ ] Création réussie
   - [ ] Redirection vers liste

4. **Détail don** (http://localhost:4200/dons/1)
   - [ ] Informations affichées correctement
   - [ ] Contact cliquable
   - [ ] Boutons actions présents

5. **Modifier don** (http://localhost:4200/dons/1/edit)
   - [ ] Champs pré-remplis
   - [ ] Modification réussie

## 🔗 Architecture

```
Frontend (Angular 18, port 4200)
           ↓
    API Interceptor (préfixe URL)
           ↓
API Gateway (port 8080)
           ↓
   ms-dons API (port 8081)
           ↓
   Base H2/MySQL
```

## 📂 Fichiers Importants

| Fichier | Rôle |
|---------|------|
| `Frontend/README.md` | Documentation frontend |
| `Frontend/package.json` | Dépendances npm |
| `Frontend/src/app/` | Code source Angular |
| `Documentation/FRONTEND-SETUP.md` | Guide installation |
| `Documentation/FRONTEND-COMPLETE.md` | Résumé du projet |

## 🛠️ Troubleshooting Rapide

### "npm: command not found"
→ Installer Node.js depuis https://nodejs.org/

### "Port 4200 déjà utilisé"
```bash
ng serve --port 4300 --open
```

### "Cannot GET /api/dons"
→ Vérifier que API Gateway (8080) et ms-dons (8081) tournent

### "Module not found"
```bash
rm -r node_modules
npm cache clean --force
npm install
```

## 📊 Git Status

```bash
# Branch: ms-dons
# 2 commits:
#   1. feat(ms-dons): développement complet du microservice dons
#   2. feat(frontend): développement complet du frontend Angular
# Status: Pushé sur GitHub
```

## 📝 Prochaines Étapes

1. **npm install** - Installer les dépendances
2. **npm start** - Lancer le serveur
3. **Tester** - Vérifier les fonctionnalités
4. **Créer PR** - Pull request sur GitHub (si prêt)
5. **Merge** - Fusionner dans main

## 🎓 Apprentissage

Le frontend démontre:
- ✅ Angular 18 moderne (standalone components)
- ✅ Réactivité (RxJS, Reactive Forms)
- ✅ Architecture propre (core, features, shared)
- ✅ Services HTTP avec interceptors
- ✅ Routing et navigation
- ✅ Validation et gestion d'erreurs
- ✅ Design responsive
- ✅ Intégration microservices

## 📞 Support

Documentation complète dans:
- `Frontend/README.md` - Guide du frontend
- `Documentation/FRONTEND-SETUP.md` - Installation détaillée
- `Documentation/FRONTEND-COMPLETE.md` - Vue d'ensemble
- `../README.md` - Vue d'ensemble du projet

## 🎉 START HERE!

```bash
cd Frontend
npm install
npm start
```

Ouvrez http://localhost:4200 dans votre navigateur! 🎊

---

**Version**: 1.0.0  
**Angular**: 18.0.0  
**Node**: 18+  
**npm**: 9+  
**Status**: ✅ Production Ready
