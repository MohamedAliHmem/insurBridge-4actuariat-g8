import { Component, HostListener, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './auth/auth.service';
import { Permission } from './auth/permissions';
import { ConfirmService } from './shared/confirm.service';
import { IconComponent, IconName } from './shared/icon.component';

/** Coquille commune : la barre latérale + l'emplacement où s'affiche la page choisie. */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconComponent],
  templateUrl: './app.component.html'
})
export class AppComponent {
  readonly auth = inject(AuthService);
  readonly confirm = inject(ConfirmService);

  /** Sur petit écran, la barre latérale est cachée et s'ouvre avec le bouton menu. */
  menuOpen = false;

  /** Seules les pages autorisées pour le rôle connecté apparaissent dans le menu. */
  readonly pages = this.allPages().filter(p => p.needs.some(n => this.auth.can(n)));

  private allPages(): { path: string; label: string; icon: IconName; needs: Permission[] }[] {
    return [
      { path: '/my-space', label: 'Mon espace', icon: 'home', needs: ['my-space'] },
      { path: '/customers', label: 'Clients', icon: 'clients', needs: ['customers.read'] },
      { path: '/policies', label: 'Contrats', icon: 'contrats', needs: ['policies.read'] },
      { path: '/claims', label: 'Sinistres', icon: 'sinistres', needs: ['claims.read'] },
      { path: '/risks', label: 'Risques', icon: 'risques', needs: ['risks'] },
      { path: '/payments', label: 'Paiements', icon: 'paiements', needs: ['payments', 'compensations'] }
    ];
  }

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.confirm.current()) { this.confirm.answer(false); }
    this.menuOpen = false;
  }
}
