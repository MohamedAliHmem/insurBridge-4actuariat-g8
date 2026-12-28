// Copie côté front des types Java de customer-center.

export type CustomerStatus = 'ACTIVE' | 'INACTIVE';

export type ProfessionCategory =
  'EMPLOYEE' | 'SELF_EMPLOYED' | 'CIVIL_SERVANT' | 'STUDENT' | 'RETIRED' | 'UNEMPLOYED';

export interface Address {
  street: string | null;
  city: string;
  postalCode: string | null;
}

/** Ce que l'API renvoie (entité Customer). */
export interface Customer {
  id: number;
  nationalId: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  birthDate: string;
  profession: ProfessionCategory;
  address: Address;
  status: CustomerStatus;
  createdAt: string;
  age: number;
}

/** Ce que l'on envoie en POST et en PUT (record CustomerRequest). */
export interface CustomerRequest {
  nationalId: string;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  birthDate: string;
  profession: ProfessionCategory;
  address: Address;
}

export const PROFESSION_LABELS: Record<ProfessionCategory, string> = {
  EMPLOYEE: 'Salarié(e)',
  SELF_EMPLOYED: 'Indépendant(e)',
  CIVIL_SERVANT: 'Fonctionnaire',
  STUDENT: 'Étudiant(e)',
  RETIRED: 'Retraité(e)',
  UNEMPLOYED: 'Sans emploi'
};
