import { Component, inject, OnDestroy, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map } from 'rxjs';
import { ApiService } from '../coeur/api.service';
import { AuthService } from '../coeur/auth.service';
import { echeance } from '../coeur/dates';
import { MessagesService } from '../coeur/messages.service';
import { Collecte, Creneau } from '../coeur/modeles';
import { ConfirmationService, FenetreComponent, Liste, ListeComponent, StatutComponent } from '../partage/composants';

@Component({
  imports: [FormsModule, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Retraits</h1><p>Choisissez un créneau du commerçant, puis montrez votre code sur place.</p></div></div>
      <zr-liste [liste]="liste" vide="Aucun retrait pour l'instant. Il apparaît ici dès qu'une réservation ou un don est confirmé.">
        <ul class="lignes">
          @for (c of liste.elements(); track c.idCollecte) {
            <li>
              <div class="pile">
                <h3>{{ c.type === 'DON' ? 'Don n° ' + c.idAttributionDon : 'Réservation n° ' + c.idReservation }} <zr-statut [valeur]="c.statut" /></h3>
                @if (c.dateDebut && c.dateFin) { <p class="discret">Retrait {{ quand(c.dateDebut) }}, jusqu'à {{ heure(c.dateFin) }}</p> }
              </div>
              <div class="rangee">
                @if (c.statut === 'A_PLANIFIER') { <button type="button" class="bouton court" (click)="choisir(c)">Choisir un créneau</button> }
                @if (c.statut === 'PLANIFIEE' || c.statut === 'EN_ATTENTE_RETRAIT') { <button type="button" class="bouton court" (click)="montrer(c)">Afficher mon code</button> }
                @if (['A_PLANIFIER', 'PLANIFIEE', 'EN_ATTENTE_RETRAIT'].includes(c.statut)) { <button type="button" class="bouton danger court" (click)="annuler(c)">Annuler le retrait</button> }
              </div>
            </li>
          }
        </ul>
      </zr-liste>
    </div>

    <zr-fenetre titre="Choisir un créneau" [ouverte]="!!aPlanifier()" (fermee)="aPlanifier.set(null)">
      @if (creneaux().length) {
        <form class="formulaire" (ngSubmit)="planifier()">
          @for (cr of creneaux(); track cr.idCreneau) {
            <label class="case"><input type="radio" name="creneau" [value]="cr.idCreneau" [(ngModel)]="idCreneau" [disabled]="cr.placesReservees >= cr.capaciteMax">
              <span>{{ quand(cr.dateDebut) }}, jusqu'à {{ heure(cr.dateFin) }}
                <span class="discret">{{ cr.placesReservees >= cr.capaciteMax ? 'complet' : cr.capaciteMax - cr.placesReservees + ' places' }}</span></span></label>
          }
          <footer><button class="bouton" [disabled]="!idCreneau">Réserver ce créneau</button></footer>
        </form>
      } @else { <p>Ce commerçant n'a pas encore ouvert de créneau. Revenez un peu plus tard.</p> }
    </zr-fenetre>

    <zr-fenetre titre="Votre code de retrait" [ouverte]="!!code()" (fermee)="code.set(null)">
      <div class="code">
        <img [src]="image()" alt="QR code de retrait" width="260" height="260">
        <p>Montrez ce QR code au commerçant pendant le créneau. S'il ne peut pas le lire, donnez-lui ce code :</p>
        <code>{{ code() }}</code>
        <button type="button" class="bouton second court" (click)="copier()">Copier le code</button>
      </div>
    </zr-fenetre>
  `,
  styles: `
    input[type='radio'] { width: 1.2rem; min-height: 1.2rem; accent-color: var(--basilic); }
    .code { display: grid; gap: 1rem; justify-items: center; text-align: center; }
    code { padding: 0.7rem 1rem; border-radius: 0.5rem; background: var(--menthe); font-size: 1rem; overflow-wrap: anywhere; }
  `,
})
export class RetraitsPage implements OnDestroy {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  readonly liste = new Liste<Collecte>();
  readonly aPlanifier = signal<Collecte | null>(null);
  readonly creneaux = signal<Creneau[]>([]);
  readonly code = signal<string | null>(null);
  readonly image = signal('');
  readonly quand = echeance;
  idCreneau: number | null = null;

  constructor() { this.charger(); }
  ngOnDestroy(): void { URL.revokeObjectURL(this.image()); }

  charger(): void {
    const moi = this.auth.utilisateur()!.id;
    this.liste.charger(this.api.collectes().pipe(map((l) => l.filter((c) => c.idBeneficiaire === moi))));
  }

  heure = (d: string) => new Date(d).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });

  choisir(c: Collecte): void {
    this.idCreneau = null;
    this.api.creneaux(c.idCommercant).subscribe((l) => { this.creneaux.set(l); this.aPlanifier.set(c); });
  }

  planifier(): void {
    this.api.planifier(this.aPlanifier()!, this.idCreneau!).subscribe(() => {
      this.aPlanifier.set(null); this.messages.succes('Créneau réservé.'); this.charger();
    });
  }

  montrer(c: Collecte): void {
    this.api.codeRetrait(c.idCollecte).subscribe((code) =>
      this.api.imageRetrait(c.idCollecte).subscribe((image) => {
        URL.revokeObjectURL(this.image());
        this.image.set(URL.createObjectURL(image)); this.code.set(code); this.charger();
      }),
    );
  }

  copier(): void {
    void navigator.clipboard.writeText(this.code()!).then(() => this.messages.succes('Code copié.'));
  }

  async annuler(c: Collecte): Promise<void> {
    if (!(await this.confirmation.demander('Vous ne pourrez plus venir chercher cette commande ou ce don.', 'Annuler le retrait'))) return;
    this.api.annulerCollecte(c.idCollecte).subscribe(() => { this.messages.succes('Retrait annulé.'); this.charger(); });
  }
}
