import { AsyncPipe, DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { map } from 'rxjs';
import { ApiService } from '../../coeur/api.service';
import { MessagesService } from '../../coeur/messages.service';
import { libelle, Signalement, Traitement } from '../../coeur/modeles';
import { FenetreComponent, Liste, ListeComponent, StatutComponent } from '../../partage/composants';

@Component({
  imports: [AsyncPipe, DatePipe, FormsModule, ListeComponent, StatutComponent, FenetreComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Signalements</h1><p>Acceptez un signalement pour pouvoir suspendre l'offre ou bloquer le lot.</p></div>
        <label class="champ"><span>Afficher</span><select [(ngModel)]="statut" (ngModelChange)="charger()"><option value="">Tous</option><option value="SOUMIS">À examiner</option><option value="RESOLU">Acceptés</option><option value="REJETE">Rejetés</option></select></label>
      </div>
      <zr-liste [liste]="liste" vide="Aucun signalement dans cette liste.">
        <ul class="lignes">
          @for (s of liste.elements(); track s.idSignalement) {
            <li>
              <div class="pile"><h3>{{ libelle(s.type) }} <zr-statut [valeur]="s.statut" /> @if (s.priorite === 'ELEVEE' || s.priorite === 'CRITIQUE') { <zr-statut [valeur]="s.priorite" /> }</h3>
                <p class="discret">@if (s.idOffre) { {{ (api.resumeOffre(s.idOffre) | async)?.titre ?? 'Offre n° ' + s.idOffre }}, } le {{ s.dateSignalement | date: 'd MMMM à HH:mm' }}</p></div>
              <div class="rangee"><button type="button" class="bouton second court" (click)="ouvrir(s.idSignalement)">Ouvrir</button></div>
            </li>
          }
        </ul>
      </zr-liste>
    </div>
    <zr-fenetre [titre]="dossier() ? 'Signalement n° ' + dossier()!.idSignalement : ''" [ouverte]="!!dossier()" (fermee)="dossier.set(null)">
      @if (dossier(); as d) {
        <p><zr-statut [valeur]="d.statut" /> {{ libelle(d.type) }}</p>
        <blockquote>{{ d.description }}</blockquote>
        @if (d.statut === 'SOUMIS' || d.statut === 'EN_COURS') {
          <label class="champ"><span>Commentaire (facultatif)</span><textarea maxlength="1000" [(ngModel)]="commentaire"></textarea></label>
          <footer><button type="button" class="bouton danger" (click)="decider(d, 'REJETE')">Rejeter</button><button type="button" class="bouton" (click)="decider(d, 'ACCEPTE')">Accepter</button></footer>
        }
        @for (t of d.traitements; track t.idTraitement) {
          @if (t.commentaire) { <p>{{ t.commentaire }}</p> }
          @for (a of t.actions; track a.idAction) { <p><zr-statut [valeur]="a.statut" /> {{ libelle(a.typeAction) }}</p> }
          @if (t.decision === 'ACCEPTE') {
            <div class="rangee">
              @if (d.idOffre && !faite(t, 'SUSPENDRE_OFFRE')) { <button type="button" class="bouton" (click)="agir(d, t, 'SUSPENDRE_OFFRE', d.idOffre)">Suspendre l'offre</button> }
              @if (d.idProduit && !faite(t, 'BLOQUER_LOT')) { <button type="button" class="bouton" (click)="agir(d, t, 'BLOQUER_LOT', d.idProduit)">Bloquer le lot</button> }
            </div>
          }
        }
      }
    </zr-fenetre>
  `,
  styles: `blockquote { margin: 0; padding: 0.9rem 1.2rem; background: var(--menthe); border-radius: 0.6rem; overflow-wrap: anywhere; }`,
})
export class SignalementsAdminPage {
  readonly api = inject(ApiService);
  private readonly messages = inject(MessagesService);
  readonly liste = new Liste<Signalement>();
  readonly dossier = signal<Signalement | null>(null);
  readonly libelle = libelle;
  statut = '';
  commentaire = '';

  constructor() { this.charger(); }
  charger(): void { this.liste.charger(this.api.signalements(this.statut).pipe(map((p) => [...p.content].sort((a, b) => b.idSignalement - a.idSignalement)))); }
  ouvrir(id: number): void { this.commentaire = ''; this.api.signalement(id).subscribe((s) => this.dossier.set(s)); }

  decider(d: Signalement, decision: string): void {
    this.api.traiter(d.idSignalement, decision, this.commentaire.trim()).subscribe(() => {
      this.messages.succes(decision === 'ACCEPTE' ? 'Signalement accepté.' : 'Signalement rejeté.'); this.ouvrir(d.idSignalement); this.charger();
    });
  }

  faite = (t: Traitement, type: string) => t.actions.some((a) => a.typeAction === type && a.statut === 'EXECUTEE');

  agir(d: Signalement, t: Traitement, type: string, cible: number): void {
    this.api.agir(t.idTraitement, type, cible, `Signalement n° ${d.idSignalement}`).subscribe((a) => {
      // Le backend enregistre la demande même si l'autre microservice a refusé
      if (a.statut === 'EXECUTEE') this.messages.succes(type === 'BLOQUER_LOT' ? 'Lot bloqué.' : 'Offre suspendue.');
      else this.messages.erreur("L'action a échoué : l'offre n'est peut-être plus en vente.");
      this.ouvrir(d.idSignalement);
    });
  }
}
