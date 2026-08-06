import { Routes } from '@angular/router';

export const ACADEMIC_ROUTES: Routes = [
  {
    path: '',
    title: 'Gestión académica | Colegio Génesis',
    loadComponent: () => import('./academic.component').then((m) => m.AcademicComponent),
  },
];
