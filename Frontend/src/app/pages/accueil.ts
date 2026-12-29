import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { AuthService } from '../coeur/auth.service';
import { echeance } from '../coeur/dates';
import { Offre } from '../coeur/modeles';
import { EtiquetteComponent, Liste, ListeComponent, PanierComponent } from '../partage/composants';

@Component({
  imports: [RouterLink, EtiquetteComponent, ListeComponent, PanierComponent],
  template: `
    <section class="ouverture">
      <div class="cadre">
        <div class="texte">
          <h1>Les invendus du jour, à prix réduit</h1>
          <p>Réservez un panier chez un commerçant, passez le chercher avec votre code de retrait et payez sur place.</p>
          <div class="rangee">
            <a class="bouton zeste" routerLink="/offres">Voir les offres</a>
            @if (!auth.utilisateur()) {
              <button type="button" class="bouton clair" (click)="auth.inscription()" [disabled]="!auth.disponible()">Créer un compte</button>
            }
          </div>
        </div>
        @if (urgente(); as offre) {
          <a class="urgente" [routerLink]="['/offres', offre.idOffre]">
            <span>Premier panier à partir, {{ limite(offre) }}</span>
            <strong>{{ offre.titre }}</strong>
            <zr-etiquette [offre]="offre" [grande]="true" />
          </a>
        }
      </div>
    </section>

    <div class="cadre page">
      <section class="section">
        <div class="entete"><h2>En vente maintenant</h2><a routerLink="/offres">Toutes les offres</a></div>
        <zr-liste [liste]="offres" vide="Aucun panier en vente pour l'instant. Les commerçants publient surtout en fin de journée.">
          <div class="paniers">@for (o of offres.elements().slice(0, 6); track o.idOffre) { <zr-panier [offre]="o" /> }</div>
        </zr-liste>
      </section>

      <section class="publics">
        <div><h2>Vous achetez</h2><p>Réservez en ligne, le commerçant confirme, et vous choisissez votre créneau de retrait.</p></div>
        <div><h2>Vous tenez un commerce</h2><p>Suivez les dates de péremption et transformez ce qui reste en paniers ou en dons.</p></div>
        <div><h2>Vous êtes une association</h2><p>Réservez les dons proposés près de chez vous et récupérez-les avec un code.</p></div>
      </section>
    </div>
  `,
  styles: `
    .ouverture { background: var(--basilic); color: var(--blanc); --trou: var(--basilic); }
    .ouverture .cadre { display: grid; grid-template-columns: 1.15fr 1fr; gap: 2rem 4rem; align-items: center; padding-block: 4rem 4.5rem; }
    .texte { display: grid; gap: 1.4rem; }
    h1 { font-size: clamp(2.4rem, 1.5rem + 3.8vw, 4.3rem); line-height: 1; letter-spacing: -0.035em; }
    .texte p { font-size: 1.15rem; max-width: 44ch; color: #dff2e6; }
    .clair { background: transparent; border-color: currentColor; }
    .urgente { display: grid; gap: 0.7rem; justify-items: start; color: inherit; text-decoration: none; }
    .urgente > strong { font: 650 1.9rem/1.1 var(--titre); }
    .urgente zr-etiquette { transform: rotate(-3deg); transform-origin: left; margin-top: 0.8rem; }
    .publics { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 1.5rem 3rem; padding-top: 2.5rem; border-top: 1px solid var(--trait); }
    .publics div { display: grid; gap: 0.5rem; align-content: start; }
    @media (max-width: 820px) { .ouverture .cadre { grid-template-columns: 1fr; padding-block: 2.75rem 3rem; } }
  `,
})
export class AccueilPage {
  readonly auth = inject(AuthService);
  readonly offres = new Liste<Offre>();
  readonly urgente = computed(() => this.offres.elements()[0]);
  readonly limite = (o: Offre) => `${echeance(o.dateExpiration)}`;

  constructor() {
    this.offres.charger(inject(ApiService).offres({ statut: 'DISPONIBLE', sort: 'dateExpiration,asc' }).pipe(map((p) => p.content)));
  }
}
