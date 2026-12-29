import { DecimalPipe } from '@angular/common';
import {
  Component, computed, ElementRef, inject, Injectable, input, output, signal, viewChild, effect,
} from '@angular/core';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';
import { echeance } from '../coeur/dates';
import { libelle, Offre } from '../coeur/modeles';

/** Une liste venue du backend, avec son état : chargement, prête ou en erreur. */
export class Liste<T> {
  readonly elements = signal<T[]>([]);
  readonly etat = signal<'chargement' | 'prete' | 'erreur'>('chargement');

  charger(source: Observable<T[]>): void {
    source.subscribe({
      next: (elements) => { this.elements.set(elements); this.etat.set('prete'); },
      error: () => this.etat.set('erreur'),
    });
  }
}

/** Affiche le contenu d'une liste, ou un message si elle charge, échoue ou est vide. */
@Component({
  selector: 'zr-liste',
  template: `
    @switch (liste().etat()) {
      @case ('chargement') { <p class="discret" role="status">Chargement…</p> }
      @case ('erreur') { <p class="encart">Impossible d'afficher cette liste. Rechargez la page dans un instant.</p> }
      @default {
        @if (liste().elements().length) { <ng-content /> }
        @else { <div class="encart"><p>{{ vide() }}</p><ng-content select="[siVide]" /></div> }
      }
    }
  `,
})
export class ListeComponent {
  readonly liste = input.required<Liste<unknown>>();
  readonly vide = input('Rien à afficher.');
}

const BON = ['DISPONIBLE', 'CONFIRMEE', 'TERMINEE', 'RECUPEREE', 'RESOLU', 'COLLECTE', 'DISTRIBUE', 'EXECUTEE', 'EN_ATTENTE_RETRAIT', 'PLANIFIEE'];
const ALERTE = ['PROCHE_PEREMPTION', 'EN_ATTENTE', 'A_PLANIFIER', 'SUSPENDUE', 'SOUMIS', 'EN_COURS', 'RESERVE', 'ELEVEE'];
const MAUVAIS = ['PERIME', 'BLOQUE', 'REJETE', 'NON_RECUPEREE', 'ECHOUEE', 'EPUISEE', 'CRITIQUE'];

@Component({
  selector: 'zr-statut',
  template: `<span class="badge" [class.bon]="bon()" [class.alerte]="alerte()" [class.mauvais]="mauvais()">{{ texte() }}</span>`,
})
export class StatutComponent {
  readonly valeur = input.required<string>();
  readonly texte = computed(() => libelle(this.valeur()));
  readonly bon = computed(() => BON.includes(this.valeur()));
  readonly alerte = computed(() => ALERTE.includes(this.valeur()));
  readonly mauvais = computed(() => MAUVAIS.includes(this.valeur()));
}

@Component({
  selector: 'zr-etiquette',
  imports: [DecimalPipe],
  template: `
    <span class="etiquette" [class.grande]="grande()">
      <strong>{{ offre().prixReduit | number: '1.3-3' }}</strong>
      <span><span>DT</span><span><span class="cache">au lieu de </span><s>{{ offre().prixInitial | number: '1.3-3' }}</s></span></span>
    </span>
  `,
})
export class EtiquetteComponent {
  readonly offre = input.required<Offre>();
  readonly grande = input(false);
}

@Component({
  selector: 'zr-panier',
  imports: [RouterLink, EtiquetteComponent],
  template: `
    <a class="panier" [routerLink]="['/offres', offre().idOffre]">
      <span class="categorie">{{ offre().panier.categorie.nom }}</span>
      <h3>{{ offre().titre }}</h3>
      <zr-etiquette [offre]="offre()" />
      <span class="bas">
        <span>À retirer avant {{ limite() }}</span>
        <strong>{{ offre().quantiteDisponible > 1 ? offre().quantiteDisponible + ' paniers' : 'Dernier panier' }}</strong>
      </span>
    </a>
  `,
  styles: `
    .panier { display: grid; grid-template-rows: auto 1fr auto auto; gap: 0.7rem; height: 100%; padding: 1.25rem 0 0; border-radius: 0.9rem; background: var(--menthe); color: inherit; text-decoration: none; overflow: hidden; --trou: var(--menthe); }
    .panier:hover h3 { text-decoration: underline; text-decoration-thickness: 2px; }
    .categorie, h3 { padding-inline: 1.25rem; }
    .categorie { color: var(--basilic); font-weight: 600; font-size: 0.93rem; }
    h3 { font-size: 1.35rem; }
    zr-etiquette { justify-self: end; }
    .bas { display: flex; justify-content: space-between; gap: 1rem; padding: 0.8rem 1.25rem; background: var(--basilic); color: var(--blanc); font-size: 0.93rem; }
    .bas strong { white-space: nowrap; }
  `,
})
export class PanierComponent {
  readonly offre = input.required<Offre>();
  readonly limite = computed(() => echeance(this.offre().dateExpiration));
}

/** Fenêtre avec un formulaire. S'ouvre quand [ouverte] devient vrai. */
@Component({
  selector: 'zr-fenetre',
  template: `
    <dialog #boite (close)="fermee.emit()" (cancel)="fermee.emit()">
      @if (ouverte()) {
        <div class="fenetre">
          <header>
            <h2>{{ titre() }}</h2>
            <button type="button" class="lien" (click)="fermee.emit()">Fermer</button>
          </header>
          <ng-content />
        </div>
      }
    </dialog>
  `,
})
export class FenetreComponent {
  readonly titre = input.required<string>();
  readonly ouverte = input(false);
  readonly fermee = output<void>();
  private readonly boite = viewChild.required<ElementRef<HTMLDialogElement>>('boite');

  constructor() {
    effect(() => {
      const element = this.boite().nativeElement;
      if (this.ouverte() && !element.open) element.showModal();
      if (!this.ouverte() && element.open) element.close();
    });
  }
}

interface Question { texte: string; action: string; repondre: (oui: boolean) => void }

/** Demande une confirmation avant une action irréversible. */
@Injectable({ providedIn: 'root' })
export class ConfirmationService {
  readonly question = signal<Question | null>(null);

  demander(texte: string, action: string): Promise<boolean> {
    return new Promise((resolve) => {
      this.question.set({ texte, action, repondre: (oui) => { this.question.set(null); resolve(oui); } });
    });
  }
}

@Component({
  selector: 'zr-confirmation',
  imports: [FenetreComponent],
  template: `
    <zr-fenetre [titre]="service.question()?.action ?? ''" [ouverte]="!!service.question()" (fermee)="service.question()?.repondre(false)">
      <p>{{ service.question()?.texte }}</p>
      <footer class="rangee" style="justify-content: flex-end">
        <button type="button" class="bouton second" (click)="service.question()?.repondre(false)">Ne rien changer</button>
        <button type="button" class="bouton danger" (click)="service.question()?.repondre(true)">{{ service.question()?.action }}</button>
      </footer>
    </zr-fenetre>
  `,
})
export class ConfirmationComponent {
  readonly service = inject(ConfirmationService);
}
