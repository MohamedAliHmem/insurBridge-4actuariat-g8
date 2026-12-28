import { Component, Input } from '@angular/core';
import { NgModel } from '@angular/forms';

/** Message sous un champ : celui du serveur s'il existe, sinon celui du contrôle Angular. */
@Component({
  selector: 'app-field-error',
  standalone: true,
  template: `@if (message) { <em class="field-error">{{ message }}</em> }`
})
export class FieldErrorComponent {
  @Input() control?: NgModel;
  /** Message affiché quand le champ ne respecte pas le format attendu. */
  @Input() format = 'Format invalide.';
  /** Erreur calculée par la page ou renvoyée par le backend. */
  @Input() extra: string | null | undefined = '';

  get message(): string {
    if (this.extra) { return this.extra; }
    const c = this.control;
    if (!c || !c.invalid || !c.touched) { return ''; }
    if (c.hasError('required') && !c.hasError('date')) { return 'Ce champ est obligatoire.'; }
    if (c.hasError('date')) { return 'Date invalide. Format attendu : jj/mm/aaaa.'; }
    if (c.hasError('min')) { return `La valeur minimale est ${c.getError('min').min}.`; }
    return this.format;
  }
}
