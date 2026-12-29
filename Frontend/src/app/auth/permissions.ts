export type Role = 'CLIENT' | 'AGENT' | 'GESTIONNAIRE' | 'ADMIN';

/**
 * Qui voit quel bouton et quelle page. Ce sont les mêmes règles que SecurityConfig.java.
 * Cacher un bouton est un confort : la vraie protection reste la Gateway (403).
 */
export const PERMISSIONS = {
  'my-space': ['CLIENT'],
  'customers.read': ['AGENT', 'GESTIONNAIRE', 'ADMIN'],
  'customers.write': ['AGENT', 'ADMIN'],
  'customers.status': ['ADMIN'],
  'policies.read': ['AGENT', 'GESTIONNAIRE', 'ADMIN'],
  'policies.write': ['AGENT', 'ADMIN'],
  'claims.read': ['AGENT', 'GESTIONNAIRE', 'ADMIN'],
  'claims.create': ['AGENT'],
  'claims.edit': ['AGENT'],
  'claims.decide': ['GESTIONNAIRE'],
  'risks': ['GESTIONNAIRE', 'ADMIN'],
  'payments': ['AGENT', 'ADMIN'],
  'compensations': ['GESTIONNAIRE', 'ADMIN']
} satisfies Record<string, Role[]>;

export type Permission = keyof typeof PERMISSIONS;

export const ROLE_LABELS: Record<Role, string> = {
  CLIENT: 'Client', AGENT: 'Agent', GESTIONNAIRE: 'Gestionnaire', ADMIN: 'Administrateur'
};
