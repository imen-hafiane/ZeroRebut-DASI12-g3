# MS7 · Notifications et historique

Microservice **NestJS + MongoDB** (les autres sont en Spring Boot + MySQL/H2).

- **Entrée :** tous les événements RabbitMQ de l'échange `zerorebut.events` (file `ms-notifications.evenements`).
- **MongoDB** (`db_notifications`) : collection `notifications` (messages par utilisateur) et `historique` (trace de chaque événement, structure libre).
- **Config-server :** port, MongoDB, RabbitMQ et Eureka viennent de `ms-notifications.yml` et `application.yml`.
- **Eureka :** inscription par API REST, la gateway y accède avec `lb://ms-notifications`.

## Lancer

Node.js 20.19 ou plus ; config-server, Eureka, RabbitMQ et MongoDB démarrés.

```
npm ci
npm test
npm start
```

Swagger : http://localhost:8087/swagger-ui

## API (via la gateway, port 8090)

| Méthode | Chemin | Rôle |
|---|---|---|
| GET | `/api/notifications?lue=false&page=0&taille=20` | connecté (les siennes) |
| GET | `/api/notifications/non-lues/nombre` | connecté |
| PUT | `/api/notifications/{id}/lue` | connecté |
| PUT | `/api/notifications/lues` | connecté |
| DELETE | `/api/notifications/{id}` | connecté |
| GET | `/api/historique?type=ReservationConfirmee` | ADMIN |

## Événements notifiés

| Source | Événements |
|---|---|
| MS2 Offres | `offre.suspendue`, `offre.epuisee` |
| MS3 Réservations | `ReservationConfirmee`, `ReservationAnnulee` |
| MS4 Dons | `DonAttribue`, `AttributionDonAnnulee` |
| MS5 Collecte | `CollectePlanifiee`, `RemiseConfirmee`, `CollecteNonRecuperee` |
| MS6 Signalements | `SignalementSoumis`, `SignalementTraite` |

Les autres événements sont seulement gardés dans l'historique. Pour ajouter une notification : `src/evenements/regles.ts`.

Un message livré deux fois ne crée pas de doublon. Un message illisible part dans `ms-notifications.evenements.erreurs`. Si MongoDB est arrêté, le message reste dans RabbitMQ.
