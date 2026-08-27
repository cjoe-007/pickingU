import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Sede } from '../core/models';

@Component({
  selector: 'app-sedes',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Sedes</h2>
    <p class="muted">Las líneas, olas, pesaje y auditoría se organizan por sede.</p>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>{{ edit ? 'Editar sede' : 'Nueva sede' }}</h3>
      <div class="row">
        <div class="field" style="flex:1; min-width:200px; margin:0">
          <label>Nombre</label>
          <input [(ngModel)]="nombre" placeholder="Sede Norte">
        </div>
        <label class="chk"><input type="checkbox" [(ngModel)]="activo"> Activa</label>
        <button class="btn" (click)="guardar()" [disabled]="!nombre">{{ edit ? 'Guardar' : 'Crear' }}</button>
        @if (edit) { <button class="btn ghost" (click)="cancelar()">Cancelar</button> }
      </div>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>ID</th><th>Nombre</th><th>Estado</th><th></th></tr></thead>
        <tbody>
          @for (s of sedes; track s.id) {
            <tr>
              <td>{{ s.id }}</td>
              <td>{{ s.nombre }}</td>
              <td>{{ s.activo ? 'Activa' : 'Inactiva' }}</td>
              <td><button class="btn ghost small" (click)="editar(s)">Editar</button></td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="muted">Sin sedes. Crea la primera.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: [`.chk { display: flex; align-items: center; gap: 6px; font-size: 14px; }`],
})
export class SedesComponent implements OnInit {
  sedes: Sede[] = [];
  edit: Sede | null = null;
  nombre = '';
  activo = true;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void { this.api.sedes().subscribe((s) => (this.sedes = s)); }

  editar(s: Sede): void { this.edit = s; this.nombre = s.nombre; this.activo = s.activo; }

  cancelar(): void { this.edit = null; this.nombre = ''; this.activo = true; }

  guardar(): void {
    this.error = '';
    const body = { nombre: this.nombre.trim(), activo: this.activo };
    const req = this.edit ? this.api.actualizarSede(this.edit.id, body) : this.api.crearSede(body);
    req.subscribe({
      next: () => { this.cancelar(); this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al guardar.'),
    });
  }
}
