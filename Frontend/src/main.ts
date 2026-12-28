import { bootstrapApplication } from '@angular/platform-browser';
import { LOCALE_ID } from '@angular/core';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';

// Montants à la française : 1 200,00 TND
registerLocaleData(localeFr);

bootstrapApplication(AppComponent, {
  providers: [provideHttpClient(), provideRouter(routes), { provide: LOCALE_ID, useValue: 'fr' }]
}).catch((err: any) => console.error(err));
