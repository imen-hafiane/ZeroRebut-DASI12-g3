import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, forkJoin, map, Observable, of, switchMap } from 'rxjs';
import { KEYCLOAK, Role, ROLES } from './auth.service';

export interface Compte {
  id: string;
  username: string;
  firstName?: string;
  lastName?: string;
  email?: string;
  enabled: boolean;
  createdTimestamp?: number;
  role: Role;
}
interface RoleKeycloak { id: string; name: string }

/** Gestion des comptes par l'API d'administration de Keycloak (droit « manage-users » du compte admin). */
@Injectable({ providedIn: 'root' })
export class ComptesService {
  private readonly http = inject(HttpClient);
  private readonly base = `${KEYCLOAK.url}/admin/realms/${KEYCLOAK.realm}`;

  lister(): Observable<Compte[]> {
    return this.http.get<Omit<Compte, 'role'>[]>(`${this.base}/users`, { params: { max: 200 } }).pipe(
      switchMap((comptes) =>
        comptes.length
          ? forkJoin(comptes.map((c) => this.rolesDirects(c.id).pipe(map((roles) => ({ ...c, role: this.principal(roles) })))))
          : of([]),
      ),
    );
  }

  /** Remplace le rôle du compte. Il s'applique à sa prochaine connexion. */
  changerRole(id: string, role: Role): Observable<unknown> {
    const url = `${this.base}/users/${id}/role-mappings/realm`;
    return forkJoin([this.rolesDirects(id), this.http.get<RoleKeycloak>(`${this.base}/roles/${role}`)]).pipe(
      switchMap(([actuels, nouveau]) => {
        const aRetirer = actuels.filter((r) => ROLES.includes(r.name as Role) && r.name !== role);
        const retrait: Observable<unknown> = aRetirer.length ? this.http.delete(url, { body: aRetirer }) : of(null);
        return retrait.pipe(switchMap(() => this.http.post(url, [nouveau])));
      }),
    );
  }

  activer(compte: Compte, enabled: boolean): Observable<unknown> {
    // Keycloak remplace le profil complet : on relit le compte pour ne rien effacer
    const url = `${this.base}/users/${compte.id}`;
    return this.http.get<object>(url).pipe(switchMap((complet) => this.http.put(url, { ...complet, enabled })));
  }

  private rolesDirects(id: string): Observable<RoleKeycloak[]> {
    return this.http.get<RoleKeycloak[]>(`${this.base}/users/${id}/role-mappings/realm`).pipe(catchError(() => of([])));
  }

  /** Un compte sans rôle direct a celui donné à l'inscription : consommateur. */
  private principal(roles: RoleKeycloak[]): Role {
    return ROLES.find((r) => roles.some((k) => k.name === r)) ?? 'CONSOMMATEUR';
  }
}
