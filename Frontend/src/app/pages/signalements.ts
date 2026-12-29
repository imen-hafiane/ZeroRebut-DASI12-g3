import { AsyncPipe, DatePipe } from '@angular/common';
import { Component, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { catchError, forkJoin, map, of } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { MessagesService } from '../coeur/messages.service';
import { Article, libelle, Offre, Signalement } from '../coeur/modeles';
import { Liste, ListeComponent, StatutComponent } from '../partage/composants';

@Component({
  imports: [AsyncPipe, DatePipe, FormsModule, ListeComponent, StatutComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Mes signalements</h1><p>Un administrateur examine chaque signalement et peut suspendre l'offre ou bloquer le lot.</p></div></div>
      @if (choisie(); as o) {
        <form class="encart formulaire" (ngSubmit)="envoyer(o)">
          <h2>Signaler « {{ o.titre }} »</h2>
          <div class="colonnes">
            <label class="champ"><span>Problème</span>
              <select name="type" [(ngModel)]="type">@for (t of types; track t) { <option [value]="t">{{ libelle(t) }}</option> }</select>
            </label>
            @if (type !== 'PANIER_NON_CONFORME') {
              <label class="champ"><span>Produit concerné</span>
                <select name="produit" [(ngModel)]="idProduit">@for (a of articles(); track a.id) { <option [ngValue]="a.id">{{ a.nom }}</option> }</select>
              </label>
            }
            <label class="champ"><span>Gravité</span>
              <select name="priorite" [(ngModel)]="priorite">@for (p of priorites; track p) { <option [value]="p">{{ libelle(p) }}</option> }</select>
            </label>
          </div>
          <label class="champ"><span>Que s'est-il passé ?</span><textarea name="description" required maxlength="2000" [(ngModel)]="description"></textarea></label>
          <div class="rangee"><button class="bouton" [disabled]="!description.trim()">Envoyer le signalement</button><button type="button" class="bouton second" (click)="choisie.set(null)">Abandonner</button></div>
        </form>
      }
      <zr-liste [liste]="liste" vide="Aucun signalement. Pour en faire un, ouvrez Mes réservations et choisissez « Signaler un problème ».">
        <ul class="lignes">
          @for (s of liste.elements(); track s.idSignalement) {
            <li><div class="pile"><h3>{{ libelle(s.type) }} <zr-statut [valeur]="s.statut" /></h3>
              <p class="discret">@if (s.idOffre) { {{ (api.resumeOffre(s.idOffre) | async)?.titre ?? 'Offre n° ' + s.idOffre }}, } signalé le {{ s.dateSignalement | date: 'd MMMM à HH:mm' }}</p></div></li>
          }
        </ul>
      </zr-liste>
    </div>
  `,
})
export class SignalementsPage implements OnInit {
  /** Offre à signaler, passée dans l'adresse : /signalements?offre=3 */
  readonly offre = input<string>();
  readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  readonly liste = new Liste<Signalement>();
  readonly choisie = signal<Offre | null>(null);
  readonly articles = signal<Article[]>([]);
  readonly types = ['PANIER_NON_CONFORME', 'PRODUIT_PERIME', 'PRODUIT_ABIME'];
  readonly priorites = ['FAIBLE', 'MOYENNE', 'ELEVEE', 'CRITIQUE'];
  readonly libelle = libelle;
  type = 'PANIER_NON_CONFORME';
  priorite = 'MOYENNE';
  description = '';
  idProduit?: number;

  ngOnInit(): void {
    this.charger();
    const id = this.offre();
    if (id) {
      this.api.offre(+id).subscribe((o) => {
        this.choisie.set(o);
        this.idProduit = o.panier.lignes[0]?.idProduit;
        forkJoin(o.panier.lignes.map((l) => this.api.article(l.idProduit).pipe(catchError(() => of(null))))).subscribe((a) => this.articles.set(a.filter((x) => x !== null)));
      });
    }
  }

  charger(): void { this.liste.charger(this.api.signalements().pipe(map((p) => p.content))); }

  envoyer(o: Offre): void {
    const idProduit = this.type === 'PANIER_NON_CONFORME' ? undefined : this.idProduit;
    this.api.signaler({ idOffre: o.idOffre, idProduit, type: this.type, priorite: this.priorite, description: this.description.trim() }).subscribe(() => {
      this.messages.succes('Signalement envoyé.'); this.choisie.set(null); this.description = ''; this.charger();
    });
  }
}
