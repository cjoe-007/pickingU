import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Auditoria } from '../core/models';

@Component({
  selector: 'app-auditoria',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Auditoría</h2>
    <p class="muted">Últimas 500 acciones de la empresa (importación, toma de factura, pick, faltante, pesaje).</p>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="filtros">
      <label>Acción:</label>
      <select [(ngModel)]="accion" (ngModelChange)="cargar()">
        <option [ngValue]="''">Todas</option>
        @for (a of acciones; track a) { <option [ngValue]="a">{{ a }}</option> }
      </select>
    </div>

    <div class="card">
      <table>
        <thead>
          <tr>
            <th>Fecha</th><th>Usuario</th><th>Rol</th><th>Acción</th><th>Factura</th>
            <th>Estado</th><th>Detalle</th><th>Peso</th>
          </tr>
        </thead>
        <tbody>
          @for (a of filas; track a.id) {
            <tr>
              <td class="fecha">{{ fmt(a.fecha) }}</td>
              <td>{{ a.usuario ?? '—' }}</td>
              <td>{{ a.rol ?? '—' }}</td>
              <td><span class="acc">{{ a.accion }}</span></td>
              <td>{{ a.numeroFactura ?? '—' }}</td>
              <td>{{ a.estadoNuevo ?? '—' }}</td>
              <td>{{ a.faltantes || a.resultado || '—' }}</td>
              <td>{{ a.peso != null ? a.peso + ' g' : '—' }}</td>
            </tr>
          } @empty {
            <tr><td colspan="8" class="muted">Sin registros.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: [`
    .filtros { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
    .fecha { white-space: nowrap; font-size: 12px; color: var(--text-soft); }
    .acc { font-size: 12px; font-weight: 600; padding: 2px 8px; border-radius: 999px;
      background: var(--surface-2); border: 1px solid var(--border); }
  `],
})
export class AuditoriaComponent implements OnInit {
  filas: Auditoria[] = [];
  acciones = ['IMPORTACION', 'TOMA_FACTURA', 'PICK', 'FALTANTE', 'DESHACER', 'PESAJE', 'OLA_CERRADA', 'OLA_REABIERTA'];
  accion = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.api.auditoria(this.accion || undefined).subscribe({
      next: (f) => (this.filas = f),
      error: (e) => (this.error = e?.error?.message || 'No se pudo cargar la auditoría.'),
    });
  }

  fmt(iso: string | null): string {
    if (!iso) { return '—'; }
    const d = new Date(iso);
    return isNaN(d.getTime()) ? iso : d.toLocaleString();
  }
}
