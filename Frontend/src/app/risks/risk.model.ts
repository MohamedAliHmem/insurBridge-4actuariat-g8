// Copie côté front des modèles Python de risk-analytics-python.

export type RiskLevel = 'LOW' | 'MEDIUM' | 'HIGH';

/** Ce que l'API renvoie (RiskAssessmentDocument). */
export interface RiskAssessment {
  assessmentId: string;
  claimId: number;
  customerId: number;
  policyId: number;
  riskScore: number;
  riskLevel: RiskLevel;
  analysisDate: string;
  factorsSummary: string[];
}

/** Ce que l'on envoie en POST (ManualAssessmentRequest). */
export interface RiskAssessmentRequest {
  claimId: number;
  customerId: number;
  policyId: number;
  declarationDate: string;
  incidentDate: string;
  description: string;
  estimatedAmount: number;
}

export const RISK_LEVEL_LABELS: Record<RiskLevel, string> = { LOW: 'Faible', MEDIUM: 'Moyen', HIGH: 'Élevé' };

/** Facteurs renvoyés par risk_scoring.py. Montant : 60 % du score. Délai : 40 %. */
export const FACTOR_LABELS: Record<string, { text: string; points: number }> = {
  AMOUNT_SCORE_0: { text: 'Montant inférieur à 1 000 TND', points: 0 },
  AMOUNT_SCORE_50: { text: 'Montant entre 1 000 et 5 000 TND', points: 30 },
  AMOUNT_SCORE_100: { text: 'Montant de 5 000 TND ou plus', points: 60 },
  DECLARATION_DELAY_SCORE_0: { text: 'Déclaré en 2 jours ou moins', points: 0 },
  DECLARATION_DELAY_SCORE_50: { text: 'Déclaré entre 3 et 7 jours après', points: 20 },
  DECLARATION_DELAY_SCORE_100: { text: 'Déclaré plus de 7 jours après', points: 40 }
};

export const MISSING_FACTOR_LABELS: Record<string, string> = {
  POLICY_AGE_NOT_AVAILABLE: 'ancienneté du contrat',
  SUPPORTING_DOCUMENTS_NOT_AVAILABLE: 'justificatifs',
  CLAIM_HISTORY_NOT_AVAILABLE: 'antécédents du client'
};
