import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { map } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { AuthService } from '../coeur/auth.service';
import { MessagesService } from '../coeur/messages.service';
import { Commande, Reservation } from '../coeur/modeles';
import { ConfirmationService, Liste, ListeComponent, StatutComponent } from '../partage/composants';

@Component({
  imports: [AsyncPipe, DatePipe, DecimalPipe, RouterLink, ListeComponent, StatutComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Mes réservations</h1><p>Une fois la réservation confirmée, passez commande puis choisissez votre créneau de retrait.</p></div></div>
      <zr-liste [liste]="liste" vide="Vous n'avez encore rien réservé.">
        <ul class="lignes">
          @for (r of liste.elements(); track r.idReservation) {
            <li>
              <div class="pile">
                <h3>{{ (api.resumeOffre(r.idOffre) | async)?.titre ?? 'Panier n° ' + r.idOffre }} <zr-statut [valeur]="r.statut" /></h3>
                <p class="discret">{{ r.quantite }} {{ r.quantite > 1 ? 'paniers' : 'panier' }} pour {{ r.quantite * r.prixUnitaire | number: '1.3-3' }} DT, réservé le {{ r.dateReservation | date: 'd MMMM à HH:mm' }}</p>
                @if (commande(r); as c) {
                  <p>Commande {{ c.numeroCommande }} <zr-statut [valeur]="c.statut" /> @if (c.statut !== 'TERMINEE' && c.statut !== 'ANNULEE') { <span class="discret">à payer sur place</span> }</p>
                }
              </div>
              <div class="rangee">
                @if (r.statut === 'CONFIRMEE') {
                  @if (!commande(r)) { <button type="button" class="bouton court" (click)="commander(r)">Commander</button> }
                  <a class="bouton second court" routerLink="/retraits">Choisir un créneau</a>
                }
                @if (annulable(r)) { <button type="button" class="bouton danger court" (click)="annuler(r)">Annuler</button> }
                <a class="petit" routerLink="/signalements" [queryParams]="{ offre: r.idOffre }">Signaler un problème</a>
              </div>
            </li>
          }
        </ul>
        <a siVide class="bouton" style="justify-self: start" routerLink="/offres">Voir les offres</a>
      </zr-liste>
    </div>
  `,
})
export class MesReservationsPage {
  readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  readonly liste = new Liste<Reservation>();
  readonly commandes = signal<Commande[]>([]);

  constructor() { this.charger(); }

  charger(): void {
    const moi = this.auth.utilisateur()!.id;
    this.liste.charger(this.api.reservations().pipe(map((l) => l.filter((r) => r.idClient === moi).reverse())));
    this.api.commandes().subscribe((c) => this.commandes.set(c));
  }

  commande(r: Reservation): Commande | undefined {
    return this.commandes().find((c) => c.idReservation === r.idReservation && c.statut !== 'ANNULEE');
  }

  annulable(r: Reservation): boolean {
    return (r.statut === 'EN_ATTENTE' || r.statut === 'CONFIRMEE') && this.commande(r)?.statut !== 'TERMINEE';
  }

  commander(r: Reservation): void {
    this.api.commander(r).subscribe(() => { this.messages.succes('Commande passée. Vous paierez au retrait.'); this.charger(); });
  }

  async annuler(r: Reservation): Promise<void> {
    if (!(await this.confirmation.demander('Vos paniers seront remis en vente et le retrait prévu sera annulé.', 'Annuler la réservation'))) return;
    this.api.annulerReservation(r.idReservation, 'Annulée par le client', this.auth.utilisateur()!.nom)
      .subscribe(() => { this.messages.succes('Réservation annulée.'); this.charger(); });
  }
}
