import { Injectable, signal } from '@angular/core';

export interface Message {
  id: number;
  texte: string;
  erreur: boolean;
}

/** Messages courts affichés en bas de l'écran. */
@Injectable({ providedIn: 'root' })
export class MessagesService {
  readonly liste = signal<Message[]>([]);
  private suivant = 1;

  succes(texte: string): void {
    this.ajouter(texte, false);
  }

  erreur(texte: string): void {
    if (!this.liste().some((m) => m.texte === texte)) {
      this.ajouter(texte, true);
    }
  }

  fermer(id: number): void {
    this.liste.update((l) => l.filter((m) => m.id !== id));
  }

  private ajouter(texte: string, erreur: boolean): void {
    const id = this.suivant++;
    this.liste.update((l) => [...l, { id, texte, erreur }]);
    setTimeout(() => this.fermer(id), erreur ? 8000 : 4000);
  }
}
