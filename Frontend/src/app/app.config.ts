import { provideHttpClient, withInterceptors } from '@angular/common/http';
import {
  ApplicationConfig, inject, LOCALE_ID, provideAppInitializer, provideBrowserGlobalErrorListeners, provideZoneChangeDetection,
} from '@angular/core';
import { provideRouter, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';
import { routes } from './app.routes';
import { AuthService } from './coeur/auth.service';
import { erreursInterceptor, jetonInterceptor } from './coeur/intercepteurs';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes, withComponentInputBinding(), withInMemoryScrolling({ scrollPositionRestoration: 'top' })),
    provideHttpClient(withInterceptors([erreursInterceptor, jetonInterceptor])),
    { provide: LOCALE_ID, useValue: 'fr' },
    // L'utilisateur doit être connu avant l'affichage de la première page
    provideAppInitializer(() => inject(AuthService).demarrer()),
  ],
};
