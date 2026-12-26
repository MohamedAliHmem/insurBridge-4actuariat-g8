# InsurBridge — état de validation du livrable

## Corrections incluses

- MS4 ↔ MS2 : appel OpenFeign vers `ms2-policy`, contrôle de l'existence, de l'appartenance et de la validité de la police. MS4 récupère maintenant `premiumAmount`, `paymentFrequency` et `startDate` pour calculer le montant et la prochaine échéance. Les timeouts MS2 sont configurés (2 s connexion, 3 s lecture) et l'indisponibilité est renvoyée en HTTP 503.
- Frontend MS4 : le formulaire ne demande plus un montant ni une date d'échéance manuels ; il envoie le contrat, le client et le moyen de paiement.
- Docker global : le listener RabbitMQ Payments est configurable par `.env` et désactivé par défaut ; `.gitignore` et `.dockerignore` excluent les environnements Python et fichiers générés.
- L'idempotence MS4 sur `eventId` et `claimId`, le calcul d'indemnisation et les transitions de statuts existants sont conservés.

## Vérification runtime communiquée le 25/12/2026

Le diagnostic exécuté sur la machine Windows de l'étudiante a retourné :
- `payments-service` : conteneur UP, port 8084 publié.
- Eureka : une seule instance `PAYMENTS-SERVICE`, statut UP.
- `http://localhost:8084/v3/api-docs` : HTTP 200.
- `http://localhost:8084/swagger-ui/index.html` : HTTP 200.
- `http://localhost:8089/payments/v3/api-docs` : HTTP 200.
- `http://localhost:8089/swagger-ui.html` : HTTP 200.

## Points bloquants à faire valider avec les responsables MS3 / équipe

1. Le producteur `ClaimApproved` actuellement présent dans MS3 utilise `claimedAmount` comme `approvedAmount`, met `deductible` à zéro et `coverageAmount` égal à `claimedAmount`. Ce n'est pas conforme au contrat métier du dossier : le montant approuvé doit être la décision du gestionnaire et la franchise/le plafond doivent provenir de la police. MS3 doit enrichir l'événement avant d'activer le listener en démonstration.
2. Le flux indirect MS3 ↔ MS5 (`ClaimSubmitted` puis `RiskAssessmentCompleted`) doit être vérifié avec le collègue responsable de MS3 et le service MS5. MS4 ne doit pas appeler MS5 directement : MS4 consomme uniquement `ClaimApproved`.
3. Le dossier de conception prévoit aussi un Circuit Breaker Resilience4j pour l'appel MS4 → MS2. Le livrable configure des timeouts et une réponse 503, mais le Circuit Breaker n'a pas été ajouté faute de pouvoir valider la compatibilité des dépendances dans cet environnement.
4. Le dépôt fourni ne contient pas Config Server ni Keycloak. Leur intégration ne peut pas être déclarée terminée par ce livrable.

## Limites des tests de cette préparation

L'archive a été vérifiée statiquement et le YAML Compose a été relu. Les tests Maven/Angular et un nouveau build Docker n'ont pas pu être exécutés dans cet environnement de préparation : Maven Wrapper n'a pas pu télécharger Maven depuis Maven Central, `npm ci` a expiré et Docker CLI n'est pas installé ici. Le diagnostic HTTP/Eureka ci-dessus, lui, provient de l'environnement local de l'étudiante.

À exécuter sur Windows à la racine du dépôt :

```powershell
# Vérifier la configuration Compose
docker compose config

# Tester le backend Payments
cd Backend\Microservices\payments-service
.\mvnw.cmd test

# Construire le frontend
cd ..\..\..\Frontend
npm ci
npm run build

# Revenir à la racine et reconstruire l'environnement
cd ..
docker compose up --build -d
docker compose ps
```

Ne pas utiliser `docker compose down -v` pendant les vérifications : cette commande supprime les volumes des bases de données.
