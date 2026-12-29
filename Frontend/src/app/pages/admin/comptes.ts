import { DatePipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService, NOMS_ROLES, Role, ROLES } from '../../coeur/auth.service';
import { Compte, ComptesService } from '../../coeur/comptes.service';
import { MessagesService } from '../../coeur/messages.service';
import { ConfirmationService, Liste, ListeComponent } from '../../partage/composants';

@Component({
  imports: [DatePipe, FormsModule, ListeComponent],
  template: `
    <div class="cadre page">
      <div class="entete"><div><h1>Comptes</h1><p>Une inscription crée un compte consommateur. Donnez ici le rôle commerçant ou association ; il s'applique à la prochaine connexion.</p></div>
        <label class="champ"><span>Rechercher</span><input type="search" placeholder="Nom ou e-mail" [ngModel]="recherche()" (ngModelChange)="recherche.set($event)"></label>
      </div>
      <zr-liste [liste]="liste" vide="Aucun compte.">
        <div class="defile">
          <table>
            <thead><tr><th>Personne</th><th>E-mail</th><th>Inscription</th><th>Rôle</th><th></th></tr></thead>
            <tbody>
              @for (c of visibles(); track c.id) {
                <tr [class.inactif]="!c.enabled">
                  <td><strong>{{ nom(c) }}</strong><br><span class="discret petit">{{ c.username }}</span></td>
                  <td>{{ c.email }}</td>
                  <td>{{ c.createdTimestamp | date: 'd MMM y' }}</td>
                  <td>
                    <select [ngModel]="c.role" (ngModelChange)="changerRole(c, $event)" [disabled]="c.id === moi" [attr.aria-label]="'Rôle de ' + nom(c)">
                      @for (r of roles; track r) { <option [value]="r">{{ noms[r] }}</option> }
                    </select>
                  </td>
                  <td><div class="rangee">
                    @if (c.id === moi) { <span class="discret">Votre compte</span> }
                    @else if (c.enabled) { <button type="button" class="bouton danger court" (click)="activer(c, false)">Désactiver</button> }
                    @else { <button type="button" class="bouton second court" (click)="activer(c, true)">Réactiver</button> }
                  </div></td>
                </tr>
              } @empty { <tr><td colspan="5">Personne ne correspond à cette recherche.</td></tr> }
            </tbody>
          </table>
        </div>
      </zr-liste>
    </div>
  `,
  styles: `
    select { min-width: 10.5rem; }
    .inactif strong { text-decoration: line-through; }
  `,
})
export class ComptesPage {
  private readonly comptes = inject(ComptesService);
  private readonly messages = inject(MessagesService);
  private readonly confirmation = inject(ConfirmationService);
  readonly moi = inject(AuthService).utilisateur()!.id;
  readonly liste = new Liste<Compte>();
  readonly recherche = signal('');
  readonly roles = ROLES;
  readonly noms = NOMS_ROLES;
  readonly visibles = computed(() => {
    const texte = this.recherche().trim().toLowerCase();
    return this.liste.elements().filter((c) => `${this.nom(c)} ${c.username} ${c.email ?? ''}`.toLowerCase().includes(texte));
  });

  constructor() { this.charger(); }
  charger(): void { this.liste.charger(this.comptes.lister()); }
  nom(c: Compte): string { return [c.firstName, c.lastName].filter(Boolean).join(' ') || c.username; }

  changerRole(c: Compte, role: Role): void {
    this.comptes.changerRole(c.id, role).subscribe({
      next: () => { this.messages.succes(`${this.nom(c)} est maintenant ${NOMS_ROLES[role].toLowerCase()}.`); this.charger(); },
      error: () => this.charger(),
    });
  }

  async activer(c: Compte, actif: boolean): Promise<void> {
    if (!actif && !(await this.confirmation.demander(`${this.nom(c)} ne pourra plus se connecter. Vous pourrez réactiver le compte.`, 'Désactiver le compte'))) return;
    this.comptes.activer(c, actif).subscribe(() => { this.messages.succes(actif ? 'Compte réactivé.' : 'Compte désactivé.'); this.charger(); });
  }
}
