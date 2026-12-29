import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Permission } from './permissions';

/** Empêche d'ouvrir une page en tapant son adresse quand le rôle ne le permet pas. */
export function requires(...permissions: Permission[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    return permissions.some(p => auth.can(p)) || inject(Router).createUrlTree(['/no-access']);
  };
}
