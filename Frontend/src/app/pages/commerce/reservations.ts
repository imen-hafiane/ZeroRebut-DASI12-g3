import { AsyncPipe, DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { map } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { AuthService } from '../../coeur/auth.service';
import { MessagesService } from '../../coeur/messages.service';
import { Commande, Reservation } from '../../coeur/modeles';
import { ConfirmationService, FenetreComponent, Liste, ListeComponent, StatutComponent } from '../../partage/composants';

@Component({
  imports: [AsyncPipe, DatePipe, DecimalPipe, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Réservations reçues</h1><p>Confirmez la réservation, acceptez la commande du client, puis encaissez au retrait.</p></div></div>
      <zr-liste [liste]="liste" vide="Aucune réservation pour l'instant.">
        <ul class="lignes">
          @for (r of liste.elements(); track r.idReservation) {
            <li>
              <div class="pile">
                <h3>n° {{ r.idReservation }}, {{ (api.resumeOffre(r.idOffre) | async)?.titre ?? 'panier n° ' + r.idOffre }} <zr-statut [valeur]="r.statut" /></h3>
                <p class="discret">{{ r.quantite }} {{ r.quantite > 1 ? 'paniers' : 'panier' }}, {{ r.quantite * r.prixUnitaire | number: '1.3-3' }} DT, le {{ r.dateReservation | date: 'd MMMM à HH:mm' }}</p>
                @if (commande(r); as c) { <p>Commande {{ c.numeroCommande }} <zr-statut [valeur]="c.statut" /></p> }
              </div>
              <div class="rangee">
                @if (r.statut === 'EN_ATTENTE') { <button type="button" class="bouton court" (click)="confirmer(r)">Confirmer</button> }
                @if (commande(r); as c) {
                  @if (c.statut === 'EN_ATTENTE' && r.statut === 'CONFIRMEE') { <button type="button" class="bouton court" (click)="accepter(c)">Accepter la commande</button> }
                  @if (c.statut === 'CONFIRMEE' && r.statut === 'CONFIRMEE') { <button type="button" class="bouton court" (click)="aEncaisser.set(c)">Encaisser</button> }
                }
                @if ((r.statut === 'EN_ATTENTE' || r.statut === 'CONFIRMEE') && commande(r)?.statut !== 'TERMINEE') { <button type="button" class="bouton danger court" (click)="refuser(r)">{{ r.statut === 'EN_ATTENTE' ? 'Refuser' : 'Annuler' }}</button> }
              </div>
            </li>
          }
        </ul>
      </zr-liste>
    </div>
    <zr-fenetre titre="Encaisser" [ouverte]="!!aEncaisser()" (fermee)="aEncaisser.set(null)">
      <p>Le client doit <strong>{{ aEncaisser()?.montantTotal | number: '1.3-3' }} DT</strong>. Comment paie-t-il ?</p>
      <footer><button type="button" class="bouton second" (click)="encaisser('CARTE_SUR_PLACE')">Carte</button><button type="button" class="bouton" (click)="encaisser('ESPECES')">Espèces</button></footer>
    </zr-fenetre>
  `,
})
export class ReservationsRecuesPage {
  readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  private readonly moi = inject(AuthService).utilisateur()!;
  readonly liste = new Liste<Reservation>();
  readonly commandes = signal<Commande[]>([]);
  readonly aEncaisser = signal<Commande | null>(null);

  constructor() { this.charger(); }

  charger(): void {
    this.liste.charger(this.api.reservations().pipe(map((l) => l.filter((r) => r.idCommercant === this.moi.id).reverse())));
    this.api.commandes().subscribe((c) => this.commandes.set(c));
  }

  commande = (r: Reservation) => this.commandes().find((c) => c.idReservation === r.idReservation && c.statut !== 'ANNULEE');

  confirmer(r: Reservation): void { this.api.confirmerReservation(r.idReservation).subscribe(() => this.fini('Réservation confirmée. Le client est prévenu.')); }
  accepter(c: Commande): void { this.api.changerCommande(c.idCommande, 'confirmer').subscribe(() => this.fini('Commande acceptée.')); }
  encaisser(mode: string): void { this.api.encaisser(this.aEncaisser()!, mode).subscribe(() => { this.aEncaisser.set(null); this.fini('Paiement enregistré.'); }); }

  async refuser(r: Reservation): Promise<void> {
    if (!(await this.confirmation.demander('Le client sera prévenu et les paniers seront remis en vente.', 'Annuler la réservation'))) return;
    this.api.annulerReservation(r.idReservation, 'Annulée par le commerçant', this.moi.nom).subscribe(() => this.fini('Réservation annulée.'));
  }

  private fini(texte: string): void { this.messages.succes(texte); this.charger(); }
}
