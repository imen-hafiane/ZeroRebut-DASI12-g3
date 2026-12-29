import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { AuthService } from '../../coeur/auth.service';
import { Article, Offre, quantite, Reservation } from '../../coeur/modeles';
import { Liste, ListeComponent } from '../../partage/composants';
import { joursRestants } from './stock';

@Component({
  imports: [RouterLink, ListeComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Bonjour {{ prenom }}</h1><p>Ce qui demande votre attention aujourd'hui.</p></div><a class="bouton" routerLink="/commerce/stock" [queryParams]="{ ajouter: 1 }">Ajouter un article</a></div>

      <ul class="chiffres">
        <li><a routerLink="/commerce/reservations"><strong>{{ enAttente() }}</strong> réservations à confirmer</a></li>
        <li><a routerLink="/commerce/offres"><strong>{{ enVente() }}</strong> offres en vente</a></li>
        <li><a routerLink="/commerce/stock"><strong>{{ urgents().length }}</strong> articles à écouler sous 3 jours</a></li>
      </ul>

      <section class="section">
        <h2>À écouler en premier</h2>
        <zr-liste [liste]="stock" vide="Votre stock est vide. Ajoutez vos articles pour suivre leurs dates de péremption.">
          @if (urgents().length) {
            <ul class="lignes">
              @for (a of urgents(); track a.id) {
                <li>
                  <div class="pile"><h3>{{ a.nom }}</h3><p class="discret">{{ quantite(a.quantiteDisponible, a.unite) }}, {{ jours(a) }}</p></div>
                  <div class="rangee">
                    <a class="bouton court" routerLink="/commerce/offres" [queryParams]="{ article: a.id }">Créer une offre</a>
                    <a class="bouton second court" routerLink="/commerce/dons" [queryParams]="{ article: a.id }">Donner</a>
                  </div>
                </li>
              }
            </ul>
          } @else { <p class="encart">Rien n'expire dans les 3 prochains jours.</p> }
        </zr-liste>
      </section>
    </div>
  `,
  styles: `
    .chiffres { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); background: var(--menthe); border-radius: 0.9rem; }
    .chiffres a { display: grid; gap: 0.2rem; padding: 1.3rem 1.5rem; color: inherit; text-decoration: none; }
    .chiffres a:hover { text-decoration: underline; }
    .chiffres strong { font: 700 2.4rem/1 var(--titre); color: var(--basilic); }
  `,
})
export class TableauPage {
  private readonly api = inject(ApiService);
  private readonly moi = inject(AuthService).utilisateur()!;
  readonly prenom = this.moi.nom.split(' ')[0];
  readonly stock = new Liste<Article>();
  private readonly offres = new Liste<Offre>();
  private readonly reservations = new Liste<Reservation>();
  readonly quantite = quantite;
  readonly jours = joursRestants;
  readonly urgents = computed(() =>
    this.stock.elements()
      .filter((a) => a.quantiteDisponible > 0 && !['REBUTE', 'BLOQUE', 'PERIME'].includes(a.statut) && (a.joursRestantsAvantPeremption ?? 99) >= 0 && (a.joursRestantsAvantPeremption ?? 99) <= 3)
      .sort((a, b) => a.datePeremption.localeCompare(b.datePeremption)));
  readonly enVente = computed(() => this.offres.elements().filter((o) => o.statut === 'DISPONIBLE').length);
  readonly enAttente = computed(() => this.reservations.elements().filter((r) => r.statut === 'EN_ATTENTE').length);

  constructor() {
    this.stock.charger(this.api.stock(this.moi.id));
    this.offres.charger(this.api.offres({ commercant: this.moi.id }).pipe(map((p) => p.content)));
    this.reservations.charger(this.api.reservations().pipe(map((l) => l.filter((r) => r.idCommercant === this.moi.id))));
  }
}
