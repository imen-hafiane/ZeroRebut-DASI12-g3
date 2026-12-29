import { createParamDecorator, ExecutionContext, ForbiddenException, UnauthorizedException } from '@nestjs/common';
import type { IncomingHttpHeaders } from 'http';

/**
 * L'identité vient des en-têtes X-User-* posés par la gateway après vérification du jeton Keycloak.
 * La gateway supprime ceux envoyés par le client.
 */
export function lireUtilisateur(entetes: IncomingHttpHeaders): string {
  const id = entetes['x-user-id'];
  if (typeof id !== 'string' || !id.trim()) {
    throw new UnauthorizedException('Utilisateur non authentifié : passer par la gateway');
  }
  return id;
}

export function exigerAdmin(entetes: IncomingHttpHeaders): string {
  const id = lireUtilisateur(entetes);
  if (!String(entetes['x-user-roles'] ?? '').split(',').includes('ROLE_ADMIN')) {
    throw new ForbiddenException('Réservé aux administrateurs');
  }
  return id;
}

export const UtilisateurCourant = createParamDecorator((_: unknown, contexte: ExecutionContext) =>
  lireUtilisateur(contexte.switchToHttp().getRequest().headers),
);

export const Administrateur = createParamDecorator((_: unknown, contexte: ExecutionContext) =>
  exigerAdmin(contexte.switchToHttp().getRequest().headers),
);
