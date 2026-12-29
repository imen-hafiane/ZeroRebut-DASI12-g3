import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { AuthService } from '../coeur/auth.service';
import { echeance } from '../coeur/dates';
import { MessagesService } from '../coeur/messages.service';
import { Don, quantite } from '../coeur/modeles';
import { ConfirmationService, Liste, ListeComponent, StatutComponent } from '../partage/composants';

@Component({
  imports: [RouterLink, ListeComponent, StatutComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Dons</h1><p>Réservez un don, puis choisissez un créneau pour venir le chercher.</p></div></div>
      <section class="section">
        <h2>Vos dons réservés</h2>
        <zr-liste [liste]="miens" vide="Vous n'avez pas encore réservé de don.">
          <ul class="lignes">
            @for (d of miens.elements(); track d.id) {
              <li>
                <div class="pile"><h3>{{ d.titre }} <zr-statut [valeur]="d.statut" /></h3><p class="discret">{{ lieu(d) }}</p></div>
                @if (d.statut === 'RESERVE') {
                  <div class="rangee"><a class="bouton court" routerLink="/retraits">Choisir un créneau</a><button type="button" class="bouton danger court" (click)="annuler(d)">Rendre ce don</button></div>
                }
              </li>
            }
          </ul>
        </zr-liste>
      </section>
      <section class="section">
        <h2>Dons disponibles</h2>
        <zr-liste [liste]="disponibles" vide="Aucun don disponible pour l'instant.">
          <ul class="lignes">
            @for (d of disponibles.elements(); track d.id) {
              <li>
                <div class="pile">
                  <h3>{{ d.titre }}</h3><p>{{ d.description }}</p>
                  <p class="discret">{{ lieu(d) }}@if (d.dateExpiration) {. À prendre avant {{ limite(d.dateExpiration) }}}</p>
                </div>
                <div class="rangee"><button type="button" class="bouton court" (click)="reserver(d)">Réserver ce don</button></div>
              </li>
            }
          </ul>
        </zr-liste>
      </section>
    </div>
  `,
})
export class DonsPage {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  readonly miens = new Liste<Don>();
  readonly disponibles = new Liste<Don>();
  readonly limite = echeance;
  readonly lieu = (d: Don) => [quantite(d.quantite, d.unite), d.donateurNom, d.adresseCollecte].filter(Boolean).join(', ');

  constructor() { this.charger(); }

  charger(): void {
    this.miens.charger(this.api.donsDuBeneficiaire(this.auth.utilisateur()!.id));
    this.disponibles.charger(this.api.donsDisponibles().pipe(map((l) => l.filter((d) => !d.dateExpiration || new Date(d.dateExpiration) > new Date()))));
  }

  reserver(d: Don): void {
    this.api.reserverDon(d.id, this.auth.utilisateur()!.nom).subscribe(() => { this.messages.succes('Don réservé. Choisissez maintenant un créneau.'); this.charger(); });
  }

  async annuler(d: Don): Promise<void> {
    if (!(await this.confirmation.demander('Le don redeviendra disponible pour les autres associations.', 'Rendre ce don'))) return;
    this.api.annulerDon(d.id).subscribe(() => { this.messages.succes('Don rendu.'); this.charger(); });
  }
}
