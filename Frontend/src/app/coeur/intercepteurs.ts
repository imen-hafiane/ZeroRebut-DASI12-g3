import { HttpContextToken, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { AuthService, KEYCLOAK } from './auth.service';
import { MessagesService } from './messages.service';

/** À activer quand la page gère elle-même l'erreur. */
export const SANS_MESSAGE = new HttpContextToken(() => false);

/** Ajoute le jeton Keycloak aux appels vers la gateway et vers l'administration Keycloak. */
export const jetonInterceptor: HttpInterceptorFn = (requete, suite) => {
  if (!requete.url.startsWith('/api/') && !requete.url.startsWith(KEYCLOAK.url)) {
    return suite(requete);
  }
  return from(inject(AuthService).jeton()).pipe(
    switchMap((jeton) => suite(jeton ? requete.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } }) : requete)),
  );
};

/** Affiche le motif renvoyé par le backend, quel que soit le format d'erreur du microservice. */
export const erreursInterceptor: HttpInterceptorFn = (requete, suite) => {
  const messages = inject(MessagesService);
  return suite(requete).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (!requete.context.get(SANS_MESSAGE)) {
        messages.erreur(texteErreur(erreur));
      }
      return throwError(() => erreur);
    }),
  );
};

export function texteErreur(erreur: HttpErrorResponse): string {
  if (erreur.status === 401) return 'Votre session a expiré. Reconnectez-vous.';
  if (erreur.status === 0 || erreur.status === 502 || erreur.status === 504) return 'Le serveur ne répond pas. Réessayez dans un instant.';
  const corps = erreur.error ?? {};
  const champs = corps.erreurs ?? corps.errors;
  if (champs && !Array.isArray(champs) && Object.keys(champs).length) return Object.values(champs).join('. ');
  if (erreur.status === 403) return corps.detail ?? corps.message ?? 'Votre compte ne permet pas cette action.';
  if (erreur.status === 503) return corps.detail ?? corps.message ?? 'Ce service redémarre. Réessayez dans une minute.';
  return corps.detail ?? corps.message ?? 'Cette action a échoué. Réessayez.';
}
