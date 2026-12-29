import { DatePipe, JsonPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map, tap } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { Evenement } from '../../coeur/modeles';
import { Liste, ListeComponent } from '../../partage/composants';

@Component({
  imports: [DatePipe, JsonPipe, FormsModule, ListeComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Historique</h1><p>Les événements échangés entre les microservices, enregistrés par le service de notifications.</p></div>
        <label class="champ"><span>Événement</span><select [(ngModel)]="type" (ngModelChange)="charger(0)"><option value="">Tous</option>@for (t of types; track t) { <option [value]="t">{{ t }}</option> }</select></label>
      </div>
      <zr-liste [liste]="liste" vide="Aucun événement de ce type.">
        <ul class="lignes">
          @for (e of liste.elements(); track e._id) {
            <li><details><summary><strong>{{ e.type }}</strong> <span class="discret">{{ e.dateReception | date: "d MMMM à HH:mm:ss" }}</span></summary><pre>{{ e.donnees | json }}</pre></details></li>
          }
        </ul>
        <div class="rangee pages">
          <button type="button" class="bouton second court" [disabled]="page() === 0" (click)="charger(page() - 1)">Plus récents</button>
          <button type="button" class="bouton second court" [disabled]="(page() + 1) * 25 >= total()" (click)="charger(page() + 1)">Plus anciens</button>
          <span class="discret">{{ total() }} au total</span>
        </div>
      </zr-liste>
    </div>
  `,
  styles: `
    summary { cursor: pointer; } summary strong { margin-right: 0.6rem; } pre { margin: 0.8rem 0 0; padding: 1rem; background: var(--menthe); border-radius: 0.6rem; overflow-x: auto; font-size: 0.9rem; }
    .pages { margin-top: 1.5rem; }
  `,
})
export class HistoriquePage {
  private readonly api = inject(ApiService);
  readonly liste = new Liste<Evenement>();
  readonly page = signal(0);
  readonly total = signal(0);
  readonly types = [
    'ReservationConfirmee', 'ReservationAnnulee', 'DonAttribue', 'AttributionDonAnnulee', 'CollectePlanifiee', 'RemiseConfirmee', 'CollecteNonRecuperee',
    'offre.publiee', 'offre.suspendue', 'offre.epuisee', 'offre.desactivee', 'SignalementSoumis', 'SignalementTraite', 'ActionCorrectiveDemandee',
  ];
  type = '';

  constructor() { this.charger(0); }

  charger(page: number): void {
    this.page.set(page);
    this.liste.charger(this.api.historique(this.type || undefined, page).pipe(tap((p) => this.total.set(p.total)), map((p) => p.contenu)));
  }
}
