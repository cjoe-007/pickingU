import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Empresa } from '../core/models';

@Component({
  selector: 'app-empresas',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Empresas</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>Nueva empresa</h3>
      <div class="row">
        <div class="field" style="flex:1; min-width:200px; margin:0">
          <label>Nombre</label>
          <input [(ngModel)]="nombre" placeholder="Empresa 2">
        </div>
        <button class="btn" (click)="crear()" [disabled]="!nombre">Crear</button>
      </div>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>ID</th><th>Nombre</th><th>Estado</th></tr></thead>
        <tbody>
          @for (e of empresas; track e.id) {
            <tr><td>{{ e.id }}</td><td>{{ e.nombre }}</td><td>{{ e.activo ? 'Activa' : 'Inactiva' }}</td></tr>
          } @empty {
            <tr><td colspan="3" class="muted">Sin empresas.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class EmpresasComponent implements OnInit {
  empresas: Empresa[] = [];
  nombre = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.api.empresas().subscribe((e) => (this.empresas = e));
  }

  crear(): void {
    this.error = '';
    this.api.crearEmpresa(this.nombre).subscribe({
      next: () => { this.nombre = ''; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al crear.'),
    });
  }
}
