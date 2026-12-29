# InsurBridge — Frontend

Une seule application Angular, une page par microservice :
- `/customers` : clients (MS1) — `src/app/customers/`
- `/policies` : contrats (MS2) — `src/app/policies/`
- `/claims` : sinistres (MS3) — `src/app/claims/`
- `/risks` : analyse des risques (MS5 Python) — `src/app/risks/`
- `/my-space` : espace du client connecté (MS1, `/api/me`) — `src/app/my-space/`
- `/payments` : paiements et indemnisations (MS4) — `src/app/payments/`

Pour ajouter une page : créer un dossier dans `src/app/`, puis une ligne dans `app.routes.ts` et une ligne dans `pages` (`app.component.ts`).

Connexion : `src/app/auth/`. Les droits par rôle sont dans `permissions.ts` et doivent rester identiques à `SecurityConfig.java` (Gateway).

Composants communs, dans `src/app/shared/` : `app-select` (liste déroulante), `app-date` (calendrier), `app-field-error` (message sous un champ), `app-tabs` (filtre par statut), `app-steps` (étapes d'un dossier), `ConfirmService` (fenêtre de confirmation).

## Développement local
Prérequis : Node.js 22 et npm.

```bash
cd Frontend
npm install
npm start
```

Ouvrir http://localhost:4200. Le proxy Angular redirige `/api` vers `http://localhost:8089`.

## Build
```bash
npm run build
```

## Docker
Le frontend est construit automatiquement par le service `frontend` du `docker-compose.yml`.
Interface : http://localhost:4200.
