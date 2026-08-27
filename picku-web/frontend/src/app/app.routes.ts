import { Routes } from '@angular/router';
import { ShellComponent } from './pages/shell.component';
import { ConfigComponent } from './pages/config/config.component';
import { authGuard } from './core/auth.guard';

// PickU v3 — F1 (cimientos) + F2 (configuración por sede).
// Las rutas operativas (pedidos/olas, pesaje, picking, auditoría) llegan en F3+.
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
      { path: '', pathMatch: 'full', redirectTo: 'cuenta' },
      {
        path: 'empresas',
        loadComponent: () => import('./pages/empresas.component').then((m) => m.EmpresasComponent),
      },
      {
        path: 'sedes',
        loadComponent: () => import('./pages/sedes.component').then((m) => m.SedesComponent),
      },
      {
        path: 'usuarios',
        loadComponent: () => import('./pages/usuarios.component').then((m) => m.UsuariosComponent),
      },
      {
        path: 'config',
        component: ConfigComponent,
        children: [
          { path: '', pathMatch: 'full', redirectTo: 'lineas' },
          { path: 'lineas', loadComponent: () => import('./pages/config/lineas.component').then((m) => m.LineasComponent) },
          { path: 'productos', loadComponent: () => import('./pages/config/productos.component').then((m) => m.ProductosComponent) },
          { path: 'matriculacion', loadComponent: () => import('./pages/config/matriculacion.component').then((m) => m.MatriculacionComponent) },
          { path: 'cajas', loadComponent: () => import('./pages/config/cajas.component').then((m) => m.CajasComponent) },
        ],
      },
      {
        path: 'olas',
        loadComponent: () => import('./pages/olas.component').then((m) => m.OlasComponent),
      },
      {
        path: 'mi-picking',
        loadComponent: () => import('./pages/mipicking.component').then((m) => m.MiPickingComponent),
      },
      {
        path: 'pesaje',
        loadComponent: () => import('./pages/pesaje.component').then((m) => m.PesajeComponent),
      },
      {
        path: 'auditoria',
        loadComponent: () => import('./pages/auditoria.component').then((m) => m.AuditoriaComponent),
      },
      {
        path: 'cuenta',
        loadComponent: () => import('./pages/cuenta.component').then((m) => m.CuentaComponent),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
