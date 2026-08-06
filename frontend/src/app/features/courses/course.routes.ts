import { Routes } from '@angular/router';
import { roleGuard } from '../../core/guards/role.guard';

export const COURSE_ROUTES: Routes = [
  {
    path: '',
    title: 'Cursos | Colegio Génesis',
    loadComponent: () => import('./course-list.component').then((m) => m.CourseListComponent),
  },
  {
    path: 'nuevo',
    title: 'Nuevo curso | Colegio Génesis',
    canActivate: [roleGuard],
    data: { roles: ['admin'] },
    loadComponent: () => import('./course-form.component').then((m) => m.CourseFormComponent),
  },
  {
    path: ':id/editar',
    title: 'Editar curso | Colegio Génesis',
    canActivate: [roleGuard],
    data: { roles: ['admin'] },
    loadComponent: () => import('./course-form.component').then((m) => m.CourseFormComponent),
  },
];
