import { RiskLevel } from '../risks/risk.model';
import { Step } from '../shared/steps.component';

// Copie côté front des types Java de claims-center.

export type ClaimStatus = 'SUBMITTED' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | 'CLOSED';
export type ClaimType = 'AUTO' | 'HEALTH' | 'HOME' | 'LIFE' | 'TRAVEL';

/** Ce que l'API renvoie (ClaimResponseDTO). */
export interface Claim {
  id: number;
  claimReference: string;
  policyId: number;
  customerId: number;
  claimType: ClaimType;
  description: string;
  claimedAmount: number;
  incidentDate: string | null;
  submissionDate: string;
  status: ClaimStatus;
  incidentCity: string | null;
  /** Vide tant que MS5 n'a pas répondu. */
  riskScore: number | null;
  riskLevel: RiskLevel | null;
  approvedAmount: number | null;
  decidedBy: string | null;
  decisionDate: string | null;
}

/** Ce que l'on envoie en POST (ClaimRequestDTO). */
export interface ClaimRequest {
  policyId: number;
  customerId: number;
  claimType: ClaimType;
  description: string;
  claimedAmount: number;
  incidentDate: string;
  incidentCity: string | null;
}

/** Ce que l'on envoie en PUT (ClaimUpdateDTO) : le contrat, le client et le type ne changent pas. */
export type ClaimUpdate = Pick<ClaimRequest, 'description' | 'claimedAmount' | 'incidentDate' | 'incidentCity'>;

export const CLAIM_STATUS_LABELS: Record<ClaimStatus, string> = {
  SUBMITTED: 'Déclaré', UNDER_REVIEW: 'En examen', APPROVED: 'Approuvé', REJECTED: 'Rejeté', CLOSED: 'Clôturé'
};
export const CLAIM_TYPE_LABELS: Record<ClaimType, string> = {
  AUTO: 'Auto', HEALTH: 'Santé', HOME: 'Habitation', LIFE: 'Vie', TRAVEL: 'Voyage'
};

/**
 * Ordre du dossier de conception : déclaré, en examen, puis décision.
 * MS3 impose le même ordre et renvoie 409 pour tout autre changement.
 */
export const CLAIM_TRANSITIONS: Record<ClaimStatus, { status: ClaimStatus; label: string }[]> = {
  SUBMITTED: [{ status: 'UNDER_REVIEW', label: "Commencer l'examen" }],
  UNDER_REVIEW: [{ status: 'APPROVED', label: 'Approuver' }, { status: 'REJECTED', label: 'Rejeter' }],
  APPROVED: [{ status: 'CLOSED', label: 'Clôturer' }],
  REJECTED: [{ status: 'CLOSED', label: 'Clôturer' }],
  CLOSED: []
};

export const claimStepIndex: Record<ClaimStatus, number> = { SUBMITTED: 0, UNDER_REVIEW: 1, APPROVED: 2, REJECTED: 2, CLOSED: 3 };

/** Étapes affichées dans la fiche d'un sinistre et dans l'espace client. */
export function claimSteps(status: ClaimStatus): Step[] {
  const decided = status === 'APPROVED' || status === 'REJECTED';
  return [
    { label: 'Déclaré', tone: 'submitted' },
    { label: 'En examen', tone: 'under_review' },
    // Une fois le dossier clôturé, MS3 ne dit plus s'il avait été approuvé ou rejeté : l'étape reste neutre.
    decided ? { label: CLAIM_STATUS_LABELS[status], tone: status.toLowerCase() } : { label: 'Décision', tone: 'closed' },
    { label: 'Clôturé', tone: 'closed' }
  ];
}
