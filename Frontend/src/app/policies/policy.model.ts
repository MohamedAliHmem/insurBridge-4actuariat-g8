// Copie côté front des types Java de ms2-policy.

export type PolicyStatus = 'DRAFT' | 'ACTIVE' | 'SUSPENDED' | 'EXPIRED' | 'CANCELLED';
export type InsuranceType = 'AUTO' | 'HOME' | 'HEALTH' | 'TRAVEL';
export type PaymentFrequency = 'MONTHLY' | 'QUARTERLY' | 'ANNUAL';

export interface InsuredItem {
  description: string | null;
  reference: string | null;
  estimatedValue: number | null;
}

/** Ce que l'API renvoie (record PolicyResponse). */
export interface Policy {
  id: number;
  policyNumber: string;
  customerId: number;
  insuranceType: InsuranceType;
  insuredItem: InsuredItem | null;
  startDate: string;
  endDate: string;
  premiumAmount: number;
  paymentFrequency: PaymentFrequency;
  coverageAmount: number;
  deductible: number;
  status: PolicyStatus;
  createdAt: string;
}

/** Ce que l'on envoie en POST et en PUT (record PolicyRequest). Le numéro est généré par MS2. */
export interface PolicyRequest {
  customerId: number | null;
  insuranceType: InsuranceType;
  insuredItem: InsuredItem;
  startDate: string;
  endDate: string;
  premiumAmount: number | null;
  paymentFrequency: PaymentFrequency;
  coverageAmount: number | null;
  deductible: number | null;
}

export const POLICY_STATUS_LABELS: Record<PolicyStatus, string> = {
  DRAFT: 'Brouillon', ACTIVE: 'Actif', SUSPENDED: 'Suspendu', EXPIRED: 'Expiré', CANCELLED: 'Annulé'
};
export const INSURANCE_TYPE_LABELS: Record<InsuranceType, string> = {
  AUTO: 'Auto', HOME: 'Habitation', HEALTH: 'Santé', TRAVEL: 'Voyage'
};
export const FREQUENCY_LABELS: Record<PaymentFrequency, string> = {
  MONTHLY: 'Mensuelle', QUARTERLY: 'Trimestrielle', ANNUAL: 'Annuelle'
};

/** Mêmes transitions que activate(), suspend(), cancel() et updateStatus() dans MS2. */
export const POLICY_TRANSITIONS: Record<PolicyStatus, { status: PolicyStatus; label: string }[]> = {
  DRAFT: [{ status: 'ACTIVE', label: 'Activer' }, { status: 'CANCELLED', label: 'Annuler' }],
  ACTIVE: [
    { status: 'SUSPENDED', label: 'Suspendre' }, { status: 'EXPIRED', label: 'Marquer expiré' },
    { status: 'CANCELLED', label: 'Annuler' }
  ],
  SUSPENDED: [
    { status: 'ACTIVE', label: 'Réactiver' }, { status: 'EXPIRED', label: 'Marquer expiré' },
    { status: 'CANCELLED', label: 'Annuler' }
  ],
  EXPIRED: [],
  CANCELLED: []
};
