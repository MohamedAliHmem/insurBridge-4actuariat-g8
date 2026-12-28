import { Component, ElementRef, HostListener, Input, OnDestroy, forwardRef, inject } from '@angular/core';
import {
  AbstractControl, ControlValueAccessor, NG_VALIDATORS, NG_VALUE_ACCESSOR, ValidationErrors, Validator
} from '@angular/forms';
import { toIsoDate, today } from './date';
import { IconComponent } from './icon.component';
import { popupPosition } from './popup-position';

interface Day { iso: string; label: number; otherMonth: boolean; disabled: boolean; }

const MONTHS = ['janvier', 'février', 'mars', 'avril', 'mai', 'juin', 'juillet', 'août',
  'septembre', 'octobre', 'novembre', 'décembre'];

/**
 * Champ date du projet, à la place du calendrier du navigateur.
 * On peut taper jj/mm/aaaa ou choisir dans le calendrier. La valeur échangée reste AAAA-MM-JJ.
 */
@Component({
  selector: 'app-date',
  standalone: true,
  imports: [IconComponent],
  templateUrl: './date-picker.component.html',
  providers: [
    { provide: NG_VALUE_ACCESSOR, useExisting: forwardRef(() => DatePickerComponent), multi: true },
    { provide: NG_VALIDATORS, useExisting: forwardRef(() => DatePickerComponent), multi: true }
  ]
})
export class DatePickerComponent implements ControlValueAccessor, Validator, OnDestroy {
  private readonly host: ElementRef<HTMLElement> = inject(ElementRef);

  /** Limites du calendrier, au format AAAA-MM-JJ. */
  @Input() min = '1900-01-01';
  @Input() max = '2100-12-31';
  /** 'years' est pratique pour une date de naissance : on choisit d'abord l'année. */
  @Input() startView: 'days' | 'years' = 'days';

  readonly weekDays = ['lu', 'ma', 'me', 'je', 've', 'sa', 'di'];
  readonly months = MONTHS;
  readonly todayIso = today();

  value = '';
  text = '';
  disabled = false;
  open = false;
  view: 'days' | 'months' | 'years' = 'days';
  year = 2000;
  month = 0;
  cursor = '';
  days: Day[] = [];
  panel: Record<string, string> = {};

  private onChange: (value: string) => void = () => {};
  private onTouched: () => void = () => {};

  get title(): string { return `${MONTHS[this.month]} ${this.year}`; }
  get years(): number[] {
    const first = this.year - (this.year % 12);
    return Array.from({ length: 12 }, (_, i) => first + i);
  }
  get todayAllowed(): boolean { return this.todayIso >= this.min && this.todayIso <= this.max; }

  // --- Lien avec ngModel ---
  writeValue(value: string | null): void {
    this.value = value ?? '';
    this.text = this.value ? this.value.split('-').reverse().join('/') : '';
  }
  registerOnChange(fn: (value: string) => void): void { this.onChange = fn; }
  registerOnTouched(fn: () => void): void { this.onTouched = fn; }
  setDisabledState(disabled: boolean): void { this.disabled = disabled; }

  /** Une date tapée mais incomplète ou inexistante (31/02/2026) rend le champ invalide. */
  validate(_: AbstractControl): ValidationErrors | null { return this.text && !this.value ? { date: true } : null; }

