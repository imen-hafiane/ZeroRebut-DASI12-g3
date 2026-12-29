import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Role } from './auth.service';

/**
 * Réserve une page à certains rôles (ou à tout utilisateur connecté si aucun rôle n'est donné).
 * C'est un confort d'affichage : la vraie sécurité est dans la gateway.
 */
export const reserveA = (...roles: Role[]): CanActivateFn => (_route, etat) => {
  const auth = inject(AuthService);
  const role = auth.role();
  if (!auth.utilisateur()) {
    if (!auth.disponible()) {
      return inject(Router).parseUrl('/');
    }
    auth.connexion(etat.url);
    return false;
  }
  return !roles.length || (role && roles.includes(role)) ? true : inject(Router).parseUrl('/acces-refuse');
};
