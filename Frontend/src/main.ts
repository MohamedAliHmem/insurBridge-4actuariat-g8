import { bootstrapApplication } from '@angular/platform-browser';
import { LOCALE_ID, inject, provideAppInitializer } from '@angular/core';
import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AppComponent } from './app/app.component';
import { routes } from './app/app.routes';
import { authInterceptor } from './app/auth/auth.interceptor';
import { AuthService } from './app/auth/auth.service';

// Montants à la française : 1 200,00 TND
registerLocaleData(localeFr);

bootstrapApplication(AppComponent, {
  providers: [
    provideHttpClient(withInterceptors([authInterceptor])),
    provideRouter(routes),
    provideAppInitializer(() => inject(AuthService).start()), // connexion avant tout affichage
    { provide: LOCALE_ID, useValue: 'fr' }
  ]
}).catch((err: unknown) => {
  console.error(err);
  const message = document.createElement('p');
  message.className = 'start-error';
  message.textContent = 'La connexion a échoué. Vérifiez que Keycloak est démarré (http://localhost:8099), puis rechargez la page.';
  document.body.replaceChildren(message);
});