  // --- Saisie au clavier ---
  onInput(input: HTMLInputElement): void {
    const padded = input.value.replace(/^(\d)\//, '0$1/').replace(/^(\d\d\/)(\d)\//, '$10$2/');
    const digits = padded.replace(/\D/g, '').slice(0, 8);
    this.text = [digits.slice(0, 2), digits.slice(2, 4), digits.slice(4)].filter(Boolean).join('/');
    input.value = this.text;
    this.value = this.parse(digits);
    this.onChange(this.value);
  }

  onBlur(): void { if (!this.open) { this.onTouched(); } }

  // --- Calendrier ---
  toggle(): void {
    if (this.open) { this.close(); return; }
    const start = this.value || this.clamp(this.todayIso);
    this.showMonthOf(start);
    this.view = this.value ? 'days' : this.startView;
    this.panel = popupPosition(this.host.nativeElement, 356, 304);
    this.open = true;
    window.addEventListener('scroll', this.closeOnScroll, true);
    this.focusCursor();
  }

  move(step: number): void {
    if (this.view === 'years') { this.year += step * 12; }
    else if (this.view === 'months') { this.year += step; }
    else { this.showMonthOf(toIsoDate(new Date(this.year, this.month + step, 1))); }
  }

  switchView(): void { this.view = this.view === 'days' ? 'years' : 'days'; if (this.view === 'days') { this.showMonthOf(this.cursor); } }

  pickYear(year: number): void { this.year = year; this.view = 'months'; }

  pickMonth(month: number): void {
    this.view = 'days';
    this.showMonthOf(this.clamp(toIsoDate(new Date(this.year, month, 1))));
    this.focusCursor();
  }

  pickDay(iso: string): void {
    this.writeValue(iso);
    this.onChange(iso);
    this.close();
    this.host.nativeElement.querySelector('input')?.focus();
  }

  yearDisabled(year: number): boolean { return year < +this.min.slice(0, 4) || year > +this.max.slice(0, 4); }

  monthDisabled(month: number): boolean {
    const key = `${this.year}-${String(month + 1).padStart(2, '0')}`;
    return key < this.min.slice(0, 7) || key > this.max.slice(0, 7);
  }

  onKey(event: KeyboardEvent): void {
    if (event.key === 'Escape' && this.open) { event.stopPropagation(); this.close(); return; }
    const steps: Record<string, number> = { ArrowLeft: -1, ArrowRight: 1, ArrowUp: -7, ArrowDown: 7 };
    const onDay = (event.target as HTMLElement).classList.contains('day');
    if (!onDay || !(event.key in steps)) { return; }
    event.preventDefault();
    const [y, m, d] = this.cursor.split('-').map(Number);
    this.showMonthOf(this.clamp(toIsoDate(new Date(y, m - 1, d + steps[event.key]))));
    this.focusCursor();
  }

  /** Le champ est dans un <label> : sans ceci, chaque clic du calendrier activerait aussi le champ. */
  @HostListener('click', ['$event'])
  onClick(event: MouseEvent): void {
    if (!(event.target instanceof HTMLInputElement)) { event.preventDefault(); }
  }

  @HostListener('document:mousedown', ['$event'])
  onOutsideClick(event: MouseEvent): void {
    if (this.open && !this.host.nativeElement.contains(event.target as Node)) { this.close(); }
  }

  @HostListener('window:resize')
  onResize(): void { this.close(); }

  ngOnDestroy(): void { window.removeEventListener('scroll', this.closeOnScroll, true); }

  private close(): void {
    if (!this.open) { return; }
    this.open = false;
    this.onTouched();
    window.removeEventListener('scroll', this.closeOnScroll, true);
  }

  private readonly closeOnScroll = (event: Event): void => {
    if (!this.host.nativeElement.contains(event.target as Node)) { this.close(); }
  };

  private showMonthOf(iso: string): void {
    const [y, m] = iso.split('-').map(Number);
    this.year = y;
    this.month = m - 1;
    this.cursor = iso;
    const offset = (new Date(y, m - 1, 1).getDay() + 6) % 7; // la semaine commence le lundi
    this.days = Array.from({ length: 42 }, (_, i) => {
      const date = new Date(y, m - 1, 1 - offset + i);
      const day = toIsoDate(date);
      return {
        iso: day, label: date.getDate(), otherMonth: date.getMonth() !== m - 1,
        disabled: day < this.min || day > this.max
      };
    });
  }

  private focusCursor(): void {
    setTimeout(() => this.host.nativeElement.querySelector<HTMLElement>('.day[tabindex="0"]')?.focus());
  }

  private clamp(iso: string): string { return iso < this.min ? this.min : iso > this.max ? this.max : iso; }

  private parse(digits: string): string {
    if (digits.length !== 8) { return ''; }
    const [d, m, y] = [+digits.slice(0, 2), +digits.slice(2, 4), +digits.slice(4)];
    const date = new Date(y, m - 1, d);
    const exists = y >= 1900 && date.getMonth() === m - 1 && date.getDate() === d;
    return exists ? toIsoDate(date) : '';
  }
}
