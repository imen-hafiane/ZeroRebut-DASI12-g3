import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { AuthService } from '../../coeur/auth.service';
import { dansHeures, echeance, pourChamp } from '../../coeur/dates';
import { MessagesService } from '../../coeur/messages.service';
import { Collecte, Creneau } from '../../coeur/modeles';
import { FenetreComponent, Liste, ListeComponent, StatutComponent } from '../../partage/composants';

@Component({
  imports: [FormsModule, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Retraits</h1><p>Ouvrez des créneaux, puis validez le code que présente la personne.</p></div><button type="button" class="bouton" (click)="ouvrir()">Ouvrir un créneau</button></div>
      <section class="section">
        <h2>Créneaux à venir</h2>
        <zr-liste [liste]="creneaux" vide="Aucun créneau ouvert : personne ne peut venir retirer sa commande.">
          <ul class="creneaux">@for (c of creneaux.elements(); track c.idCreneau) { <li><strong>{{ quand(c.dateDebut) }}</strong><span>jusqu'à {{ heure(c.dateFin) }}</span><span class="discret">{{ c.placesReservees }} sur {{ c.capaciteMax }} places prises</span></li> }</ul>
        </zr-liste>
      </section>
      <section class="section">
        <h2>Retraits prévus et passés</h2>
        <zr-liste [liste]="collectes" vide="Aucun retrait pour l'instant.">
          <ul class="lignes">
            @for (c of collectes.elements(); track c.idCollecte) {
              <li>
                <div class="pile"><h3>{{ c.type === 'DON' ? 'Don n° ' + c.idAttributionDon : 'Réservation n° ' + c.idReservation }} <zr-statut [valeur]="c.statut" /></h3>@if (c.dateDebut) { <p class="discret">{{ quand(c.dateDebut) }}</p> }</div>
                @if (c.statut === 'EN_ATTENTE_RETRAIT') { <div class="rangee"><button type="button" class="bouton court" (click)="code = ''; aValider.set(c)">Valider le retrait</button></div> }
              </li>
            }
          </ul>
        </zr-liste>
      </section>
    </div>
    <zr-fenetre titre="Ouvrir un créneau" [ouverte]="ouverte()" (fermee)="ouverte.set(false)">
      <form class="formulaire" #f="ngForm" (ngSubmit)="creer()">
        <div class="colonnes">
          <label class="champ"><span>Début</span><input name="debut" type="datetime-local" required [(ngModel)]="nouveau.debut"></label>
          <label class="champ"><span>Fin</span><input name="fin" type="datetime-local" required [(ngModel)]="nouveau.fin"></label>
          <label class="champ"><span>Nombre de personnes</span><input name="places" type="number" min="1" step="1" required [(ngModel)]="nouveau.places"></label>
        </div>
        <footer><button class="bouton" [disabled]="f.invalid || nouveau.fin <= nouveau.debut">Ouvrir ce créneau</button></footer>
      </form>
    </zr-fenetre>
    <zr-fenetre titre="Valider le retrait" [ouverte]="!!aValider()" (fermee)="aValider.set(null)">
      <form class="formulaire" (ngSubmit)="valider()">
        <label class="champ"><span>Code de retrait</span><input name="code" required autocomplete="off" [(ngModel)]="code"><small>Lisez le QR code avec une douchette, ou recopiez le code affiché dessous. Il ne marche que pendant le créneau.</small></label>
        <footer><button class="bouton" [disabled]="!code.trim()">Valider le retrait</button></footer>
      </form>
    </zr-fenetre>
  `,
  styles: `
    .creneaux { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 1rem; }
    .creneaux li { display: grid; padding-left: 1rem; border-left: 4px solid var(--feuille); }
  `,
})
export class RetraitsCommercePage {
  private readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  private readonly moi = inject(AuthService).utilisateur()!;
  readonly creneaux = new Liste<Creneau>();
  readonly collectes = new Liste<Collecte>();
  readonly ouverte = signal(false);
  readonly aValider = signal<Collecte | null>(null);
  readonly quand = echeance;
  nouveau = { debut: '', fin: '', places: 5 };
  code = '';

  constructor() { this.charger(); }

  charger(): void {
    this.creneaux.charger(this.api.creneaux(this.moi.id));
    this.collectes.charger(this.api.collectes().pipe(map((l) => l.filter((c) => c.idCommercant === this.moi.id))));
  }

  heure = (d: string) => new Date(d).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });

  ouvrir(): void {
    this.nouveau = { debut: pourChamp(new Date()), fin: pourChamp(dansHeures(3)), places: 5 };
    this.ouverte.set(true);
  }

  creer(): void {
    const { debut, fin, places } = this.nouveau;
    this.api.ouvrirCreneau({ dateDebut: new Date(debut).toISOString(), dateFin: new Date(fin).toISOString(), capaciteMax: places }).subscribe(() => {
      this.ouverte.set(false); this.messages.succes('Créneau ouvert.'); this.charger();
    });
  }

  valider(): void {
    this.api.validerRetrait(this.aValider()!.idCollecte, this.code.trim(), this.moi.id).subscribe(() => {
      this.aValider.set(null); this.messages.succes('Retrait validé.'); this.charger();
    });
  }
}
