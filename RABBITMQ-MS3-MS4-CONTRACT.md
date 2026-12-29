# Contrat RabbitMQ ClaimApproved — MS3 vers MS4

## Ce que MS4 attend

La file utilisée est `claim.approved.queue`. Le consommateur MS4 attend un événement JSON contenant :

- `eventId` : identifiant unique de l'événement ;
- `claimId`, `policyId`, `customerId` : identifiants métier ;
- `approvedAmount` : montant effectivement approuvé par Claims ;
- `deductible` : franchise applicable ;
- `coverageAmount` : plafond de garantie applicable ;
- `approvalDate` : date d'approbation.

Exemple de message de test (valeurs fictives uniquement pour le test) :

```json
{
  "eventId": "evt-test-1",
  "claimId": 10,
  "policyId": 1,
  "customerId": 4,
  "approvedAmount": 800.00,
  "deductible": 100.00,
  "coverageAmount": 700.00,
  "approvalDate": "2026-12-25T10:00:00"
}
```

MS4 calcule `min(max(approvedAmount - deductible, 0), coverageAmount)`, crée une compensation `PENDING` et protège contre les doublons par `eventId` et `claimId`.

## Ce que MS3 envoie

- `approvedAmount` : montant saisi par le gestionnaire, supérieur à 0 et au plus égal au montant demandé ;
- `deductible` et `coverageAmount` : lus dans le contrat auprès de MS2 au moment de l'approbation ;
- le message est en JSON des deux côtés (`JacksonJsonMessageConverter`).

Si MS2 ou RabbitMQ ne répond pas, l'approbation est annulée et MS3 renvoie 503.

## Test indépendant MS4

Le test `ClaimApprovedEventContractTest` simule l'événement à l'entrée du service MS4 et vérifie le calcul, le cas où la franchise dépasse le montant approuvé, le rejet des montants manquants et l'idempotence. Il ne nécessite ni MS3 ni un broker RabbitMQ actif.
