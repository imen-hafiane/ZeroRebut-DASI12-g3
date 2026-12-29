import { computed, Injectable, signal } from '@angular/core';
import Keycloak from 'keycloak-js';

export type Role = 'ADMIN' | 'COMMERCANT' | 'ASSOCIATION' | 'CONSOMMATEUR';

/** Du plus important au moins important : un compte affiche un seul espace. */
export const ROLES: Role[] = ['ADMIN', 'COMMERCANT', 'ASSOCIATION', 'CONSOMMATEUR'];

export const NOMS_ROLES: Record<Role, string> = {
  ADMIN: 'Administrateur',
  COMMERCANT: 'Commerçant',
  ASSOCIATION: 'Association',
  CONSOMMATEUR: 'Consommateur',
};

export interface Utilisateur {
  id: string;
  identifiant: string;
  nom: string;
  email: string;
  role: Role | null;
}

export const KEYCLOAK = { url: 'http://localhost:8180', realm: 'foodsave', clientId: 'zerorebut-frontend' };

/** Connexion avec Keycloak. Aucun mot de passe ne passe par notre application. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = new Keycloak(KEYCLOAK);

  readonly utilisateur = signal<Utilisateur | null>(null);
  readonly role = computed(() => this.utilisateur()?.role ?? null);
  /** Faux si Keycloak ne répond pas : les offres restent visibles, sans connexion. */
  readonly disponible = signal(true);

  async demarrer(): Promise<void> {
    try {
      const connecte = await this.keycloak.init({
        onLoad: 'check-sso',
        silentCheckSsoRedirectUri: `${location.origin}/silent-check-sso.html`,
        pkceMethod: 'S256',
        checkLoginIframe: false,
        messageReceiveTimeout: 5000,
      });
      if (connecte) {
        this.utilisateur.set(this.lireJeton());
      }
    } catch {
      this.disponible.set(false);
    }
  }

  connexion(retour = location.pathname + location.search): void {
    void this.keycloak.login({ redirectUri: location.origin + retour, locale: 'fr' });
  }

  inscription(): void {
    void this.keycloak.register({ redirectUri: location.origin, locale: 'fr' });
  }

  deconnexion(): void {
    void this.keycloak.logout({ redirectUri: location.origin });
  }

  /** Page Keycloak pour changer son nom, son e-mail ou son mot de passe. */
  gererCompte(): void {
    void this.keycloak.accountManagement();
  }

  /** Jeton valide pour les 30 prochaines secondes, renouvelé si besoin. */
  async jeton(): Promise<string | undefined> {
    if (!this.keycloak.authenticated) {
      return undefined;
    }
    try {
      await this.keycloak.updateToken(30);
      return this.keycloak.token;
    } catch {
      this.utilisateur.set(null);
      return undefined;
    }
  }

  private lireJeton(): Utilisateur {
    const jeton = this.keycloak.tokenParsed ?? {};
    const roles: string[] = jeton.realm_access?.roles ?? [];
    return {
      id: jeton.sub ?? '',
      identifiant: jeton['preferred_username'] ?? '',
      nom: jeton['name'] ?? jeton['preferred_username'] ?? '',
      email: jeton['email'] ?? '',
      role: ROLES.find((r) => roles.includes(r)) ?? null,
    };
  }
}
