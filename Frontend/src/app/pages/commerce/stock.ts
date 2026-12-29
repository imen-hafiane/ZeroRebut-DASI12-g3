import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../coeur/api.service';
import { AuthService } from '../../coeur/auth.service';
import { dansJours } from '../../coeur/dates';
import { MessagesService } from '../../coeur/messages.service';
import { Article, CATEGORIES_PRODUIT, libelle, quantite, UNITES } from '../../coeur/modeles';
import { ConfirmationService, FenetreComponent, Liste, ListeComponent, StatutComponent } from '../../partage/composants';

export function joursRestants(a: Article): string {
  const jours = a.joursRestantsAvantPeremption ?? 0;
  if (jours < 0) return 'date dépassée';
  if (jours === 0) return "expire aujourd'hui";
  return jours === 1 ? 'expire demain' : `expire dans ${jours} jours`;
}

@Component({
  imports: [DecimalPipe, FormsModule, RouterLink, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Stock</h1><p>Les articles les plus proches de leur date limite sont en haut.</p></div><button type="button" class="bouton" (click)="ouvrir()">Ajouter un article</button></div>
      <zr-liste [liste]="liste" vide="Votre stock est vide.">
        <div class="defile">
          <table>
            <thead><tr><th>Article</th><th>Péremption</th><th class="nombre">Quantité</th><th class="nombre">Prix</th><th>État</th><th></th></tr></thead>
            <tbody>
              @for (a of tries(); track a.id) {
                <tr>
                  <td><strong>{{ a.nom }}</strong><br><span class="discret petit">{{ libelle(a.categorie) }}</span></td>
                  <td [class.urgent]="(a.joursRestantsAvantPeremption ?? 9) <= 3">{{ jours(a) }}</td>
                  <td class="nombre">{{ quantite(a.quantiteDisponible, a.unite) }} @if (a.estEnAlerteQuantite) { <br><span class="petit urgent">stock bas</span> }</td>
                  <td class="nombre">{{ a.prixOriginal | number: '1.3-3' }}</td>
                  <td><zr-statut [valeur]="a.statut" /></td>
                  <td><div class="rangee">
                    @if (vendable(a)) {
                      <a class="bouton court" routerLink="/commerce/offres" [queryParams]="{ article: a.id }">Offre</a>
                      <a class="bouton second court" routerLink="/commerce/dons" [queryParams]="{ article: a.id }">Don</a>
                    }
                    @if (a.quantiteDisponible > 0 && a.statut === 'PERIME') { <button type="button" class="bouton danger court" (click)="jeter(a)">Jeter</button> }
                    <button type="button" class="lien" (click)="ouvrir(a)">Modifier</button>
                    <button type="button" class="lien" (click)="supprimer(a)">Supprimer</button>
                  </div></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </zr-liste>
    </div>

    <zr-fenetre [titre]="article.id ? 'Modifier un article' : 'Ajouter un article'" [ouverte]="ouverte()" (fermee)="ouverte.set(false)">
      <form class="formulaire" #f="ngForm" (ngSubmit)="enregistrer()">
        <label class="champ"><span>Nom</span><input name="nom" required minlength="2" maxlength="120" [(ngModel)]="article.nom"></label>
        <div class="colonnes">
          <label class="champ"><span>Catégorie</span><select name="categorie" required [(ngModel)]="article.categorie">@for (c of categories; track c) { <option [value]="c">{{ libelle(c) }}</option> }</select></label>
          <label class="champ"><span>À consommer avant le</span><input name="date" type="date" required [(ngModel)]="article.datePeremption"></label>
          <label class="champ"><span>Quantité</span><input name="quantite" type="number" min="0" step="any" required [(ngModel)]="article.quantiteDisponible"></label>
          <label class="champ"><span>Unité</span><select name="unite" required [(ngModel)]="article.unite">@for (u of unites; track u) { <option [value]="u">{{ libelle(u) }}</option> }</select></label>
          <label class="champ"><span>Prix normal (DT)</span><input name="prix" type="number" min="0.01" step="any" required [(ngModel)]="article.prixOriginal"></label>
          <label class="champ"><span>Alerte sous</span><input name="alerte" type="number" min="0" step="any" required [(ngModel)]="article.quantiteAlerte"></label>
        </div>
        <label class="champ"><span>Nom du magasin</span><input name="magasin" required [(ngModel)]="article.nomMagasin"></label>
        <footer><button class="bouton" [disabled]="f.invalid">{{ article.id ? 'Enregistrer' : 'Ajouter au stock' }}</button></footer>
      </form>
    </zr-fenetre>
  `,
  styles: `.urgent { color: var(--tomate); font-weight: 600; }`,
})
export class StockPage implements OnInit {
  readonly ajouter = input<string>();
  private readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  private readonly moi = inject(AuthService).utilisateur()!;
  readonly liste = new Liste<Article>();
  readonly tries = computed(() => [...this.liste.elements()].sort((a, b) => a.datePeremption.localeCompare(b.datePeremption)));
  readonly ouverte = signal(false);
  readonly categories = CATEGORIES_PRODUIT;
  readonly unites = UNITES;
  readonly libelle = libelle;
  readonly quantite = quantite;
  readonly jours = joursRestants;
  article: Partial<Article> = {};

  ngOnInit(): void {
    this.charger();
    if (this.ajouter()) this.ouvrir();
  }

  charger(): void { this.liste.charger(this.api.stock(this.moi.id)); }

  vendable = (a: Article) => a.quantiteDisponible > 0 && !['PERIME', 'REBUTE', 'BLOQUE'].includes(a.statut);

  ouvrir(a?: Article): void {
    this.article = a ? { ...a } : {
      categorie: 'BOULANGERIE_PATISSERIE', unite: 'PIECE', quantiteAlerte: 2, idCommercant: this.moi.id,
      datePeremption: dansJours(2).toISOString().slice(0, 10), nomMagasin: this.liste.elements()[0]?.nomMagasin ?? this.moi.nom,
    };
    this.ouverte.set(true);
  }

  enregistrer(): void {
    const a = this.article;
    (a.id ? this.api.modifierArticle(a.id, a) : this.api.creerArticle(a)).subscribe(() => {
      this.ouverte.set(false); this.messages.succes(a.id ? 'Article enregistré.' : 'Article ajouté au stock.'); this.charger();
    });
  }

  jeter(a: Article): void {
    this.api.jeterArticle(a.id, 'Date dépassée').subscribe(() => { this.messages.succes('Article sorti du stock.'); this.charger(); });
  }

  async supprimer(a: Article): Promise<void> {
    if (!(await this.confirmation.demander(`« ${a.nom} » et l'historique de ses mouvements seront effacés.`, "Supprimer l'article"))) return;
    this.api.supprimerArticle(a.id).subscribe(() => { this.messages.succes('Article supprimé.'); this.charger(); });
  }
}
