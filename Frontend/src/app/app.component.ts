import { Component, HostListener, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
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
  readonly confirm = inject(ConfirmService);

  /** Sur petit écran, la barre latérale est cachée et s'ouvre avec le bouton menu. */
  menuOpen = false;

  readonly pages: { path: string; label: string; icon: IconName }[] = [
    { path: '/customers', label: 'Clients', icon: 'clients' },
    { path: '/policies', label: 'Contrats', icon: 'contrats' },
    { path: '/claims', label: 'Sinistres', icon: 'sinistres' },
    { path: '/risks', label: 'Risques', icon: 'risques' },
    { path: '/payments', label: 'Paiements', icon: 'paiements' }
  ];

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.confirm.current()) { this.confirm.answer(false); }
    this.menuOpen = false;
  }
}
