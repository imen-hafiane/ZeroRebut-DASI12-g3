import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { AuthService } from '../coeur/auth.service';
import { echeance } from '../coeur/dates';
import { MessagesService } from '../coeur/messages.service';
import { Article, Offre } from '../coeur/modeles';
import { EtiquetteComponent, StatutComponent } from '../partage/composants';

@Component({
  imports: [FormsModule, RouterLink, DecimalPipe, EtiquetteComponent, StatutComponent],
  template: `
    <div class="cadre page">
      <a routerLink="/offres">Toutes les offres</a>
      @if (offre(); as o) {
        <article>
          <div class="section">
            <span class="discret">{{ o.panier.categorie.nom }}</span>
            <h1>{{ o.titre }}</h1>
            @if (o.description) { <p>{{ o.description }}</p> }
            @if (articles().length) {
              <div class="pile">
                <h2>Dans chaque panier</h2>
                <ul class="contenu">@for (l of articles(); track l.article.id) { <li><strong>{{ l.quantite }}</strong> {{ l.article.nom }}</li> }</ul>
                <p class="discret">Vendu par {{ articles()[0].article.nomMagasin }}</p>
              </div>
            }
          </div>
          <aside class="encart">
            <zr-etiquette [offre]="o" [grande]="true" />
            <p>À retirer avant <strong>{{ limite() }}</strong></p>
            @if (o.statut !== 'DISPONIBLE') {
              <p><zr-statut [valeur]="o.statut" /> Ce panier n'est plus réservable.</p>
            } @else if (!auth.utilisateur()) {
              <p>Connectez-vous pour réserver. Vous payez sur place, au retrait.</p>
              <button type="button" class="bouton" (click)="auth.connexion()" [disabled]="!auth.disponible()">Se connecter pour réserver</button>
              <button type="button" class="bouton second" (click)="auth.inscription()" [disabled]="!auth.disponible()">Créer un compte</button>
            } @else if (auth.role() === 'CONSOMMATEUR') {
              <form class="formulaire" (ngSubmit)="reserver(o)">
                <label class="champ"><span>Nombre de paniers</span>
                  <input name="quantite" type="number" min="1" [max]="o.quantiteDisponible" required [(ngModel)]="quantite">
                  <small>{{ o.quantiteDisponible > 1 ? 'Il en reste ' + o.quantiteDisponible : "C'est le dernier" }}</small>
                </label>
                <button class="bouton" [disabled]="envoi() || quantite < 1 || quantite > o.quantiteDisponible">Réserver pour {{ quantite * o.prixReduit | number: '1.3-3' }} DT</button>
              </form>
            } @else {
              <p>Seuls les consommateurs réservent des paniers.</p>
            }
          </aside>
        </article>
      } @else if (absente()) {
        <p class="encart">Cette offre n'existe plus. Regardez les autres paniers du jour.</p>
      } @else { <p class="discret">Chargement…</p> }
    </div>
  `,
  styles: `
    article { display: grid; grid-template-columns: 1.4fr minmax(300px, 1fr); gap: 2.5rem 4rem; align-items: start; }
    aside { --trou: var(--menthe); justify-items: start; gap: 1.1rem; padding: 1.75rem; }
    aside form, aside .bouton { width: 100%; }
    .contenu li { padding: 0.6rem 0; border-top: 1px solid var(--trait); }
    .contenu strong { display: inline-block; min-width: 2rem; color: var(--basilic); }
    @media (max-width: 820px) { article { grid-template-columns: 1fr; } }
  `,
})
export class OffreDetailPage implements OnInit {
  readonly id = input.required<string>();
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  private readonly router = inject(Router);

  readonly offre = signal<Offre | null>(null);
  readonly absente = signal(false);
  readonly articles = signal<{ quantite: number; article: Article }[]>([]);
  readonly envoi = signal(false);
  readonly limite = computed(() => echeance(this.offre()?.dateExpiration ?? ''));
  quantite = 1;

  ngOnInit(): void {
    this.api.offre(+this.id()).subscribe({ next: (o) => { this.offre.set(o); this.lireArticles(o); }, error: () => this.absente.set(true) });
  }

  /** Les noms des produits viennent de MS1, réservé aux utilisateurs connectés. */
  private lireArticles(o: Offre): void {
    if (!this.auth.utilisateur() || !o.panier.lignes.length) return;
    forkJoin(o.panier.lignes.map((l) => this.api.article(l.idProduit).pipe(catchError(() => of(null))))).subscribe((trouves) =>
      this.articles.set(trouves.flatMap((article, i) => (article ? [{ article, quantite: o.panier.lignes[i].quantite }] : []))),
    );
  }

  reserver(o: Offre): void {
    this.envoi.set(true);
    this.api.reserver(o.idOffre, this.quantite).subscribe({
      next: () => { this.messages.succes('Panier réservé. Le commerçant doit maintenant confirmer.'); void this.router.navigateByUrl('/mes-reservations'); },
      error: () => { this.envoi.set(false); this.ngOnInit(); },
    });
  }
}
