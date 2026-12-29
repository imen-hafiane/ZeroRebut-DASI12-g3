import { DecimalPipe } from '@angular/common';
import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map, of, switchMap } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { AuthService } from '../../coeur/auth.service';
import { dansHeures, echeance, pourChamp } from '../../coeur/dates';
import { MessagesService } from '../../coeur/messages.service';
import { Article, Categorie, libelle, Offre } from '../../coeur/modeles';
import { ConfirmationService, FenetreComponent, Liste, ListeComponent, StatutComponent } from '../../partage/composants';

@Component({
  imports: [DecimalPipe, FormsModule, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Mes offres</h1><p>Publier une offre retire ses articles du stock. La retirer de la vente rend les paniers non vendus.</p></div><button type="button" class="bouton" (click)="ouvrir()">Créer une offre</button></div>
      <zr-liste [liste]="liste" vide="Vous n'avez pas encore d'offre.">
        <ul class="lignes">
          @for (o of liste.elements(); track o.idOffre) {
            <li>
              <div class="pile"><h3>{{ o.titre }} <zr-statut [valeur]="o.statut" /></h3>
                <p class="discret">{{ o.prixReduit | number: '1.3-3' }} DT au lieu de {{ o.prixInitial | number: '1.3-3' }}. @if (o.statut !== 'BROUILLON') { Reste {{ o.quantiteDisponible }} sur {{ o.panier.quantite }}. } Jusqu'à {{ limite(o.dateExpiration) }}</p></div>
              <div class="rangee">
                @if (o.statut === 'BROUILLON' || o.statut === 'SUSPENDUE') { <button type="button" class="bouton court" (click)="changer(o, 'publier', 'Offre publiée.')">Publier</button> }
                @if (o.statut === 'DISPONIBLE') { <button type="button" class="bouton second court" (click)="changer(o, 'suspendre', 'Offre suspendue.')">Suspendre</button> }
                @if (['DISPONIBLE', 'SUSPENDUE', 'EPUISEE'].includes(o.statut)) { <button type="button" class="bouton danger court" (click)="retirer(o)">Retirer de la vente</button> }
                @if (o.statut === 'BROUILLON' || o.statut === 'ANNULEE') { <button type="button" class="lien" (click)="supprimer(o)">Supprimer</button> }
              </div>
            </li>
          }
        </ul>
      </zr-liste>
    </div>

    <zr-fenetre titre="Créer une offre" [ouverte]="ouverte()" (fermee)="ouverte.set(false)">
      @if (stock().length) {
        <form class="formulaire" #f="ngForm" (ngSubmit)="enregistrer()">
          <label class="champ"><span>Titre</span><input name="titre" required maxlength="150" placeholder="Panier du boulanger" [(ngModel)]="offre.titre"></label>
          <label class="champ"><span>Description</span><textarea name="description" maxlength="1000" [(ngModel)]="offre.description"></textarea></label>
          <fieldset>
            <legend>Dans chaque panier</legend>
            @for (l of lignes; track $index) {
              <div class="ligne">
                <select [name]="'article' + $index" required [(ngModel)]="l.idProduit" aria-label="Article">@for (a of stock(); track a.id) { <option [ngValue]="a.id">{{ a.nom }} ({{ a.quantiteDisponible }} en stock)</option> }</select>
                <input [name]="'nombre' + $index" type="number" min="1" step="1" required [(ngModel)]="l.quantite" aria-label="Quantité par panier">
                @if (lignes.length > 1) { <button type="button" class="lien" (click)="lignes.splice($index, 1)">Retirer</button> }
              </div>
            }
            <button type="button" class="lien" (click)="lignes.push({ idProduit: stock()[0].id, quantite: 1 })">Ajouter un article</button>
          </fieldset>
          <div class="colonnes">
            <label class="champ"><span>Nombre de paniers</span><input name="quantite" type="number" min="1" step="1" required [(ngModel)]="offre.quantite"></label>
            <label class="champ"><span>À retirer avant</span><input name="limite" type="datetime-local" required [(ngModel)]="offre.limite"></label>
            <label class="champ"><span>Prix normal (DT)</span><input name="initial" type="number" min="0.1" step="any" required [(ngModel)]="offre.prixInitial"></label>
            <label class="champ"><span>Prix réduit (DT)</span><input name="reduit" type="number" min="0.1" step="any" required [(ngModel)]="offre.prixReduit"></label>
          </div>
          <label class="champ"><span>Catégorie</span><input name="categorie" list="categories" required maxlength="80" [(ngModel)]="offre.categorie"><small>Choisissez dans la liste ou écrivez une nouvelle catégorie.</small></label>
          <datalist id="categories">@for (c of categories(); track c.idCategorie) { <option [value]="c.nom"></option> }</datalist>
          @if (probleme(); as p) { <p class="probleme" role="alert">{{ p }}</p> }
          <footer>
            <button type="button" class="bouton second" [disabled]="f.invalid || envoi()" (click)="enregistrer(false)">Garder en brouillon</button>
            <button class="bouton" [disabled]="f.invalid || envoi()">Publier</button>
          </footer>
        </form>
      } @else { <p>Il faut d'abord un article disponible dans votre stock.</p> }
    </zr-fenetre>
  `,
  styles: `
    fieldset { border: 1px solid var(--trait); border-radius: 0.6rem; padding: 1rem; display: grid; gap: 0.7rem; justify-items: start; margin: 0; }
    legend { font-weight: 600; font-size: 0.95rem; padding-inline: 0.3rem; }
    .ligne { display: grid; grid-template-columns: 1fr 5.5rem auto; gap: 0.6rem; width: 100%; align-items: center; }
    .probleme { color: var(--tomate); font-weight: 600; }
  `,
})
export class MesOffresPage implements OnInit {
  /** Article à mettre en vente, venu de la page Stock : /commerce/offres?article=3 */
  readonly article = input<string>();
  private readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  private readonly moi = inject(AuthService).utilisateur()!;
  readonly liste = new Liste<Offre>();
  readonly stock = signal<Article[]>([]);
  readonly categories = signal<Categorie[]>([]);
  readonly ouverte = signal(false);
  readonly envoi = signal(false);
  readonly probleme = signal('');
  readonly limite = echeance;
  offre = { titre: '', description: '', categorie: '', quantite: 1, prixInitial: null as number | null, prixReduit: null as number | null, limite: '' };
  lignes: { idProduit: number; quantite: number }[] = [];

  ngOnInit(): void {
    this.charger();
    if (this.article()) this.ouvrir(+this.article()!);
  }

  charger(): void {
    this.liste.charger(this.api.offres({ commercant: this.moi.id, sort: 'idOffre,desc' }).pipe(map((p) => p.content)));
  }

  ouvrir(idArticle?: number): void {
    this.probleme.set('');
    this.api.categories().subscribe((c) => this.categories.set(c));
    this.api.stock(this.moi.id).subscribe((articles) => {
      const vendables = articles.filter((a) => a.quantiteDisponible >= 1 && !['PERIME', 'REBUTE', 'BLOQUE'].includes(a.statut));
      const choisi = vendables.find((a) => a.id === idArticle) ?? vendables[0];
      this.stock.set(vendables);
      this.lignes = choisi ? [{ idProduit: choisi.id, quantite: 1 }] : [];
      this.offre = {
        titre: idArticle && choisi ? `Panier ${choisi.nom.toLowerCase()}` : '', description: '', categorie: choisi ? libelle(choisi.categorie) : '',
        quantite: 1, prixInitial: choisi?.prixOriginal ?? null, prixReduit: null, limite: pourChamp(dansHeures(6)),
      };
      this.ouverte.set(true);
    });
  }

  enregistrer(publier = true): void {
    const o = this.offre;
    if (o.prixReduit! >= o.prixInitial!) return this.probleme.set('Le prix réduit doit être inférieur au prix normal.');
    if (new Date(o.limite) <= new Date()) return this.probleme.set("L'heure limite est déjà passée.");
    const manque = this.stock().find((a) => {
      const total = this.lignes.filter((l) => l.idProduit === a.id).reduce((s, l) => s + l.quantite, 0) * o.quantite;
      return total > a.quantiteDisponible;
    });
    if (manque) return this.probleme.set(`Pas assez de « ${manque.nom} » : il en reste ${manque.quantiteDisponible}.`);

    this.envoi.set(true);
    const existante = this.categories().find((c) => c.nom.toLowerCase() === o.categorie.trim().toLowerCase());
    (existante ? of(existante) : this.api.creerCategorie(o.categorie.trim())).pipe(
      switchMap((c) => this.api.creerOffre({
        idCommercant: this.moi.id, titre: o.titre, description: o.description || null, prixInitial: o.prixInitial, prixReduit: o.prixReduit,
        dateExpiration: o.limite, panier: { nom: o.titre.slice(0, 120), quantite: o.quantite, idCategorie: c.idCategorie, lignes: this.lignes },
      })),
      switchMap((creee) => (publier ? this.api.changerOffre(creee.idOffre, 'publier') : of(creee))),
    ).subscribe({
      next: () => { this.fini(publier ? 'Offre publiée.' : 'Brouillon gardé.'); },
      // Une création réussie suivie d'une publication refusée laisse un brouillon : la liste doit le montrer
      error: () => { this.envoi.set(false); this.charger(); },
    });
  }

  private fini(texte: string): void {
    this.envoi.set(false); this.ouverte.set(false); this.messages.succes(texte); this.charger();
  }

  changer(o: Offre, action: 'publier' | 'suspendre' | 'desactiver', texte: string): void {
    this.api.changerOffre(o.idOffre, action).subscribe(() => { this.messages.succes(texte); this.charger(); });
  }

  async retirer(o: Offre): Promise<void> {
    if (await this.confirmation.demander('Les paniers non vendus reviendront dans votre stock. Cette offre ne pourra plus être publiée.', 'Retirer de la vente')) {
      this.changer(o, 'desactiver', 'Offre retirée de la vente.');
    }
  }

  async supprimer(o: Offre): Promise<void> {
    if (!(await this.confirmation.demander(`« ${o.titre} » sera effacée.`, "Supprimer l'offre"))) return;
    this.api.supprimerOffre(o.idOffre).subscribe(() => { this.messages.succes('Offre supprimée.'); this.charger(); });
  }
}
