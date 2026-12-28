import { Component, EventEmitter, Input, OnDestroy, Output } from '@angular/core';
import { IconComponent } from './icon.component';

/** Messages d'une page : l'erreur reste affichée, la réussite disparaît après 5 secondes. */
@Component({
  selector: 'app-notice',
  standalone: true,
  imports: [IconComponent],
  template: `
    @if (error) {
      <div class="notice error" role="alert"><app-icon name="alert"/><span>{{ error }}</span>
        <button type="button" aria-label="Fermer" (click)="closed.emit()"><app-icon name="close"/></button></div>
    }
    <div aria-live="polite">
      @if (success) {
        <div class="notice success"><app-icon name="check"/><span>{{ success }}</span>
          <button type="button" aria-label="Fermer" (click)="closed.emit()"><app-icon name="close"/></button></div>
      }
    </div>`
})
export class NoticeComponent implements OnDestroy {
  @Input() error = '';
  @Output() readonly closed = new EventEmitter<void>();
  success = '';
  private timer?: ReturnType<typeof setTimeout>;

  @Input('success') set successMessage(message: string) {
    this.success = message;
    clearTimeout(this.timer);
    if (message) { this.timer = setTimeout(() => this.closed.emit(), 5000); }
  }

  ngOnDestroy(): void { clearTimeout(this.timer); }
}
