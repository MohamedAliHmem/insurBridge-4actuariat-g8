import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { PERMISSIONS, Permission, ROLE_LABELS, Role } from './permissions';

/** Seul endroit du front qui parle à Keycloak. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak({
    url: 'http://localhost:8099',
    realm: 'insurbridge',
    clientId: 'insurbridge-frontend'
  });

  /** Appelée avant l'affichage : sans connexion, l'utilisateur part sur la page de login de Keycloak. */
  async start(): Promise<void> {
    await this.keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false });
  }

  get fullName(): string {
    const t = this.keycloak.tokenParsed;
    return [t?.['given_name'], t?.['family_name']].filter(Boolean).join(' ') || this.username;
  }

  get firstName(): string { return this.keycloak.tokenParsed?.['given_name'] ?? this.username; }

  get username(): string { return this.keycloak.tokenParsed?.['preferred_username'] ?? ''; }

  /** Rôles du projet lus dans le jeton. Ceux que Keycloak ajoute lui-même sont ignorés. */
  get roles(): Role[] {
    const all = this.keycloak.tokenParsed?.realm_access?.roles ?? [];
    return (Object.keys(ROLE_LABELS) as Role[]).filter(r => all.includes(r));
  }

  get roleLabel(): string { return this.roles.map(r => ROLE_LABELS[r]).join(', ') || 'Aucun rôle'; }

  can(permission: Permission): boolean {
    const allowed: Role[] = PERMISSIONS[permission];
    return this.roles.some(r => allowed.includes(r));
  }

  /** Donne un jeton encore valable : il est renouvelé s'il expire dans moins de 30 secondes. */
  async freshToken(): Promise<string> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login(); // session terminée : il faut se reconnecter
    }
    return this.keycloak.token ?? '';
  }

  logout(): void { this.keycloak.logout({ redirectUri: `${location.origin}/` }); }
}
