import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { AuthService } from '../../coeur/auth.service';
import { dansJours, pourChamp } from '../../coeur/dates';
import { MessagesService } from '../../coeur/messages.service';
import { Article, Don, quantite } from '../../coeur/modeles';
import { ConfirmationService, FenetreComponent, Liste, ListeComponent, StatutComponent } from '../../partage/composants';

@Component({
  imports: [FormsModule, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Mes dons</h1><p>Un don retire ses articles du stock. Les associations le voient tout de suite.</p></div><button type="button" class="bouton" (click)="ouvrir()">Proposer un don</button></div>
      <zr-liste [liste]="liste" vide="Vous n'avez pas encore proposé de don.">
        <ul class="lignes">
          @for (d of liste.elements(); track d.id) {
            <li>
              <div class="pile"><h3>{{ d.titre }} <zr-statut [valeur]="d.statut" /></h3><p class="discret">{{ quantite(d.quantite, d.unite) }} @if (d.reserveParNom) { pour {{ d.reserveParNom }} }</p></div>
              @if (d.statut === 'DISPONIBLE') { <div class="rangee"><button type="button" class="bouton danger court" (click)="supprimer(d)">Retirer ce don</button></div> }
            </li>
          }
        </ul>
      </zr-liste>
    </div>
    <zr-fenetre titre="Proposer un don" [ouverte]="ouverte()" (fermee)="ouverte.set(false)">
      @if (stock().length) {
        <form class="formulaire" #f="ngForm" (ngSubmit)="enregistrer()">
          <label class="champ"><span>Article du stock</span><select name="article" required [(ngModel)]="don.idArticleStock">@for (a of stock(); track a.id) { <option [ngValue]="a.id">{{ a.nom }} ({{ quantite(a.quantiteDisponible, a.unite) }})</option> }</select></label>
          <div class="colonnes">
            <label class="champ"><span>Quantité</span><input name="quantite" type="number" min="1" [max]="maximum()" step="1" required [(ngModel)]="don.quantite"></label>
            <label class="champ"><span>À prendre avant</span><input name="limite" type="datetime-local" required [(ngModel)]="don.dateExpiration"></label>
          </div>
          <label class="champ"><span>Description</span><textarea name="description" required [(ngModel)]="don.description"></textarea></label>
          <label class="champ"><span>Adresse de retrait</span><input name="adresse" required maxlength="500" [(ngModel)]="don.adresseCollecte"></label>
          <footer><button class="bouton" [disabled]="f.invalid || don.quantite! > maximum()">Proposer ce don</button></footer>
        </form>
      } @else { <p>Il faut d'abord un article disponible dans votre stock.</p> }
    </zr-fenetre>
  `,
})
export class MesDonsPage implements OnInit {
  readonly article = input<string>();
  private readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  private readonly moi = inject(AuthService).utilisateur()!;
  readonly liste = new Liste<Don>();
  readonly stock = signal<Article[]>([]);
  readonly ouverte = signal(false);
  readonly quantite = quantite;
  don: Partial<Don> = {};

  ngOnInit(): void {
    this.charger();
    if (this.article()) this.ouvrir(+this.article()!);
  }

  charger(): void { this.liste.charger(this.api.donsDuDonateur(this.moi.id).pipe(map((l) => [...l].reverse()))); }

  maximum = () => Math.floor(this.choisi()?.quantiteDisponible ?? 0);
  private choisi = () => this.stock().find((a) => a.id === this.don.idArticleStock);

  ouvrir(idArticle?: number): void {
    this.api.stock(this.moi.id).subscribe((articles) => {
      const donnables = articles.filter((a) => a.quantiteDisponible >= 1 && !['PERIME', 'REBUTE', 'BLOQUE'].includes(a.statut));
      this.stock.set(donnables);
      this.don = {
        idArticleStock: (donnables.find((a) => a.id === idArticle) ?? donnables[0])?.id, quantite: 1, description: '',
        dateExpiration: pourChamp(dansJours(1)), adresseCollecte: this.liste.elements()[0]?.adresseCollecte ?? '',
      };
      this.ouverte.set(true);
    });
  }

  enregistrer(): void {
    const a = this.choisi()!;
    this.api.creerDon({ ...this.don, titre: a.nom, unite: a.unite, donateurId: this.moi.id, donateurNom: a.nomMagasin }).subscribe(() => {
      this.ouverte.set(false); this.messages.succes('Don proposé aux associations.'); this.charger();
    });
  }

  async supprimer(d: Don): Promise<void> {
    if (!(await this.confirmation.demander('Les articles reviendront dans votre stock.', 'Retirer ce don'))) return;
    this.api.supprimerDon(d.id).subscribe(() => { this.messages.succes('Don retiré.'); this.charger(); });
  }
}
