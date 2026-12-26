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

## Limite à traiter avec l'équipe MS3

Dans la version fournie, l'entité `Claim` de MS3 contient `claimedAmount`, mais aucun champ distinct pour le montant approuvé, la franchise ou le plafond de garantie. Son `ClaimEventPublisher` copie donc actuellement `claimedAmount` dans `approvedAmount` et envoie une franchise à zéro. Il est impossible de déduire les valeurs réelles à partir de ces seules données.

Cette livraison ne modifie pas la logique métier de MS3. Le producteur MS3 doit être raccordé aux valeurs réellement calculées/validées par le processus d'approbation et publier les trois montants ci-dessus. Ne pas considérer l'exemple fictif comme une règle métier ou une valeur par défaut de production.

## Test indépendant MS4

Le test `ClaimApprovedEventContractTest` simule l'événement à l'entrée du service MS4 et vérifie le calcul, le cas où la franchise dépasse le montant approuvé, le rejet des montants manquants et l'idempotence. Il ne nécessite ni MS3 ni un broker RabbitMQ actif.
