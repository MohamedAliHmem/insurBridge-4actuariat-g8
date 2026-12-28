import { HttpErrorResponse } from '@angular/common/http';

/**
 * Transforme une erreur HTTP en message lisible.
 * MS1 et MS2 renvoient { message }, MS3 renvoie { error }, MS5 (FastAPI) renvoie { detail }.
 */
export function errorMessage(err: HttpErrorResponse, service: string): string {
  const body = err.error;
  if (typeof body?.message === 'string') { return body.message; }
  if (typeof body?.detail === 'string') { return body.detail; }
  if (err.status === 400 || err.status === 422) { return 'Données invalides : vérifiez les champs du formulaire.'; }
  if (typeof body?.error === 'string' && (err.status === 404 || err.status === 409)) { return body.error; }
  return `Le serveur ne répond pas correctement (code ${err.status}). Vérifiez que la Gateway et ${service} sont démarrés.`;
}
