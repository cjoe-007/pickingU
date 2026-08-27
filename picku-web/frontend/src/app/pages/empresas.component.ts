import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Empresa, EmpresaCreateBody } from '../core/models';

@Component({
  selector: 'app-empresas',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Empresas</h2>
    <p class="muted">Alta de empresas y de su administrador (exclusivo del Super Administrador).</p>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (ok) { <div class="alert success">{{ ok }}</div> }

    <div class="card">
      <h3>Nueva empresa</h3>
      <div class="grid">
        <div class="field"><label>Nombre de la empresa</label>
          <input [(ngModel)]="f.nombre" placeholder="Empresa 2"></div>
        <div class="field"><label>Sede inicial (opcional)</label>
          <input [(ngModel)]="f.sedeInicial" placeholder="Sede Central"></div>
        <div class="field"><label>Usuario admin</label>
          <input [(ngModel)]="f.adminUsername" placeholder="admin2" autocomplete="off"></div>
        <div class="field"><label>Nombre del admin</label>
          <input [(ngModel)]="f.adminNombre" placeholder="Administrador"></div>
        <div class="field"><label>Contraseña del admin</label>
          <input type="password" [(ngModel)]="f.adminPassword" autocomplete="new-password"></div>
      </div>
      <button class="btn" (click)="crear()" [disabled]="!valido()">Crear empresa</button>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>ID</th><th>Nombre</th><th>Sedes</th><th>Estado</th><th></th></tr></thead>
        <tbody>
          @for (e of empresas; track e.id) {
            <tr>
              <td>{{ e.id }}</td>
              <td>{{ e.nombre }}</td>
              <td>{{ e.sedes }}</td>
              <td>{{ e.activo ? 'Activa' : 'Inactiva' }}</td>
              <td>
                @if (e.activo) {
                  <button class="btn ghost small" (click)="cambiar(e, false)">Desactivar</button>
                } @else {
                  <button class="btn ghost small" (click)="cambiar(e, true)">Activar</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Sin empresas.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: [`
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 12px; margin-bottom: 12px; }
    .field { margin: 0; }
  `],
})
export class EmpresasComponent implements OnInit {
  empresas: Empresa[] = [];
  f: EmpresaCreateBody = { nombre: '', adminUsername: '', adminPassword: '', adminNombre: '', sedeInicial: '' };
  error = '';
  ok = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void { this.api.empresas().subscribe((e) => (this.empresas = e)); }

  valido(): boolean {
    return !!(this.f.nombre && this.f.adminUsername && this.f.adminPassword && this.f.adminNombre);
  }

  crear(): void {
    this.error = ''; this.ok = '';
    const body: EmpresaCreateBody = { ...this.f, sedeInicial: this.f.sedeInicial?.trim() || null };
    this.api.crearEmpresa(body).subscribe({
      next: () => {
        this.ok = `Empresa "${this.f.nombre}" creada con su administrador.`;
        this.f = { nombre: '', adminUsername: '', adminPassword: '', adminNombre: '', sedeInicial: '' };
        this.cargar();
      },
      error: (e) => (this.error = e?.error?.message || 'Error al crear.'),
    });
  }

  cambiar(e: Empresa, activar: boolean): void {
    this.error = ''; this.ok = '';
    const req = activar ? this.api.activarEmpresa(e.id) : this.api.desactivarEmpresa(e.id);
    req.subscribe({
      next: () => this.cargar(),
      error: (err) => (this.error = err?.error?.message || 'Error al cambiar el estado.'),
    });
  }
}
