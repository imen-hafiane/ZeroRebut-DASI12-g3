import { Routes } from '@angular/router';
import { DonsListComponent } from './features/dons/pages/dons-list/dons-list.component';
import { DonsFormComponent } from './features/dons/pages/dons-form/dons-form.component';
import { DonsDetailComponent } from './features/dons/pages/dons-detail/dons-detail.component';
import { HomeComponent } from './features/home/home.component';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'dons', component: DonsListComponent },
  { path: 'dons/new', component: DonsFormComponent },
  { path: 'dons/:id', component: DonsDetailComponent },
  { path: 'dons/:id/edit', component: DonsFormComponent },
  { path: '**', redirectTo: 'home' },
];
