import { Component, inject } from '@angular/core';
import { AuthService, NOMS_ROLES } from '../coeur/auth.service';

const DROITS = {
  CONSOMMATEUR: 'Vous réservez des paniers, passez commande et signalez un problème.',
  COMMERCANT: 'Vous gérez votre stock, vos offres, vos dons et les retraits.',
  ASSOCIATION: 'Vous réservez des dons et planifiez leur retrait.',
  ADMIN: 'Vous traitez les signalements et gérez les comptes.',
};

@Component({
  template: `
    <div class="cadre page etroite">
      <h1>Mon compte</h1>
      @if (auth.utilisateur(); as moi) {
        <dl>
          <dt>Nom</dt><dd>{{ moi.nom }}</dd>
          <dt>Identifiant</dt><dd>{{ moi.identifiant }}</dd>
          <dt>E-mail</dt><dd>{{ moi.email || 'Non renseigné' }}</dd>
          <dt>Rôle</dt><dd><strong>{{ moi.role ? noms[moi.role] : 'Aucun' }}</strong><br><span class="discret">{{ moi.role ? droits[moi.role] : 'Demandez un rôle à un administrateur.' }}</span></dd>
        </dl>
        @if (moi.role === 'CONSOMMATEUR') {
          <p class="encart">Vous tenez un commerce ou représentez une association ? Un administrateur peut changer votre rôle. Reconnectez-vous ensuite pour voir votre nouvel espace.</p>
        }
        <div class="rangee">
          <button type="button" class="bouton" (click)="auth.gererCompte()">Modifier mes informations</button>
          <button type="button" class="bouton second" (click)="auth.deconnexion()">Se déconnecter</button>
        </div>
      }
    </div>
  `,
  styles: `
    dl { display: grid; grid-template-columns: 9rem 1fr; margin: 0; }
    dt, dd { margin: 0; padding: 0.9rem 0; border-top: 1px solid var(--trait); }
    dt { color: var(--gris); }
  `,
})
export class ProfilPage {
  readonly auth = inject(AuthService);
  readonly noms = NOMS_ROLES;
  readonly droits = DROITS;
}
