import { HttpClient, HttpContext, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { catchError, map, Observable, of, shareReplay } from 'rxjs';
import { SANS_MESSAGE } from './intercepteurs';
import {
  Article, Categorie, Collecte, Commande, Creneau, Don, Evenement, Notification, Offre, Page, PageNotifications,
  Reservation, Signalement, Traitement, ActionCorrective,
} from './modeles';

type Filtres = Record<string, string | number | boolean | undefined | null>;

const params = (filtres: Filtres): HttpParams =>
  new HttpParams({
    fromObject: Object.fromEntries(Object.entries(filtres).filter(([, v]) => v !== undefined && v !== null && v !== '')) as Record<string, string>,
  });

const SILENCE = { context: new HttpContext().set(SANS_MESSAGE, true) };

/** Tous les appels au backend, regroupés par microservice. Ils passent par la gateway. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly offresLues = new Map<number, Observable<Offre | null>>();

  // MS1 Stocks
  stock = (commercant: string) => this.http.get<Article[]>(`/api/v1/stocks/commercant/${commercant}`);
  article = (id: number) => this.http.get<Article>(`/api/v1/stocks/${id}`, SILENCE);
  creerArticle = (a: Partial<Article>) => this.http.post<Article>('/api/v1/stocks', a);
  modifierArticle = (id: number, a: Partial<Article>) => this.http.put<Article>(`/api/v1/stocks/${id}`, a);
  supprimerArticle = (id: number) => this.http.delete<void>(`/api/v1/stocks/${id}`);
  jeterArticle = (id: number, motif: string) => this.http.post<Article>(`/api/v1/stocks/${id}/rebuter`, null, { params: params({ motif }) });

  // MS2 Offres
  offres = (filtres: Filtres) => this.http.get<Page<Offre>>('/api/offres', { params: params({ size: 60, ...filtres }) });
  offre = (id: number) => this.http.get<Offre>(`/api/offres/${id}`);
  creerOffre = (o: unknown) => this.http.post<Offre>('/api/offres', o);
  changerOffre = (id: number, action: 'publier' | 'suspendre' | 'desactiver') => this.http.put<Offre>(`/api/offres/${id}/${action}`, null);
  supprimerOffre = (id: number) => this.http.delete<void>(`/api/offres/${id}`);
  categories = () => this.http.get<Categorie[]>('/api/categories');
  creerCategorie = (nom: string) => this.http.post<Categorie>('/api/categories', { nom });

  /** Titre d'une offre pour les listes de réservations : lu une seule fois, null si elle a été supprimée. */
  resumeOffre(id: number): Observable<Offre | null> {
    let lue = this.offresLues.get(id);
    if (!lue) {
      lue = this.http.get<Offre | null>(`/api/offres/${id}`, SILENCE).pipe(catchError(() => of(null)), shareReplay(1));
      this.offresLues.set(id, lue);
    }
    return lue;
  }

  // MS3 Réservations et commandes
  reservations = () => this.http.get<Reservation[]>('/api/reservations');
  reserver = (idOffre: number, quantite: number) => this.http.post<Reservation>('/api/reservations', { idOffre, quantite });
  confirmerReservation = (id: number) => this.http.put<Reservation>(`/api/reservations/${id}/confirmer`, null);
  annulerReservation = (id: number, motif: string, annulePar: string) =>
    this.http.put(`/api/reservations/${id}/annuler`, { motif, annulePar });
  commandes = () => this.http.get<Commande[]>('/api/commandes');
  commander = (r: Reservation) =>
    this.http.post<Commande>('/api/commandes', { numeroCommande: `ZR-${r.idReservation}-${Date.now().toString().slice(-5)}` },
      { params: params({ reservationId: r.idReservation }) });
  changerCommande = (id: number, action: 'confirmer' | 'annuler') => this.http.put<Commande>(`/api/commandes/${id}/${action}`, null);
  encaisser = (c: Commande, mode: string) =>
    this.http.post(`/api/commandes/${c.idCommande}/paiement`, null, { params: params({ montant: c.montantTotal, mode }) });

  // MS4 Dons
  donsDisponibles = () => this.http.get<Don[]>('/api/dons/statut/DISPONIBLE');
  donsDuDonateur = (id: string) => this.http.get<Don[]>(`/api/dons/donateur/${id}`);
  donsDuBeneficiaire = (id: string) => this.http.get<Don[]>(`/api/dons/beneficiaire/${id}`);
  creerDon = (d: Partial<Don>) => this.http.post<Don>('/api/dons', d);
  reserverDon = (id: number, beneficiaireNom: string) => this.http.put<Don>(`/api/dons/${id}/reserver`, { beneficiaireNom });
  annulerDon = (id: number) => this.http.put<Don>(`/api/dons/${id}/annuler-reservation`, null);
  supprimerDon = (id: number) => this.http.delete(`/api/dons/${id}`);

  // MS5 Collecte
  creneaux = (commercant?: string) => this.http.get<Creneau[]>('/api/creneaux', { params: params({ commercant }) });
  ouvrirCreneau = (c: { dateDebut: string; dateFin: string; capaciteMax: number }) => this.http.post<Creneau>('/api/creneaux', c);
  collectes = () => this.http.get<Collecte[]>('/api/collectes');
  planifier = (c: Collecte, idCreneau: number) =>
    this.http.post<Collecte>('/api/collectes', {
      type: c.type, idReservation: c.idReservation, idAttributionDon: c.idAttributionDon,
      idBeneficiaire: c.idBeneficiaire, idCommercant: c.idCommercant, idCreneau,
    });
  codeRetrait = (id: number) =>
    this.http.get<{ token: string }>(`/api/collectes/${id}/qrcode`, { headers: { Accept: 'application/json' } }).pipe(map((r) => r.token));
  imageRetrait = (id: number) => this.http.get(`/api/collectes/${id}/qrcode`, { headers: { Accept: 'image/png' }, responseType: 'blob' });
  validerRetrait = (id: number, token: string, idAgent: string) => this.http.post<Collecte>(`/api/collectes/${id}/confirmation`, { token, idAgent });
  annulerCollecte = (id: number) => this.http.post<Collecte>(`/api/collectes/${id}/annulation`, null);

  // MS6 Signalements
  signalements = (statut?: string) => this.http.get<Page<Signalement>>('/api/signalements', { params: params({ statut, size: 100 }) });
  signalement = (id: number) => this.http.get<Signalement>(`/api/signalements/${id}`);
  signaler = (s: Partial<Signalement>) => this.http.post<Signalement>('/api/signalements', s);
  traiter = (id: number, decision: string, commentaire: string) =>
    this.http.put<Traitement>(`/api/signalements/${id}/traiter`, { decision, commentaire: commentaire || null });
  agir = (idTraitement: number, typeAction: string, idEntiteCible: number, motif: string) =>
    this.http.post<ActionCorrective>(`/api/traitements/${idTraitement}/actions`, { typeAction, idEntiteCible, motif });

  // MS7 Notifications et historique
  notifications = (lue?: boolean) => this.http.get<PageNotifications<Notification>>('/api/notifications', { params: params({ lue, taille: 50 }) });
  nombreNonLues = () => this.http.get<{ nombre: number }>('/api/notifications/non-lues/nombre', SILENCE).pipe(map((r) => r.nombre));
  marquerLue = (id: string) => this.http.put(`/api/notifications/${id}/lue`, null);
  toutMarquerLu = () => this.http.put('/api/notifications/lues', null);
  supprimerNotification = (id: string) => this.http.delete<void>(`/api/notifications/${id}`);
  historique = (type: string | undefined, page: number) =>
    this.http.get<PageNotifications<Evenement>>('/api/historique', { params: params({ type, page, taille: 25 }) });
}
