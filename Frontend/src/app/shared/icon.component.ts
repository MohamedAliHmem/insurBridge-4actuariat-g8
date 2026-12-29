import { Component, Input } from '@angular/core';

/** Icônes du projet, dessinées en SVG. Utilisation : <app-icon name="plus" />. */
const ICONS = {
  clients: 'M16 20v-1.5a3.5 3.5 0 0 0-3.5-3.5h-6A3.5 3.5 0 0 0 3 18.5V20M9.5 11.5a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7M21 20v-1.5a3.5 3.5 0 0 0-2.6-3.4M15.5 4.7a3.5 3.5 0 0 1 0 6.6',
  contrats: 'M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8zM14 3v5h5M9 13h6M9 17h4',
  sinistres: 'M12 4L2.8 19.5h18.4zM12 10v4M12 17v.01',
  risques: 'M4 18a8.5 8.5 0 1 1 16 0M12 15l4-5M12 15.01V15',
  paiements: 'M3 7a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2zM3 10h18M7 15h3',
  menu: 'M4 7h16M4 12h16M4 17h16',
  plus: 'M12 5v14M5 12h14',
  close: 'M6 6l12 12M18 6L6 18',
  search: 'M11 18a7 7 0 1 0 0-14 7 7 0 0 0 0 14M20 20l-4-4',
  refresh: 'M20 11a8 8 0 1 0-2.3 6.3M20 5v6h-6',
  down: 'M6 9l6 6 6-6',
  left: 'M15 6l-6 6 6 6',
  right: 'M9 6l6 6-6 6',
  check: 'M5 12.5l4.5 4.5L19 7.5',
  alert: 'M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18M12 8v5M12 16v.01',
  calendar: 'M5 5h14a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1M4 10h16M8 3v4M16 3v4',
  auto: 'M5 16H4v-3.2a2 2 0 0 1 1.5-1.9L7 10.4 9 6.5a2 2 0 0 1 1.8-1.1h3.7a2 2 0 0 1 1.7.9l2.3 3.9.9.2a2 2 0 0 1 1.6 2V16h-2.3M9.3 16h5.4M7.3 18a2 2 0 1 0 0-4 2 2 0 0 0 0 4M16.7 18a2 2 0 1 0 0-4 2 2 0 0 0 0 4',
  home: 'M4 11l8-7 8 7M6 9.5V20h12V9.5M10 20v-5.5h4V20',
  health: 'M12 20C6 16 3.5 12.8 3.5 9.3A4.3 4.3 0 0 1 12 7.6a4.3 4.3 0 0 1 8.5 1.7C20.5 12.8 18 16 12 20M7 11.5h2.5l1.5-2.5 2 4.5 1.5-2H17',
  travel: 'M3 12.5L20.5 4l-5 16-3.7-5.5zM11.8 14.5L20.5 4',
  logout: 'M14 4H6a1 1 0 0 0-1 1v14a1 1 0 0 0 1 1h8M10 12h10M16 8l4 4-4 4',
  lock: 'M6 11h12v9H6zM8.5 11V8a3.5 3.5 0 0 1 7 0v3'
};
export type IconName = keyof typeof ICONS;

@Component({
  selector: 'app-icon',
  standalone: true,
  template: `<svg viewBox="0 0 24 24" aria-hidden="true"><path [attr.d]="path"/></svg>`
})
export class IconComponent {
  path = '';
  @Input({ required: true }) set name(name: IconName) { this.path = ICONS[name]; }
}
