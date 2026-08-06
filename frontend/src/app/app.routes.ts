import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { loginGuard } from './core/guards/login.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Iniciar sesión | Colegio Génesis',
    canActivate: [loginGuard],
    loadComponent: () => import('./features/auth/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell.component').then((m) => m.ShellComponent),
    children: [
      {
        path: 'dashboard',
        title: 'Panel general | Colegio Génesis',
        loadComponent: () =>
          import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent),
      },
      {
        path: 'usuarios',
        canActivate: [roleGuard],
        data: { roles: ['admin'] },
        loadChildren: () => import('./features/users/user.routes').then((m) => m.USER_ROUTES),
      },
      {
        path: 'cursos',
        loadChildren: () => import('./features/courses/course.routes').then((m) => m.COURSE_ROUTES),
      },
      {
        path: 'academico',
        loadChildren: () =>
          import('./features/academic/academic.routes').then((m) => m.ACADEMIC_ROUTES),
      },
      {
        path: 'acceso-denegado',
        title: 'Acceso restringido | Colegio Génesis',
        loadComponent: () =>
          import('./features/errors/access-denied.component').then((m) => m.AccessDeniedComponent),
      },
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
    ],
  },
  {
    path: '**',
    title: 'Página no encontrada | Colegio Génesis',
    loadComponent: () =>
      import('./features/errors/not-found.component').then((m) => m.NotFoundComponent),
  },
];
