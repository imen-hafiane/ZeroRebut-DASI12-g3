# 📤 INSTRUCTIONS DE PUSH VERS GITHUB

## ⚠️ PROBLÈME TECHNIQUE

Il y a un problème de fichier `.git/index.lock` qui bloque les opérations Git.

**Solution immédiate :**

### Étape 1 : Nettoyer Git
```powershell
cd C:\Users\ghali\OneDrive\Desktop\zerorebut\ZeroRebut-DASI12-g3
Remove-Item -Path .git/index.lock -Force -ErrorAction SilentlyContinue
Remove-Item -Path .git/*.lock -Force -ErrorAction SilentlyContinue
taskkill /F /IM git.exe /IM ssh.exe /IM ssh-agent.exe 2>nul
Start-Sleep -Seconds 3
```

### Étape 2 : Créer la branche et faire le commit
```powershell
# Créer la branche ms-dons à partir de main
git fetch origin main
git checkout -b ms-dons origin/main

# Ajouter tous les fichiers ms-dons
git add Backend/ms-dons/
git add *.md
git add *.bat
git add *.ps1
git add *.sql
git add .gitignore
git add Backend/config-server/src/main/resources/config/ms-dons.yml

# Vérifier les fichiers à committer
git status

# Committer
git commit -m "feat(ms-dons): développement complet du microservice dons

- Entités JPA: Don, TypeDon, StatutDon
- Repository avec méthodes de recherche avancée
- Service avec logique métier complète
- Controller REST avec 11 endpoints
- DTO et Mapper pour conversion
- Validation et gestion d'erreurs centralisée
- Intégration Config Server + Eureka
- Base de données H2 (en mémoire) pour dev/test
- 5 dons de test inclus
- Documentation exhaustive
- Scripts de démarrage automatiques
- Collection Postman pour tests"

# Push vers la branche ms-dons
git push -u origin ms-dons
```

### Étape 3 : Créer la Pull Request
```powershell
# Avec GitHub CLI
gh pr create --base main --head ms-dons --title "feat(ms-dons): Microservice de gestion des dons" --body "## Description
Développement complet du microservice ms-dons pour la gestion des dons alimentaires et non-alimentaires.

## Fonctionnalités
- CRUD complet des dons
- Filtres par statut, type, donateur, bénéficiaire
- Gestion des réservations
- Validation automatique des données
- Intégration Config Server + Eureka
- API REST complète (11 endpoints)
- Données de test incluses

## Tests Effectués
- ✅ Config Server (port 8888)
- ✅ Eureka Server (port 8761)
- ✅ ms-dons API (port 8081)
- ✅ API Gateway (port 8080)
- ✅ 5 endpoints testés avec succès

## Documentation
- README-LANCEMENT.md : Guide de démarrage
- GUIDE-MYSQL-RAPIDE.md : Configuration MySQL
- QUICK-START.md : Démarrage rapide
- ARCHITECTURE.md : Architecture complète
- Backend/ms-dons/README.md : Documentation technique"
```

---

## 🔗 Fichiers à Inclure dans le Commit

### Code ms-dons
- ✅ `Backend/ms-dons/src/` (toutes les classes Java)
- ✅ `Backend/ms-dons/pom.xml` (dépendances)
- ✅ `Backend/ms-dons/README.md`
- ✅ `Backend/ms-dons/postman-collection.json`
- ✅ `Backend/ms-dons/init-mysql.sql`
- ✅ `Backend/ms-dons/.env.example`
- ✅ `Backend/ms-dons/src/main/resources/data.sql`

### Infrastructure (modifications minimales)
- ✅ `.gitignore` (mis à jour)
- ✅ `Backend/config-server/src/main/resources/config/ms-dons.yml` (activation H2)

### Documentation
- ✅ `README-LANCEMENT.md`
- ✅ `GUIDE-MYSQL-RAPIDE.md`
- ✅ `QUICK-START.md`
- ✅ `CHECKLIST-DEMARRAGE.md`
- ✅ `RESUME-FINAL.md`
- ✅ `RECAP-MS-DONS.md`
- ✅ `ARCHITECTURE.md`
- ✅ `CONFIG-MYSQL-MANUEL.md`

### Scripts
- ✅ `start-all.bat`
- ✅ `start-all.ps1`
- ✅ `stop-all.bat`
- ✅ `test-api.ps1`
- ✅ `configure-mysql-auto.ps1`
- ✅ `setup-mysql-simple.sql`

---

## ⚠️ NE PAS INCLURE

- ❌ `.env` (fichier local avec mots de passe)
- ❌ `target/` (fichiers compilés)
- ❌ `.idea/` (fichiers IDE)
- ❌ `node_modules/`
- ❌ `*.log`
- ❌ `hs_err_pid*.log`

---

## ✅ Vérification Avant Push

```powershell
# Vérifier que seuls nos fichiers sont commités
git diff --cached --name-only

# Vérifier qu'aucun secret n'est inclus
git diff --cached | Select-String -Pattern "password|secret|token" -ErrorAction SilentlyContinue
```

---

**Une fois le push effectué, la branche ms-dons sera sur GitHub et prête pour la Pull Request ! 🚀**
