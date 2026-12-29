import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService, NOMS_ROLES } from '../coeur/auth.service';

@Component({
  imports: [RouterLink],
  template: `
    <div class="cadre page etroite">
      <h1>Cette page n'est pas pour votre compte</h1>
      <p>Vous êtes connecté comme {{ nom }}. Changez de compte pour y accéder, ou revenez à l'accueil.</p>
      <div class="rangee"><a class="bouton" routerLink="/">Retour à l'accueil</a><button type="button" class="bouton second" (click)="auth.deconnexion()">Changer de compte</button></div>
    </div>
  `,
})
export class AccesRefusePage {
  readonly auth = inject(AuthService);
  readonly nom = this.auth.role() ? NOMS_ROLES[this.auth.role()!].toLowerCase() : 'utilisateur sans rôle';
}

@Component({
  imports: [RouterLink],
  template: `<div class="cadre page etroite"><h1>Cette page n'existe pas</h1><p>L'adresse a peut-être changé.</p><a class="bouton" style="justify-self: start" routerLink="/">Retour à l'accueil</a></div>`,
})
export class IntrouvablePage {}
