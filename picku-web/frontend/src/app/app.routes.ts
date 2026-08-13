import { Routes } from '@angular/router';
import { ShellComponent } from './pages/shell.component';
import { authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login.component').then((m) => m.LoginComponent),
  },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadComponent: () => import('./pages/dashboard.component').then((m) => m.DashboardComponent),
      },
      {
        path: 'importar',
        loadComponent: () => import('./pages/importar.component').then((m) => m.ImportarComponent),
      },
      {
        path: 'olas',
        loadComponent: () => import('./pages/olas.component').then((m) => m.OlasComponent),
      },
      {
        path: 'olas/:id/matricula',
        loadComponent: () => import('./pages/matricula.component').then((m) => m.MatriculaComponent),
      },
      {
        path: 'empaque',
        loadComponent: () => import('./pages/empaque.component').then((m) => m.EmpaqueComponent),
      },
      {
        path: 'reportes',
        loadComponent: () => import('./pages/reportes.component').then((m) => m.ReportesComponent),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
