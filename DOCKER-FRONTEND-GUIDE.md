# Livrable Zeineb — TP Docker 1, TP Docker 2 et Frontend MS4

Ce dossier complète le ZIP du projet sans remplacer les sources métier des autres membres.

## Ce qui a été ajouté
- `Backend/Microservices/payments-service/Dockerfile` : TP 1, build Maven multi-stage et image Java 17.
- Dockerfiles pour les autres modules Java présents, nécessaires au Compose global.
- `Backend/Microservices/risk-analytics-python/Dockerfile` pour le MS5 Python réellement configuré dans ce dépôt.
- `docker-compose.yml` : MySQL, MongoDB, RabbitMQ, Eureka, MS1, MS2, MS3, MS4, MS5 Python, Gateway et frontend.
- `Frontend/` : application Angular MS4 (paiements et indemnisations), formulaires, tableaux, recherche, détails et changements de statut.
- `payments-service/application.yml` rendu configurable par variables d'environnement afin que `localhost` ne soit pas utilisé depuis un conteneur.

## Important : composants absents du ZIP
Le ZIP ne contient pas de Config Server ni de Keycloak. Ils ne sont donc pas inventés ou ajoutés à Compose. Le Gateway et Eureka sont présents. La sécurité Keycloak devra être intégrée lorsque le module sera disponible et configuré par l'équipe.

Le dossier `risk-analytics-center` Java existe mais le code Python `risk-analytics-python` contient le démarrage FastAPI, MongoDB, RabbitMQ et l'enregistrement Eureka du MS5. Compose utilise cette implémentation Python, pas le module Java vide.

## Lancer tout le projet avec Docker Desktop
1. Installer et démarrer Docker Desktop.
2. Extraire le ZIP complet du projet.
3. Ouvrir un terminal à la racine `insurBridge-4actuariat-g8`.
4. Créer `.env` à partir de `.env.example` :
   - PowerShell : `Copy-Item .env.example .env`
   - CMD : `copy .env.example .env`
5. Lancer :
   ```bash
   docker compose up --build -d
   ```
6. Vérifier :
   ```bash
   docker compose ps
   docker compose logs -f payments-service
   ```
7. Ouvrir :
   - Frontend : http://localhost:4200
   - Eureka : http://localhost:8761
   - RabbitMQ : http://localhost:15672 (guest / guest)
   - Payments Swagger direct : http://localhost:8084/swagger-ui/index.html
   - Gateway : http://localhost:8089

## TP 1 — Dockeriser seulement Payments
À la racine du projet :
```bash
docker build -t insurbridge/payments-service:1.0 ./Backend/Microservices/payments-service
```
Pour le lancer avec ses dépendances, préférer Docker Compose. Le conteneur Payments a besoin de MySQL et Eureka. Le listener RabbitMQ reste désactivé par défaut, car le producteur ClaimApproved doit être confirmé. Pour l'activer après validation du contrat de queue :
- dans `.env`, mettre `APP_RABBIT_LISTENER_ENABLED=true`
- relancer `docker compose up -d --build payments-service`

## Frontend seul en mode développement
```bash
cd Frontend
npm install
npm start
```
Ouvrir http://localhost:4200. Le proxy local cible le Gateway sur le port 8089. Il faut donc que le backend et Gateway soient démarrés.

## Commandes utiles
```bash
docker compose ps
docker compose logs -f payments-service
docker compose logs -f gateway
docker compose down
```
Pour supprimer aussi les bases de données (ATTENTION : perte des données) :
```bash
docker compose down -v
```

## Ports utilisés
- 4200 : Angular / Nginx
- 8081 : Customer
- 8083 : Policy
- 8084 : Payments
- 8085 : Claims
- 8086 : MS5 Python
- 8089 : Gateway
- 8761 : Eureka
- 3307 (hôte) → 3306 (MySQL conteneur)
- 27018 (hôte) → 27017 (MongoDB conteneur)
- 5672 / 15672 : RabbitMQ AMQP / Management

## Points à valider avec l'équipe avant la démonstration
- Le producteur MS3 publie bien `ClaimApproved` dans `claim.approved.queue` et avec les champs attendus par `ClaimApprovedEvent`.
- Le listener Payments est activé seulement quand ce contrat est confirmé.
- Les identifiants et noms de files RabbitMQ de MS5 sont cohérents avec le producteur MS3.
- Les API du Gateway et les services sont bien enregistrés dans Eureka.
- Les dépendances Spring Boot / Spring Cloud des POM de l'équipe sont compatibles. Le build Docker les résout au moment du `docker compose up --build`.
- Config Server et Keycloak ne figurent pas dans ce ZIP ; ne pas présenter leur intégration comme terminée.

## Endpoints MS4 utilisés par l'interface
- `GET /api/payments`
- `POST /api/payments`
- `GET /api/payments/{id}` (API disponible, détails affichés depuis la liste)
- `GET /api/payments/customer/{customerId}` (filtre client côté interface)
- `PATCH /api/payments/{id}/status?status=...`
- `GET /api/compensations`
- `GET /api/compensations/{id}` (API disponible, détails affichés depuis la liste)
- `PATCH /api/compensations/{id}/status?status=...`

Les statuts proposés dans l'interface respectent les transitions codées dans le service Payments.
