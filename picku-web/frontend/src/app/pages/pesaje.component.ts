import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { Incompleto, PesajePendiente, PesajeResultado } from '../core/models';

@Component({
  selector: 'app-pesaje',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Pesaje</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>Pendientes de pesaje</h3>
      <p class="muted">Pedidos ya pickeados (completos o incompletos). Ingresa el peso real y compara con el esperado.</p>
      <table>
        <thead>
          <tr><th>Factura</th><th>Cliente</th><th>Estado</th><th>Caja</th><th>Peso esperado (g)</th><th>Peso real (g)</th><th></th><th>Resultado</th></tr>
        </thead>
        <tbody>
          @for (p of pendientes; track p.pedidoId) {
            <tr>
              <td><strong>{{ p.numeroFactura }}</strong></td>
              <td>{{ p.cliente || '—' }}</td>
              <td><span class="badge" [style.color]="p.estado === 'INCOMPLETO' ? 'var(--danger)' : 'var(--text-soft)'">{{ p.estado }}</span></td>
              <td>{{ p.cajaNombre || '—' }}</td>
              <td>{{ p.pesoEsperadoGr }}</td>
              <td style="width:120px"><input type="number" step="0.001" [(ngModel)]="pesoReal[p.pedidoId]" [ngModelOptions]="{standalone:true}"></td>
              <td><button class="btn small" (click)="pesar(p)" [disabled]="pesoReal[p.pedidoId] == null">Pesar</button></td>
              <td>
                @if (resultados[p.pedidoId]) {
                  <span class="badge" [style.color]="resultados[p.pedidoId].resultado === 'OK' ? 'var(--ok)' : 'var(--danger)'"
                        [style.border-color]="resultados[p.pedidoId].resultado === 'OK' ? 'var(--ok)' : 'var(--danger)'">
                    {{ resultados[p.pedidoId].resultado }} (Δ {{ resultados[p.pedidoId].diferenciaGr }} g)
                  </span>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="8" class="muted">No hay pedidos pendientes de pesaje.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <div class="card">
      <h3>Pedidos incompletos</h3>
      @for (i of incompletos; track i.pedidoId) {
        <div style="padding:10px 0; border-bottom:1px solid var(--border)">
          <strong>{{ i.numeroFactura }}</strong> · {{ i.cliente || '—' }}
          <span class="muted"> · Pickeador: {{ i.pickeadorNombre || '—' }}</span>
          <table style="margin-top:6px">
            <thead><tr><th>Producto</th><th>Código</th><th>Solicitado</th><th>Encontrado</th><th>Faltante</th></tr></thead>
            <tbody>
              @for (f of i.faltantes; track f.codigoBarras) {
                <tr>
                  <td>{{ f.nombre }}</td><td>{{ f.codigoBarras }}</td>
                  <td>{{ f.cantidadSolicitada }}</td><td>{{ f.cantidadEncontrada }}</td>
                  <td style="color:var(--danger)"><strong>{{ f.cantidadFaltante }}</strong></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      } @empty {
        <p class="muted">No hay pedidos incompletos.</p>
      }
    </div>
  `,
})
export class PesajeComponent implements OnInit {
  pendientes: PesajePendiente[] = [];
  incompletos: Incompleto[] = [];
  pesoReal: Record<number, number | null> = {};
  resultados: Record<number, PesajeResultado> = {};
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.api.pesajePendientes().subscribe((p) => (this.pendientes = p));
    this.api.pesajeIncompletos().subscribe((i) => (this.incompletos = i));
  }

  pesar(p: PesajePendiente): void {
    const peso = this.pesoReal[p.pedidoId];
    if (peso == null) { return; }
    this.error = '';
    this.api.pesar(p.pedidoId, peso).subscribe({
      next: (r) => { this.resultados[p.pedidoId] = r; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al pesar.'),
    });
  }
}
