import { Component, inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';

@Component({
  selector: 'app-no-access',
  standalone: true,
  template: `
    <main class="container">
      <section class="welcome">
        <div><h1>Accès non autorisé</h1>
          <p class="subtitle">Votre rôle ({{ auth.roleLabel }}) ne permet pas d'ouvrir cette page. Choisissez une page dans le menu ou contactez l'administrateur.</p></div>
      </section>
    </main>`
})
export class NoAccessComponent {
  readonly auth = inject(AuthService);
}
