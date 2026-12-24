# InsurBridge — Frontend MS4 Payments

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
