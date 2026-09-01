import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { ImportResultado, Ola, OlaDetail, Pedido, PedidoDetail } from '../core/models';

@Component({
  selector: 'app-olas',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Olas y facturas</h2>
    <p class="muted">Sube el Excel de facturas a una ola <strong>ABIERTA</strong>. Al cerrarla queda para el corte del día.</p>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (imp) {
      <div class="alert success">
        Importadas: {{ imp.importados }} · Errores: {{ imp.errores }}
        @if (imp.mensajes.length) { <ul>@for (m of imp.mensajes; track m) { <li>{{ m }}</li> }</ul> }
      </div>
    }

    <div class="cols">
      <div class="card side">
        <div class="side-head">
          <h3>Olas</h3>
          <button class="btn small" (click)="crearOla()">+ Nueva</button>
        </div>
        @for (o of olas; track o.id) {
          <button class="ola" [class.sel]="sel?.id === o.id" (click)="verOla(o.id)">
            <span class="cod">{{ o.codigo }}</span>
            <span class="badge" [class.abierta]="o.estado === 'ABIERTA'">{{ o.estado }}</span>
            <span class="muted">{{ o.totalPedidos }} ped.</span>
          </button>
        } @empty { <p class="muted">Sin olas. Crea una para empezar.</p> }
      </div>

      <div class="card main">
        @if (!sel) {
          <p class="muted">Elige o crea una ola.</p>
        } @else {
          <div class="main-head">
            <div>
              <h3>{{ sel.codigo }}
                <span class="badge" [class.abierta]="sel.estado === 'ABIERTA'">{{ sel.estado }}</span>
              </h3>
            </div>
            <div class="actions">
              @if (sel.pedidos.length) {
                <span class="print">
                  <input type="number" min="1" [(ngModel)]="cantImprimir" style="width:64px" title="¿cuántas facturas?">
                  <button class="btn ghost small" (click)="imprimirFacturas()">🖨️ Facturas</button>
                </span>
              }
              @if (sel.estado === 'ABIERTA') {
                <label class="btn small" style="cursor:pointer">
                  Importar facturas <input type="file" accept=".xlsx,.xls" (change)="importar($event)" hidden>
                </label>
                <button class="btn ghost small" (click)="cerrarOla()">Cerrar ola</button>
              } @else if (esAdmin) {
                <button class="btn small" (click)="abrirReabrir()">Reabrir ola</button>
              }
            </div>
          </div>

          <table>
            <thead><tr><th>Factura</th><th>Cliente</th><th>Ítems</th><th>Caja</th><th>Estado</th><th></th></tr></thead>
            <tbody>
              @for (p of sel.pedidos; track p.id) {
                <tr>
                  <td>{{ p.numeroFactura }}</td>
                  <td>{{ p.cliente ?? '—' }}</td>
                  <td>{{ p.items }}</td>
                  <td>{{ p.cajaNombre ?? 'sin caja' }}</td>
                  <td>{{ p.estado }}</td>
                  <td class="row-actions">
                    <button class="btn ghost small" (click)="verPedido(p)">Ver</button>
                    <button class="btn ghost small" (click)="imprimir(p)">Imprimir</button>
                    @if (sel.estado === 'ABIERTA' && p.estado === 'PENDIENTE') {
                      <button class="btn ghost small" (click)="eliminar(p)">Eliminar</button>
                    }
                  </td>
                </tr>
              } @empty {
                <tr><td colspan="6" class="muted">Sin facturas. Importa un Excel.</td></tr>
              }
            </tbody>
          </table>
        }
      </div>
    </div>

    @if (detalle) {
      <div class="backdrop" (click)="detalle = null">
        <div class="modal" (click)="$event.stopPropagation()">
          <div class="modal-head">
            <h3>Factura {{ detalle.numeroFactura }}</h3>
            <button class="btn ghost small" (click)="detalle = null">Cerrar</button>
          </div>
          <p class="muted">
            Cliente: {{ detalle.cliente ?? '—' }} · Ola: {{ detalle.olaCodigo }} ·
            Caja: {{ detalle.cajaNombre ?? 'sin caja' }} · Volumen: {{ detalle.volumenTotalCm3 ?? '—' }} cm³
          </p>
          <table>
            <thead><tr><th>Posición</th><th>Código</th><th>Producto</th><th>Cant.</th></tr></thead>
            <tbody>
              @for (d of detalle.detalles; track d.productoId) {
                <tr>
                  <td>{{ d.posicionNumero != null ? 'Pos ' + d.posicionNumero : '—' }}</td>
                  <td><code>{{ d.codigoBarras }}</code></td>
                  <td>{{ d.nombre }}</td>
                  <td>{{ d.cantidad }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    }

    @if (reabrirOpen && sel) {
      <div class="backdrop" (click)="reabrirOpen = false">
        <div class="modal" (click)="$event.stopPropagation()">
          <div class="modal-head">
            <h3>Reabrir ola {{ sel.codigo }}</h3>
            <button class="btn ghost small" (click)="reabrirOpen = false">Cerrar</button>
          </div>
          <p class="muted">Elige las facturas que se volverán a pickear (vuelven a PENDIENTE) y confirma tu contraseña.</p>
          @if (reabrirError) { <div class="alert error">{{ reabrirError }}</div> }
          <div class="lista">
            @for (p of sel.pedidos; track p.id) {
              <label class="chk">
                <input type="checkbox" [(ngModel)]="reabrirSel[p.id]">
                {{ p.numeroFactura }} <span class="muted">— {{ p.estado }}</span>
              </label>
            }
          </div>
          <input type="password" [(ngModel)]="reabrirPassword" placeholder="Tu contraseña" autocomplete="off"
                 style="width:100%; margin-top:10px">
          <div class="modal-actions">
            <button class="btn" (click)="confirmarReabrir()" [disabled]="!reabrirPassword || !algunoSeleccionado()">Reabrir</button>
            <button class="btn ghost" (click)="reabrirOpen = false">Cancelar</button>
          </div>
        </div>
      </div>
    }
  `,
  styles: [`
    .cols { display: grid; grid-template-columns: 260px 1fr; gap: 16px; align-items: start; }
    .side-head, .main-head { display: flex; align-items: center; justify-content: space-between; }
    .ola { display: flex; align-items: center; gap: 8px; width: 100%; text-align: left;
      padding: 8px 10px; border: 1px solid var(--border); border-radius: 8px; background: var(--surface);
      margin-top: 8px; cursor: pointer; }
    .ola.sel { border-color: var(--primary); }
    .ola .cod { font-weight: 600; flex: 1; font-size: 13px; }
    .badge { font-size: 11px; padding: 2px 8px; border-radius: 999px; background: var(--surface-2);
      border: 1px solid var(--border); }
    .badge.abierta { background: #16a34a; color: #fff; border-color: #16a34a; }
    .actions, .row-actions { display: flex; gap: 6px; flex-wrap: wrap; }
    code { font-size: 12px; }
    .backdrop { position: fixed; inset: 0; background: rgba(0,0,0,.5); display: flex;
      align-items: center; justify-content: center; z-index: 50; padding: 20px; }
    .modal { background: var(--surface); border-radius: 12px; padding: 20px; max-width: 720px;
      width: 100%; max-height: 85vh; overflow: auto; }
    .modal-head { display: flex; align-items: center; justify-content: space-between; }
    .print { display: inline-flex; gap: 4px; align-items: center; }
    .lista { display: flex; flex-direction: column; gap: 6px; max-height: 40vh; overflow: auto; margin: 8px 0; }
    .chk { display: flex; align-items: center; gap: 8px; font-size: 14px; }
    .modal-actions { display: flex; gap: 8px; margin-top: 12px; }
    @media (max-width: 720px) { .cols { grid-template-columns: 1fr; } }
  `],
})
export class OlasComponent implements OnInit {
  olas: Ola[] = [];
  sel: OlaDetail | null = null;
  detalle: PedidoDetail | null = null;
  imp: ImportResultado | null = null;
  error = '';

  cantImprimir: number | null = null;
  reabrirOpen = false;
  reabrirPassword = '';
  reabrirSel: Record<number, boolean> = {};
  reabrirError = '';

  constructor(private api: ApiService, private auth: AuthService) {}

  get esAdmin(): boolean { return this.auth.tieneRol('ADMIN'); }

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.api.olas().subscribe({
      next: (o) => (this.olas = o),
      error: (e) => (this.error = e?.error?.message || 'No se pudieron cargar las olas (¿elegiste sede?).'),
    });
  }

  crearOla(): void {
    this.error = '';
    this.api.crearOla().subscribe({
      next: (o) => { this.cargar(); this.verOla(o.id); },
      error: (e) => (this.error = e?.error?.message || 'Error al crear la ola.'),
    });
  }

  verOla(id: number): void {
    this.imp = null;
    this.api.ola(id).subscribe((o) => (this.sel = o));
  }

  cerrarOla(): void {
    if (!this.sel) { return; }
    this.error = '';
    this.api.cerrarOla(this.sel.id).subscribe({
      next: () => { this.cargar(); this.verOla(this.sel!.id); },
      error: (e) => (this.error = e?.error?.message || 'Error al cerrar la ola.'),
    });
  }

  importar(ev: Event): void {
    if (!this.sel) { return; }
    this.error = ''; this.imp = null;
    const input = ev.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) { return; }
    this.api.importarFacturas(this.sel.id, file).subscribe({
      next: (r) => { this.imp = r; this.verOla(this.sel!.id); this.cargar(); input.value = ''; },
      error: (e) => { this.error = e?.error?.message || 'Error al importar.'; input.value = ''; },
    });
  }

  verPedido(p: Pedido): void {
    this.api.pedido(p.id).subscribe((d) => (this.detalle = d));
  }

  imprimir(p: Pedido): void {
    this.api.pickingListPdf(p.id).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 60000);
      },
      error: (e) => (this.error = e?.error?.message || 'Error al generar el PDF.'),
    });
  }

  eliminar(p: Pedido): void {
    if (!this.sel) { return; }
    this.error = '';
    this.api.eliminarPedido(p.id).subscribe({
      next: () => this.verOla(this.sel!.id),
      error: (e) => (this.error = e?.error?.message || 'Error al eliminar.'),
    });
  }

  imprimirFacturas(): void {
    if (!this.sel) { return; }
    this.error = '';
    this.api.olaFacturasPdf(this.sel.id, this.cantImprimir ?? undefined).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 60000);
      },
      error: (e) => (this.error = e?.error?.message || 'Error al generar el PDF.'),
    });
  }

  abrirReabrir(): void {
    this.reabrirOpen = true;
    this.reabrirPassword = '';
    this.reabrirSel = {};
    this.reabrirError = '';
  }

  algunoSeleccionado(): boolean {
    return Object.values(this.reabrirSel).some((v) => v);
  }

  confirmarReabrir(): void {
    if (!this.sel) { return; }
    this.reabrirError = '';
    const ids = this.sel.pedidos.filter((p) => this.reabrirSel[p.id]).map((p) => p.id);
    this.api.reabrirOla(this.sel.id, this.reabrirPassword, ids).subscribe({
      next: () => { this.reabrirOpen = false; this.cargar(); this.verOla(this.sel!.id); },
      error: (e) => (this.reabrirError = e?.error?.message || 'No se pudo reabrir.'),
    });
  }
}
