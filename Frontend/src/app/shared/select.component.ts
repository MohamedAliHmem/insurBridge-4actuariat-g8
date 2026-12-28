import { Component, ElementRef, HostListener, Input, forwardRef, inject } from '@angular/core';
import { ControlValueAccessor, NG_VALUE_ACCESSOR } from '@angular/forms';
import { IconComponent } from './icon.component';
import { popupPosition } from './popup-position';

export interface SelectOption {
  value: unknown;
  label: string;
  hint?: string;
}

/** Transforme { ACTIVE: 'Actif', ... } en options pour <app-select>. */
export function toOptions(labels: Record<string, string>): SelectOption[] {
  return Object.entries(labels).map(([value, label]) => ({ value, label }));
}

let nextId = 0;

/**
 * Liste déroulante du projet, à la place du <select> du navigateur.
 * Elle s'utilise avec [(ngModel)], comme un champ normal, et se pilote aussi au clavier.
 */
@Component({
  selector: 'app-select',
  standalone: true,
  imports: [IconComponent],
  templateUrl: './select.component.html',
  providers: [{ provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => SelectComponent), multi: true }]
})
export class SelectComponent implements ControlValueAccessor {
  private readonly host: ElementRef<HTMLElement> = inject(ElementRef);

  @Input() options: SelectOption[] = [];
  @Input() placeholder = 'Choisir';
  @Input() emptyText = 'Aucun choix disponible';
  @Input() label = '';

  readonly id = `select-${nextId++}`;
  value: unknown = null;
  disabled = false;
  open = false;
  activeIndex = -1;
  panel: Record<string, string> = {};

  private onChange: (value: unknown) => void = () => {};
  private onTouched: () => void = () => {};
  private typed = '';
  private typedTimer?: ReturnType<typeof setTimeout>;

  get selected(): SelectOption | undefined { return this.options.find(o => o.value === this.value); }

  // --- Lien avec ngModel ---
  writeValue(value: unknown): void { this.value = value; }
  registerOnChange(fn: (value: unknown) => void): void { this.onChange = fn; }
  registerOnTouched(fn: () => void): void { this.onTouched = fn; }
  setDisabledState(disabled: boolean): void { this.disabled = disabled; }

  toggle(): void { this.open ? this.close() : this.show(); }

  choose(option: SelectOption): void {
    this.value = option.value;
    this.onChange(option.value);
    this.close();
  }

  onKey(event: KeyboardEvent): void {
    const last = this.options.length - 1;
    if (event.key === 'Tab') { this.close(); return; }
    if (event.key === 'Escape') {
      if (this.open) { event.stopPropagation(); this.close(); }
      return;
    }
    if (['ArrowDown', 'ArrowUp', 'Enter', ' '].includes(event.key) && !this.open) {
      event.preventDefault();
      this.show();
      return;
    }
    switch (event.key) {
      case 'ArrowDown': this.moveTo(Math.min(this.activeIndex + 1, last)); break;
      case 'ArrowUp': this.moveTo(Math.max(this.activeIndex - 1, 0)); break;
      case 'Home': this.moveTo(0); break;
      case 'End': this.moveTo(last); break;
      case 'Enter':
      case ' ':
        if (this.options[this.activeIndex]) { this.choose(this.options[this.activeIndex]); }
        break;
      default:
        if (event.key.length !== 1) { return; }
        this.searchByTyping(event.key);
    }
    event.preventDefault();
  }

  @HostListener('document:mousedown', ['$event'])
  onOutsideClick(event: MouseEvent): void {
    if (this.open && !this.host.nativeElement.contains(event.target as Node)) { this.close(); }
  }

  @HostListener('window:resize')
  onResize(): void { if (this.open) { this.close(); } }

  private show(): void {
    if (this.disabled) { return; }
    this.panel = popupPosition(this.host.nativeElement, 280);
    this.open = true;
    this.moveTo(Math.max(0, this.options.findIndex(o => o.value === this.value)));
    window.addEventListener('scroll', this.closeOnScroll, true);
  }

  private close(): void {
    if (!this.open) { return; }
    this.open = false;
    this.onTouched();
    window.removeEventListener('scroll', this.closeOnScroll, true);
  }

  private readonly closeOnScroll = (event: Event): void => {
    if (!this.host.nativeElement.contains(event.target as Node)) { this.close(); }
  };

  private moveTo(index: number): void {
    this.activeIndex = index;
    setTimeout(() => document.getElementById(`${this.id}-${index}`)?.scrollIntoView({ block: 'nearest' }));
  }

  private searchByTyping(key: string): void {
    clearTimeout(this.typedTimer);
    this.typed += key.toLowerCase();
    this.typedTimer = setTimeout(() => this.typed = '', 600);
    const index = this.options.findIndex(o => o.label.toLowerCase().startsWith(this.typed));
    if (index < 0) { return; }
    if (this.open) { this.moveTo(index); } else { this.choose(this.options[index]); }
  }

  ngOnDestroy(): void { window.removeEventListener('scroll', this.closeOnScroll, true); }
}
