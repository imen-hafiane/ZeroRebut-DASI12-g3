import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { Categorie, Offre } from '../coeur/modeles';
import { Liste, ListeComponent, PanierComponent } from '../partage/composants';

@Component({
  imports: [FormsModule, ListeComponent, PanierComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Offres du jour</h1><p>Triées par heure limite : les premières partent bientôt.</p></div></div>
      <form class="filtres" (ngSubmit)="chercher()">
        <label class="champ"><span>Catégorie</span>
          <select name="categorie" [(ngModel)]="categorie" (ngModelChange)="chercher()">
            <option value="">Toutes</option>
            @for (c of categories(); track c.idCategorie) { <option [value]="c.idCategorie">{{ c.nom }}</option> }
          </select>
        </label>
        <label class="champ"><span>Prix maximum (DT)</span>
          <input name="prix" type="number" min="0" step="0.5" [(ngModel)]="prixMax" (change)="chercher()">
        </label>
      </form>
      <zr-liste [liste]="offres" vide="Aucun panier ne correspond. Élargissez le prix ou changez de catégorie.">
        <div class="paniers">@for (o of offres.elements(); track o.idOffre) { <zr-panier [offre]="o" /> }</div>
      </zr-liste>
    </div>
  `,
  styles: `.filtres { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 260px)); gap: 1rem; }`,
})
export class OffresPage {
  private readonly api = inject(ApiService);
  readonly offres = new Liste<Offre>();
  readonly categories = signal<Categorie[]>([]);
  categorie = '';
  prixMax: number | null = null;

  constructor() {
    this.api.categories().subscribe((c) => this.categories.set(c));
    this.chercher();
  }

  chercher(): void {
    this.offres.charger(
      this.api.offres({ statut: 'DISPONIBLE', categorie: this.categorie, prixMax: this.prixMax, sort: 'dateExpiration,asc' }).pipe(map((p) => p.content)),
    );
  }
}
