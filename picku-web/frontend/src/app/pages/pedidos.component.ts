import { Component, OnInit } from '@angular/core';
import { ApiService } from '../core/api.service';
import { ImportResultado, Pedido, PedidoDetail } from '../core/models';

@Component({
  selector: 'app-pedidos',
  standalone: true,
  imports: [],
  template: `
    <h2>Pedidos / Facturas</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>Cargar por Excel</h3>
      <p class="muted">Columnas (fila 1 = cabecera): <code>Factura · Cliente · CodProducto · Cantidad</code>.
        Los productos deben estar configurados. Al cargar, el sistema calcula la <strong>caja</strong> de cada pedido.</p>
      <div class="row">
        <input type="file" accept=".xlsx" (change)="onFile($event)" style="max-width:340px">
        <button class="btn" (click)="importar()" [disabled]="!file || cargando">
          {{ cargando ? 'Procesando…' : 'Importar' }}
        </button>
      </div>
      @if (resultado) {
        <p style="margin-top:10px">
          <span class="badge" style="color:var(--ok);border-color:var(--ok)">Pedidos: {{ resultado.importados }}</span>
          <span class="badge" style="color:var(--danger);border-color:var(--danger)">Errores: {{ resultado.errores }}</span>
        </p>
        @if (resultado.mensajes.length) {
          <ul class="muted">@for (m of resultado.mensajes; track m) { <li>{{ m }}</li> }</ul>
        }
      }
    </div>

    <div class="card">
      <table>
        <thead>
          <tr><th>Factura</th><th>Cliente</th><th>Ítems</th><th>Vol. (cm³)</th><th>Caja</th><th>Estado</th><th></th></tr>
        </thead>
        <tbody>
          @for (p of pedidos; track p.id) {
            <tr>
              <td><strong>{{ p.numeroFactura }}</strong></td>
              <td>{{ p.cliente || '—' }}</td>
              <td>{{ p.items }}</td>
              <td>{{ p.volumenTotalCm3 ?? '—' }}</td>
              <td>
                @if (p.cajaNombre) { <span class="badge" style="color:var(--primary);border-color:var(--primary)">{{ p.cajaNombre }}</span> }
                @else { <span class="badge" style="color:var(--danger);border-color:var(--danger)">sin caja</span> }
              </td>
              <td><span class="badge">{{ p.estado }}</span></td>
              <td style="white-space:nowrap">
                <button class="btn ghost small" (click)="ver(p)">Ver</button>
                <button class="btn ghost small" (click)="eliminar(p)">Eliminar</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="muted">No hay pedidos. Importa un Excel.</td></tr>
          }
        </tbody>
      </table>
    </div>

    @if (detalle) {
      <div class="card">
        <h3>Factura {{ detalle.numeroFactura }}
          @if (detalle.cajaNombre) { <span class="badge">Caja {{ detalle.cajaNombre }}</span> }
          <span class="badge">Vol. {{ detalle.volumenTotalCm3 }} cm³</span>
        </h3>
        <p class="muted">Cliente: {{ detalle.cliente || '—' }}</p>
        <table>
          <thead><tr><th>Código</th><th>Producto</th><th>Cantidad</th><th>Vol. unit.</th><th>Subtotal</th><th>Estado</th></tr></thead>
          <tbody>
            @for (d of detalle.detalles; track d.productoId) {
              <tr>
                <td>{{ d.codigoBarras }}</td>
                <td>{{ d.nombre }}</td>
                <td>{{ d.cantidad }}</td>
                <td>{{ d.volumenUnitCm3 ?? '—' }}</td>
                <td>{{ d.subtotalCm3 ?? '—' }}</td>
                <td>{{ d.estado }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class PedidosComponent implements OnInit {
  pedidos: Pedido[] = [];
  detalle?: PedidoDetail;
  file?: File;
  resultado?: ImportResultado;
  cargando = false;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void { this.api.pedidos().subscribe((p) => (this.pedidos = p)); }

  onFile(e: Event): void { this.file = (e.target as HTMLInputElement).files?.[0]; }

  importar(): void {
    if (!this.file) { return; }
    this.cargando = true; this.error = ''; this.resultado = undefined;
    this.api.importarPedidos(this.file).subscribe({
      next: (r) => { this.resultado = r; this.cargando = false; this.cargar(); },
      error: (e) => { this.error = e?.error?.message || 'Error al importar.'; this.cargando = false; },
    });
  }

  ver(p: Pedido): void {
    this.api.pedido(p.id).subscribe((d) => (this.detalle = d));
  }

  eliminar(p: Pedido): void {
    this.error = '';
    this.api.eliminarPedido(p.id).subscribe({
      next: () => { if (this.detalle?.id === p.id) { this.detalle = undefined; } this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }
}
