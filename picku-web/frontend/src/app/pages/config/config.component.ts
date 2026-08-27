import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-config',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <h2>Configuración</h2>
    <p class="muted">Configura el almacén antes de cargar pedidos.</p>
    <div class="subnav">
      <a routerLink="lineas" routerLinkActive="active">1 · Líneas y posiciones</a>
      <a routerLink="productos" routerLinkActive="active">2 · Productos</a>
      <a routerLink="matriculacion" routerLinkActive="active">3 · Matriculación</a>
      <a routerLink="cajas" routerLinkActive="active">4 · Cajas (empaques)</a>
    </div>
    <router-outlet></router-outlet>
  `,
  styles: [`
    .subnav { display: flex; gap: 6px; flex-wrap: wrap; margin: 12px 0 20px; border-bottom: 1px solid var(--border); }
    .subnav a { padding: 8px 14px; color: var(--text-soft); font-weight: 600; font-size: 14px;
      border-bottom: 2px solid transparent; margin-bottom: -1px; }
    .subnav a.active { color: var(--primary); border-bottom-color: var(--primary); }
  `],
})
export class ConfigComponent {}
