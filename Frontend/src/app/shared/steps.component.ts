import { Component, Input } from '@angular/core';

/** Avancement d'un dossier : étapes passées, étape en cours, étapes à venir. */
@Component({
  selector: 'app-steps',
  standalone: true,
  template: `
    <ol class="steps" [class.stopped]="stopped">
      @for (s of steps; track s; let i = $index) {
        <li [class.done]="i < current" [class.current]="i === current" [attr.aria-current]="i === current ? 'step' : null">{{ s }}</li>
      }
    </ol>`
})
export class StepsComponent {
  @Input() steps: string[] = [];
  @Input() current = 0;
  /** true si le dossier s'est arrêté : rejeté, annulé... */
  @Input() stopped = false;
}
