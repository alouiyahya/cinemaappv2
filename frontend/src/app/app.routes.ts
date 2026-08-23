import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./features/catalog/catalog.component').then((m) => m.CatalogComponent),
  },
  {
    path: 'films/:id',
    loadComponent: () =>
      import('./features/film-detail/film-detail.component').then((m) => m.FilmDetailComponent),
  },
  {
    path: 'seances',
    loadComponent: () =>
      import('./features/showtimes/showtimes.component').then((m) => m.ShowtimesComponent),
  },
  {
    path: 'inscription',
    loadComponent: () =>
      import('./features/register/register.component').then((m) => m.RegisterComponent),
  },
  { path: '**', redirectTo: '' },
];
