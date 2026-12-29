import { Routes } from '@angular/router';
import { reserveA } from './coeur/garde';

// Chaque page est téléchargée seulement quand on l'ouvre
export const routes: Routes = [
  { path: '', title: 'ZeroRebut', loadComponent: () => import('./pages/accueil').then((m) => m.AccueilPage) },
  { path: 'offres', title: 'Offres du jour', loadComponent: () => import('./pages/offres').then((m) => m.OffresPage) },
  { path: 'offres/:id', title: 'Panier', loadComponent: () => import('./pages/offre-detail').then((m) => m.OffreDetailPage) },

  { path: 'mes-reservations', title: 'Mes réservations', canActivate: [reserveA('CONSOMMATEUR')], loadComponent: () => import('./pages/mes-reservations').then((m) => m.MesReservationsPage) },
  { path: 'retraits', title: 'Retraits', canActivate: [reserveA('CONSOMMATEUR', 'ASSOCIATION')], loadComponent: () => import('./pages/retraits').then((m) => m.RetraitsPage) },
  { path: 'dons', title: 'Dons', canActivate: [reserveA('ASSOCIATION')], loadComponent: () => import('./pages/dons').then((m) => m.DonsPage) },
  { path: 'signalements', title: 'Mes signalements', canActivate: [reserveA('CONSOMMATEUR')], loadComponent: () => import('./pages/signalements').then((m) => m.SignalementsPage) },

  {
    path: 'commerce', canActivate: [reserveA('COMMERCANT')],
    children: [
      { path: '', title: 'Tableau de bord', loadComponent: () => import('./pages/commerce/tableau').then((m) => m.TableauPage) },
      { path: 'stock', title: 'Stock', loadComponent: () => import('./pages/commerce/stock').then((m) => m.StockPage) },
      { path: 'offres', title: 'Mes offres', loadComponent: () => import('./pages/commerce/offres').then((m) => m.MesOffresPage) },
      { path: 'dons', title: 'Mes dons', loadComponent: () => import('./pages/commerce/dons').then((m) => m.MesDonsPage) },
      { path: 'reservations', title: 'Réservations reçues', loadComponent: () => import('./pages/commerce/reservations').then((m) => m.ReservationsRecuesPage) },
      { path: 'retraits', title: 'Retraits', loadComponent: () => import('./pages/commerce/retraits').then((m) => m.RetraitsCommercePage) },
    ],
  },
  {
    path: 'admin', canActivate: [reserveA('ADMIN')],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'signalements' },
      { path: 'signalements', title: 'Signalements', loadComponent: () => import('./pages/admin/signalements').then((m) => m.SignalementsAdminPage) },
      { path: 'comptes', title: 'Comptes', loadComponent: () => import('./pages/admin/comptes').then((m) => m.ComptesPage) },
      { path: 'historique', title: 'Historique', loadComponent: () => import('./pages/admin/historique').then((m) => m.HistoriquePage) },
    ],
  },

  { path: 'notifications', title: 'Notifications', canActivate: [reserveA()], loadComponent: () => import('./pages/notifications').then((m) => m.NotificationsPage) },
  { path: 'profil', title: 'Mon compte', canActivate: [reserveA()], loadComponent: () => import('./pages/profil').then((m) => m.ProfilPage) },
  { path: 'acces-refuse', title: 'Accès refusé', loadComponent: () => import('./pages/simples').then((m) => m.AccesRefusePage) },
  { path: '**', title: 'Page introuvable', loadComponent: () => import('./pages/simples').then((m) => m.IntrouvablePage) },
];
