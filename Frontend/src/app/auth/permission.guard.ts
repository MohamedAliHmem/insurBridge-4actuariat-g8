import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Permission } from './permissions';

/** Empêche d'ouvrir une page en tapant son adresse quand le rôle ne le permet pas. */
export function requires(...permissions: Permission[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    if (permissions.some(p => auth.can(p))) { return true; }
    // Un client est ramené à son espace, les autres voient « Accès non autorisé »
    return inject(Router).createUrlTree([auth.can('my-space') ? '/my-space' : '/no-access']);
  };
}
