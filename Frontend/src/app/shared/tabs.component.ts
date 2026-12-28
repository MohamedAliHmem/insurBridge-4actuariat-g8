import { Component, EventEmitter, Input, Output } from '@angular/core';

export interface Tab { value: string; label: string; count: number; }

/** Construit les onglets « Tous, Actif, Inactif... » avec le nombre d'éléments de chaque statut. */
export function statusTabs(labels: Record<string, string>, values: string[], all = 'Tous'): Tab[] {
  return [
    { value: '', label: all, count: values.length },
    ...Object.entries(labels).map(([value, label]) => ({ value, label, count: values.filter(v => v === value).length }))
  ];
}

/** Filtre par statut, au-dessus d'un tableau. */
@Component({
  selector: 'app-tabs',
  standalone: true,
  template: `
    <div class="status-tabs" role="group" aria-label="Filtrer par statut">
      @for (t of tabs; track t.value) {
        <button type="button" [class.active]="t.value === value" [attr.aria-pressed]="t.value === value" (click)="valueChange.emit(t.value)">
          {{ t.label }} <span>{{ t.count }}</span></button>
      }
    </div>`
})
export class TabsComponent {
  @Input() tabs: Tab[] = [];
  @Input() value = '';
  @Output() readonly valueChange = new EventEmitter<string>();
}
