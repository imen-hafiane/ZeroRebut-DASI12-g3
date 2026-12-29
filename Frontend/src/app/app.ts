import { Component, computed, effect, ElementRef, inject, signal, viewChild } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, interval, startWith } from 'rxjs';
import { AuthService, NOMS_ROLES, Role } from './coeur/auth.service';
import { MessagesService } from './coeur/messages.service';
import { CompteurService } from './coeur/compteur.service';
import { ConfirmationComponent } from './partage/composants';

interface Lien { texte: string; chemin: string }

/** Le menu montre seulement ce que le rôle permet de faire. */
const MENUS: Record<Role, Lien[]> = {
  CONSOMMATEUR: [
    { texte: 'Offres', chemin: '/offres' }, { texte: 'Mes réservations', chemin: '/mes-reservations' },
    { texte: 'Retraits', chemin: '/retraits' }, { texte: 'Signalements', chemin: '/signalements' },
  ],
  COMMERCANT: [
    { texte: 'Tableau de bord', chemin: '/commerce' }, { texte: 'Stock', chemin: '/commerce/stock' }, { texte: 'Offres', chemin: '/commerce/offres' },
    { texte: 'Dons', chemin: '/commerce/dons' }, { texte: 'Réservations', chemin: '/commerce/reservations' }, { texte: 'Retraits', chemin: '/commerce/retraits' },
  ],
  ASSOCIATION: [{ texte: 'Dons', chemin: '/dons' }, { texte: 'Retraits', chemin: '/retraits' }, { texte: 'Offres', chemin: '/offres' }],
  ADMIN: [{ texte: 'Signalements', chemin: '/admin/signalements' }, { texte: 'Comptes', chemin: '/admin/comptes' }, { texte: 'Historique', chemin: '/admin/historique' }],
};

