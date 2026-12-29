# MS6 · Signalements

Le service enregistre les signalements de produits périmés ou abîmés et de paniers non conformes. Il conserve les preuves, la décision de l'administrateur et les actions demandées à MS1 et MS2.

## Essai local

Depuis la racine du dépôt, dans PowerShell avec un JDK 17 sur le `PATH`, lancer les tests puis la démo.

```powershell
Set-Location Backend/ms-signalements
$env:JAVA_HOME = Split-Path (Split-Path (Get-Command javac.exe).Source)
.\mvnw.cmd verify
.\mvnw.cmd spring-boot:test-run "-Dspring-boot.run.profiles=demo"
```

La démo écoute sur [127.0.0.1:8086](http://127.0.0.1:8086/swagger-ui.html). Elle utilise H2 en mémoire. Les données disparaissent à l'arrêt avec Ctrl+C. Config Server, Eureka, Keycloak, RabbitMQ et MySQL ne sont pas nécessaires pour cet essai.

Exécuter [signalements-tests.http](signalements-tests.http) dans VS Code avec REST Client ou ouvrir Swagger UI et cliquer sur **Authorize**. Saisir `demo-client` pour déposer un signalement et `demo-admin` pour le traiter. Utiliser `demo-autre` pour vérifier qu'un tiers ne peut pas le consulter. Ces trois jetons fonctionnent uniquement avec le profil `demo` et les classes de test, exclues du JAR.

Pour essayer une décision sans service externe, envoyer au traitement accepté le corps suivant.

```json
{
  "typeAction": "AUCUNE_ACTION",
  "motif": "Le commerçant a remplacé le produit sur place."
}
```

## Parcours REST

Les routes passent aussi par la Gateway sur le port 8080 quand l'infrastructure est démarrée.

| Méthode et chemin | Accès | Effet |
| --- | --- | --- |
| `POST /api/signalements` | Utilisateur connecté | Crée et soumet le dossier |
| `GET /api/signalements` | Auteur ou ADMIN | Liste paginée des dossiers accessibles |
| `GET /api/signalements/{id}` | Auteur ou ADMIN | Détail, preuves et historique |
| `PUT /api/signalements/{id}` | Auteur | Modifie la description et éventuellement la priorité |
| `POST /api/signalements/{id}/preuves` | Auteur | Ajoute une URL HTTP(S) et son type MIME |
| `DELETE /api/signalements/{id}/preuves/{idPreuve}` | Auteur | Retire une preuve du dossier |
| `PUT /api/signalements/{id}/examiner` | ADMIN | Passe le dossier à `EN_COURS` |
| `PUT /api/signalements/{id}/traiter` | ADMIN | Décide et renvoie `idTraitement` |
| `POST /api/traitements/{id}/actions` | ADMIN | Enregistre et tente une action sur un traitement accepté |

La liste est triée du plus récent au plus ancien. Les filtres sont `statut`, `type`, `priorite`, `idOffre`, `page` (à partir de 0) et `size` (1 à 100).

### Règles retenues

- `PRODUIT_PERIME` et `PRODUIT_ABIME` demandent un `idProduit`. Pour `PANIER_NON_CONFORME`, indiquer `idOffre` ou `idCollecte`. La priorité par défaut est `MOYENNE`.
- La soumission est immédiate. Seuls les dossiers `SOUMIS` restent modifiables. Les photos JPEG, PNG et WebP doivent déjà être hébergées. MS6 stocke leur URL et leur type MIME.
- L'examen est facultatif. La décision `ACCEPTE` donne le statut `RESOLU`, `REJETE` donne `REJETE`. Une seule décision définitive est autorisée.
- `SUSPENDRE_OFFRE` exige comme `idEntiteCible` l'offre signalée. `BLOQUER_LOT` attend l'identifiant du lot fourni par l'administrateur, distinct de l'identifiant produit. MS6 ne peut pas vérifier l'appartenance du lot avec les contrats actuels. `AUCUNE_ACTION` se déclare sans cible.
- La réponse HTTP 201 confirme l'enregistrement de l'action. Vérifier son `statut` pour connaître le résultat. Une erreur HTTP ou l'indisponibilité d'un service donne `ECHOUEE`. Une nouvelle demande est alors possible et la tentative précédente reste visible. Vérifier l'état de la cible avant de réessayer après un délai dépassé. Une demande interrompue après enregistrement peut rester `DEMANDEE`.

## Avec les services du projet

Démarrer MySQL, Config Server, Eureka et Keycloak. Les paramètres du port 8086 et de la base `db_signalements` viennent de [ms-signalements.yml](../config-server/src/main/resources/config/ms-signalements.yml). Définir `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_USER` et `MYSQL_PASSWORD` selon l'environnement. Adapter `CONFIG_HOST` et `EUREKA_HOST` si nécessaire.

```powershell
.\mvnw.cmd spring-boot:run
```

Les appels utilisent un jeton Bearer Keycloak. `KEYCLOAK_ISSUER` vaut par défaut `http://localhost:8180/realms/foodsave`. MS6 lit l'identité dans `sub` et le rôle `ADMIN` dans `realm_access.roles`. Les identifiants d'auteur et d'administrateur ne sont pas fournis par le JSON.

OpenFeign utilise Eureka pour joindre `ms-offres` sur `PUT /api/offres/{id}/suspendre` et `ms-stocks` sur `PUT /api/lots/{id}/bloquer`. La route de blocage correspond au contrat du diagramme MS1 et reste à intégrer côté stocks. En démo, ces services sont absents. Les tests lancent un serveur HTTP local pour vérifier les chemins, les succès et les échecs.

Pour publier sur RabbitMQ, définir `SIGNALEMENTS_RABBITMQ_ENABLED=true` et les variables Spring `SPRING_RABBITMQ_HOST`, `SPRING_RABBITMQ_USERNAME` et `SPRING_RABBITMQ_PASSWORD`. Après validation de chaque transaction, MS6 envoie un message JSON sur l'échange topic `zerorebut.events` avec la clé `SignalementSoumis`, `SignalementTraite` ou `ActionCorrectiveDemandee`. La publication est désactivée par défaut. Le consommateur doit lier sa file à l'échange. Les erreurs de publication sont journalisées sans réémission automatique.
