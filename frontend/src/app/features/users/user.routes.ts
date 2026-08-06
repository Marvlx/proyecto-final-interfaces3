import { Routes } from '@angular/router';

export const USER_ROUTES: Routes = [
  {
    path: '',
    title: 'Usuarios | Colegio Génesis',
    loadComponent: () => import('./user-list.component').then((m) => m.UserListComponent),
  },
  {
    path: 'nuevo',
    title: 'Nuevo usuario | Colegio Génesis',
    loadComponent: () => import('./user-form.component').then((m) => m.UserFormComponent),
  },
  {
    path: ':id/editar',
    title: 'Editar usuario | Colegio Génesis',
    loadComponent: () => import('./user-form.component').then((m) => m.UserFormComponent),
  },
];
