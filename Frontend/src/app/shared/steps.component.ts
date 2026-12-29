import { Component, Input } from '@angular/core';

/** Une étape et sa couleur : "tone" est le nom du statut, comme pour les badges. */
export interface Step { label: string; tone: string; }

/** Avancement d'un dossier. Chaque étape atteinte prend la couleur de son statut, les suivantes restent grises. */
@Component({
  selector: 'app-steps',
  standalone: true,
  template: `
    <ol class="steps">
      @for (s of steps; track s.label; let i = $index) {
        <li [class]="i <= current ? 'reached tone-' + s.tone : ''" [class.current]="i === current"
            [attr.aria-current]="i === current ? 'step' : null">{{ s.label }}</li>
      }
    </ol>`
})
export class StepsComponent {
  @Input() steps: Step[] = [];
  @Input() current = 0;
}
