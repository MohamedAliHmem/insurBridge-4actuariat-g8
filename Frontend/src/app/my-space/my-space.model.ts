import { ClaimStatus, ClaimType } from '../claims/claim.model';
import { InsuranceType, PaymentFrequency, PolicyStatus } from '../policies/policy.model';

// Copie côté front des réponses de /api/me (customer-center).

export interface MyPolicy {
  id: number;
  policyNumber: string;
  insuranceType: InsuranceType;
  insuredItem: { description: string | null; reference: string | null } | null;
  startDate: string;
  endDate: string;
  premiumAmount: number;
  paymentFrequency: PaymentFrequency;
  coverageAmount: number;
  deductible: number;
  status: PolicyStatus;
}

export interface MyClaim {
  id: number;
  claimReference: string;
  policyId: number;
  claimType: ClaimType;
  description: string;
  claimedAmount: number;
  incidentDate: string | null;
  submissionDate: string;
  status: ClaimStatus;
}

export type MyPaymentStatus = 'PENDING' | 'PAID' | 'OVERDUE' | 'FAILED' | 'CANCELLED';

export interface MyPayment {
  id: number;
  policyId: number;
  amount: number;
  dueDate: string | null;
  paymentDate: string | null;
  status: MyPaymentStatus;
}

/** Pas de customerId ici : le serveur le déduit du jeton. */
export interface MyClaimRequest {
  policyId: number;
  incidentDate: string;
  claimedAmount: number;
  description: string;
}

export const PAYMENT_STATUS_LABELS: Record<MyPaymentStatus, string> = {
  PENDING: 'À payer', PAID: 'Payé', OVERDUE: 'En retard', FAILED: 'Échoué', CANCELLED: 'Annulé'
};
