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
    <p class="muted">Peso esperado = Σ(peso × cantidad pickeada) + peso de la caja.</p>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="tabs">
      <button class="tab" [class.on]="tab === 'pend'" (click)="tab = 'pend'">Pendientes ({{ pendientes.length }})</button>
      <button class="tab" [class.on]="tab === 'inc'" (click)="tab = 'inc'">Incompletos ({{ incompletos.length }})</button>
    </div>

    @if (tab === 'pend') {
      <div class="card">
        <table>
          <thead><tr><th>Factura</th><th>Cliente</th><th>Caja</th><th>Esperado (g)</th><th>Peso real (g)</th><th></th><th></th></tr></thead>
          <tbody>
            @for (p of pendientes; track p.pedidoId) {
              <tr>
                <td>{{ p.numeroFactura }}</td>
                <td>{{ p.cliente ?? '—' }}</td>
                <td>{{ p.cajaNombre ?? 'sin caja' }}</td>
                <td>{{ p.pesoEsperadoGr }}</td>
                <td><input type="number" min="0" [(ngModel)]="peso[p.pedidoId]" style="width:110px"></td>
                <td><button class="btn small" (click)="pesar(p)" [disabled]="peso[p.pedidoId] == null">Pesar</button></td>
                <td>
                  @if (resultado[p.pedidoId]; as r) {
                    <span class="res" [class.ok]="r.resultado === 'OK'" [class.dif]="r.resultado === 'DIFERENCIA'">
                      {{ r.resultado }} (Δ {{ r.diferenciaGr }} g)
                    </span>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="7" class="muted">No hay pedidos con picking completo para pesar.</td></tr>
            }
          </tbody>
        </table>
      </div>
    }

    @if (tab === 'inc') {
      <div class="card">
        @for (i of incompletos; track i.pedidoId) {
          <div class="inc">
            <div class="inc-head">
              <strong>Factura {{ i.numeroFactura }}</strong>
              <span class="muted">{{ i.cliente ?? '—' }} · Pickeador: {{ i.pickeadorNombre ?? '—' }}</span>
            </div>
            <table>
              <thead><tr><th>Código</th><th>Producto</th><th>Pedido</th><th>Pickeado</th><th>Faltan</th></tr></thead>
              <tbody>
                @for (f of i.faltantes; track f.codigoBarras) {
                  <tr>
                    <td><code>{{ f.codigoBarras }}</code></td>
                    <td>{{ f.nombre }}</td>
                    <td>{{ f.cantidadSolicitada }}</td>
                    <td>{{ f.cantidadPickeada }}</td>
                    <td class="falta">{{ f.cantidadFaltante }}</td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        } @empty {
          <p class="muted">Sin pedidos incompletos.</p>
        }
      </div>
    }
  `,
  styles: [`
    .tabs { display: flex; gap: 6px; margin-bottom: 14px; }
    .tab { padding: 8px 14px; border-radius: 8px; border: 1px solid var(--border); background: var(--surface);
      font-weight: 600; font-size: 14px; color: var(--text-soft); cursor: pointer; }
    .tab.on { background: var(--primary); color: #fff; border-color: var(--primary); }
    .res { font-size: 13px; font-weight: 600; }
    .res.ok { color: #16a34a; }
    .res.dif { color: #d97706; }
    .inc { border: 1px solid var(--border); border-radius: 8px; padding: 12px; margin-bottom: 12px; }
    .inc-head { display: flex; justify-content: space-between; margin-bottom: 8px; flex-wrap: wrap; gap: 6px; }
    .falta { color: #d97706; font-weight: 600; }
    code { font-size: 12px; }
  `],
})
export class PesajeComponent implements OnInit {
  tab: 'pend' | 'inc' = 'pend';
  pendientes: PesajePendiente[] = [];
  incompletos: Incompleto[] = [];
  peso: Record<number, number | null> = {};
  resultado: Record<number, PesajeResultado> = {};
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.api.pesajePendientes().subscribe({
      next: (p) => (this.pendientes = p),
      error: (e) => (this.error = e?.error?.message || 'No se pudo cargar (¿elegiste sede?).'),
    });
    this.api.pesajeIncompletos().subscribe((i) => (this.incompletos = i));
  }

  pesar(p: PesajePendiente): void {
    this.error = '';
    const real = this.peso[p.pedidoId];
    if (real == null) { return; }
    this.api.pesar(p.pedidoId, real).subscribe({
      next: (r) => {
        this.resultado[p.pedidoId] = r;
        setTimeout(() => this.cargar(), 900);   // deja ver el resultado y refresca
      },
      error: (e) => (this.error = e?.error?.message || 'Error al pesar.'),
    });
  }
}
