import { DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { map } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { CompteurService } from '../coeur/compteur.service';
import { Notification } from '../coeur/modeles';
import { Liste, ListeComponent } from '../partage/composants';

@Component({
  imports: [DatePipe, ListeComponent],
  template: `
    <div class="cadre page etroite">
      <div class="entete"><h1>Notifications</h1>
        @if (compteur.nombre()) { <button type="button" class="bouton second court" (click)="toutLire()">Tout marquer comme lu</button> }
      </div>
      <zr-liste [liste]="liste" vide="Aucune notification. Vous serez prévenu ici des confirmations, retraits et annulations.">
        <ul class="lignes">
          @for (n of liste.elements(); track n._id) {
            <li [class.nouvelle]="!n.lue">
              <div class="pile"><h3>{{ n.titre }}</h3><p>{{ n.message }}</p><p class="discret petit">{{ n.dateCreation | date: 'd MMMM à HH:mm' }}</p></div>
              <div class="rangee">
                @if (!n.lue) { <button type="button" class="lien petit" (click)="lire(n)">Marquer comme lue</button> }
                <button type="button" class="lien petit" (click)="supprimer(n)">Supprimer</button>
              </div>
            </li>
          }
        </ul>
      </zr-liste>
    </div>
  `,
  styles: `.nouvelle h3::before { content: ''; width: 0.65rem; height: 0.65rem; border-radius: 50%; background: var(--zeste); box-shadow: 0 0 0 1.5px var(--basilic); }`,
})
export class NotificationsPage {
  private readonly api = inject(ApiService);
  readonly compteur = inject(CompteurService);
  readonly liste = new Liste<Notification>();

  constructor() { this.charger(); }
  charger(): void { this.liste.charger(this.api.notifications().pipe(map((p) => p.contenu))); this.compteur.actualiser(); }
  lire(n: Notification): void { this.api.marquerLue(n._id).subscribe(() => this.charger()); }
  toutLire(): void { this.api.toutMarquerLu().subscribe(() => this.charger()); }
  supprimer(n: Notification): void { this.api.supprimerNotification(n._id).subscribe(() => this.charger()); }
}
