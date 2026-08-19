import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Auditoria } from '../core/models';

@Component({
  selector: 'app-auditoria',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Auditoría / Trazabilidad</h2>

    <div class="card">
      <div class="row">
        <div class="field" style="width:200px; margin:0">
          <label>Acción</label>
          <select [(ngModel)]="accion">
            <option value="">Todas</option>
            <option value="ASIGNACION">Asignación</option>
            <option value="PICK">Pick</option>
            <option value="FALTANTE">Faltante</option>
            <option value="PESAJE">Pesaje</option>
          </select>
        </div>
        <div class="field" style="width:160px; margin:0">
          <label>Pedido (id)</label>
          <input type="number" [(ngModel)]="pedidoId">
        </div>
        <button class="btn" (click)="cargar()">Filtrar</button>
      </div>
    </div>

    <div class="card">
      <table>
        <thead>
          <tr><th>Fecha</th><th>Acción</th><th>Usuario</th><th>Rol</th><th>Pedido</th><th>Estado</th><th>Detalle</th></tr>
        </thead>
        <tbody>
          @for (a of filas; track a.id) {
            <tr>
              <td style="white-space:nowrap">{{ a.fecha }}</td>
              <td><span class="badge">{{ a.accion }}</span></td>
              <td>{{ a.usuario || '—' }}</td>
              <td>{{ a.rol || '—' }}</td>
              <td>{{ a.pedidoId ?? '—' }}</td>
              <td>
                @if (a.estadoAnterior || a.estadoNuevo) {
                  {{ a.estadoAnterior || '—' }} → {{ a.estadoNuevo || '—' }}
                } @else { — }
              </td>
              <td>
                @if (a.faltantes) { <div class="muted">{{ a.faltantes }}</div> }
                @if (a.peso != null) { <div class="muted">Peso: {{ a.peso }} g</div> }
                @if (a.resultadoValidacion) {
                  <span class="badge" [style.color]="a.resultadoValidacion === 'OK' ? 'var(--ok)' : 'var(--danger)'">
                    {{ a.resultadoValidacion }}
                  </span>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="muted">Sin registros.</td></tr>
          }
        </tbody>
      </table>
      <p class="muted" style="margin-top:8px">Se muestran los últimos 500 eventos de la empresa.</p>
    </div>
  `,
})
export class AuditoriaComponent implements OnInit {
  filas: Auditoria[] = [];
  accion = '';
  pedidoId: number | null = null;

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.api.auditoria(this.accion || undefined, this.pedidoId ?? undefined)
      .subscribe((a) => (this.filas = a));
  }
}
