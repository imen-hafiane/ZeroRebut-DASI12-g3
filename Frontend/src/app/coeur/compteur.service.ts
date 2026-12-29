import { inject, Injectable, signal } from '@angular/core';
import { ApiService } from './api.service';

/** Nombre de notifications non lues, affiché dans le menu. */
@Injectable({ providedIn: 'root' })
export class CompteurService {
  private readonly api = inject(ApiService);
  readonly nombre = signal(0);

  actualiser(): void {
    this.api.nombreNonLues().subscribe({ next: (n) => this.nombre.set(n), error: () => undefined });
  }
}