@Component({
  selector: 'zr-app',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ConfirmationComponent],
  template: `
    <a class="evitement" href="#contenu">Aller au contenu</a>
    <header class="barre">
      <div class="cadre">
        <a class="marque" routerLink="/"><img src="favicon.svg" alt="" width="32" height="32"> ZeroRebut</a>
        <button type="button" class="ouvrir" [attr.aria-expanded]="menuOuvert()" (click)="menuOuvert.set(!menuOuvert())">Menu</button>
        <div class="contenu" [class.ouvert]="menuOuvert()">
          <nav aria-label="Menu principal">
            @for (lien of liens(); track lien.chemin) {
              <a [routerLink]="lien.chemin" routerLinkActive="actif" [routerLinkActiveOptions]="{ exact: lien.chemin === '/commerce' }">{{ lien.texte }}</a>
            }
          </nav>
          @if (auth.utilisateur(); as moi) {
            <div class="compte">
              <a routerLink="/notifications" routerLinkActive="actif">Notifications
                @if (compteur.nombre()) { <span class="nombre">{{ compteur.nombre() }}<span class="cache"> non lues</span></span> }
              </a>
              <a class="moi" routerLink="/profil" routerLinkActive="actif"><strong>{{ moi.nom }}</strong><small>{{ nomRole() }}</small></a>
              <button type="button" (click)="auth.deconnexion()">Se déconnecter</button>
            </div>
          } @else {
            <div class="compte">
              <button type="button" (click)="auth.connexion()" [disabled]="!auth.disponible()">Se connecter</button>
              <button type="button" class="bouton zeste court" (click)="auth.inscription()" [disabled]="!auth.disponible()">Créer un compte</button>
            </div>
          }
        </div>
      </div>
    </header>
    @if (!auth.disponible()) {
      <p class="panne">La connexion est indisponible pour le moment. Vous pouvez parcourir les offres ; rechargez la page pour réessayer.</p>
    }
    <main id="contenu"><router-outlet /></main>
    <div #zone class="messages" popover="manual" aria-live="polite">
      @for (m of messages.liste(); track m.id) {
        <p [class.erreur]="m.erreur">{{ m.texte }} <button type="button" (click)="messages.fermer(m.id)">Fermer</button></p>
      }
    </div>
    <zr-confirmation />
  `,
  styles: `
    .evitement { position: absolute; left: -999px; }
    .evitement:focus { left: 1rem; top: 1rem; z-index: 20; background: var(--zeste); padding: 0.6rem 1rem; }
    .barre { position: sticky; top: 0; z-index: 10; background: var(--basilic); color: var(--blanc); }
    .barre .cadre { width: min(1320px, 100% - 2.5rem); display: flex; align-items: center; gap: 1.75rem; min-height: 4.25rem; }
    .marque { display: flex; align-items: center; gap: 0.5rem; font: 700 1.3rem var(--titre); color: inherit; text-decoration: none; }
    .marque img { border: 1.5px solid rgb(255 255 255 / 0.35); border-radius: 8px; }
    .contenu { flex: 1; display: flex; justify-content: space-between; align-items: center; gap: 1.25rem; }
    nav, .compte { display: flex; align-items: center; gap: 0.25rem; }
    nav a, .compte > a, .compte > button:not(.bouton) { padding: 0.5rem 0.7rem; border: 0; border-radius: 0.5rem; background: none; color: inherit; font: 500 0.98rem var(--texte); text-decoration: none; white-space: nowrap; cursor: pointer; }
    nav a:hover, .compte > a:hover, .compte > button:not(.bouton):hover { background: rgb(255 255 255 / 0.13); }
    a.actif { background: var(--basilic-fonce); }
    .moi { display: grid; line-height: 1.2; }
    .moi small { color: #bfe5cd; }
    .nombre { display: inline-block; min-width: 1.4rem; padding: 0 0.35rem; border-radius: 99px; background: var(--zeste); color: var(--encre); font-weight: 700; font-size: 0.85rem; text-align: center; }
    .ouvrir { display: none; margin-left: auto; padding: 0.5rem 0.9rem; border: 1.5px solid currentColor; border-radius: 0.5rem; background: none; color: inherit; font: 600 1rem var(--texte); }
    :focus-visible { outline-color: var(--zeste); }
    .panne { max-width: none; padding: 0.8rem 1.25rem; background: #fff0c4; text-align: center; }
    .messages { position: fixed; inset: auto 1rem 1rem auto; margin: 0; padding: 0; border: 0; background: none; overflow: visible; gap: 0.6rem; max-width: min(26rem, 100% - 2rem); }
    .messages:popover-open { display: grid; }
    .messages p { display: flex; justify-content: space-between; gap: 1rem; padding: 0.85rem 1.1rem; border-radius: 0.7rem; background: var(--basilic-fonce); color: var(--blanc); box-shadow: 0 10px 30px rgb(10 50 35 / 0.3); }
    .messages .erreur { background: var(--tomate); }
    .messages button { border: 0; background: none; color: inherit; font: inherit; text-decoration: underline; cursor: pointer; }
    @media (max-width: 1080px) {
      .barre .cadre { flex-wrap: wrap; padding-block: 0.7rem; }
      .ouvrir { display: block; }
      .contenu { display: none; flex-basis: 100%; }
      .contenu.ouvert { display: grid; gap: 0.5rem; }
      nav, .compte { flex-direction: column; align-items: stretch; }
    }
  `,
})
export class App {
  readonly auth = inject(AuthService);
  readonly messages = inject(MessagesService);
  readonly compteur = inject(CompteurService);
  readonly menuOuvert = signal(false);
  readonly liens = computed(() => { const role = this.auth.role(); return role ? MENUS[role] : [{ texte: 'Offres', chemin: '/offres' }]; });
  readonly nomRole = computed(() => { const role = this.auth.role(); return role ? NOMS_ROLES[role] : 'Aucun rôle'; });

  private readonly zone = viewChild.required<ElementRef<HTMLElement>>('zone');

  constructor() {
    // Rouvrir la zone la place au-dessus d'une fenêtre déjà ouverte
    effect(() => {
      const zone = this.zone().nativeElement;
      if (zone.matches(':popover-open')) zone.hidePopover();
      if (this.messages.liste().length) zone.showPopover();
    });
    inject(Router).events.pipe(filter((e) => e instanceof NavigationEnd)).subscribe(() => this.menuOuvert.set(false));
    if (this.auth.utilisateur()) {
      interval(20_000).pipe(startWith(0)).subscribe(() => this.compteur.actualiser());
    }
  }
}
