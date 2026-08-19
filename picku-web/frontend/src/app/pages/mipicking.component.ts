import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { PickeadorPedido, WizardItem } from '../core/models';
import { CameraScanComponent } from './camera-scan.component';

@Component({
  selector: 'app-mipicking',
  standalone: true,
  imports: [FormsModule, CameraScanComponent],
  template: `
    <h2>Mi picking</h2>
    @if (info) { <div class="alert ok">{{ info }}</div> }
    @if (error) { <div class="alert error">{{ error }}</div> }

    @if (!pedidoId) {
      <div class="card">
        <div class="row" style="align-items:center">
          <h3 style="flex:1">Pedidos asignados</h3>
          <button class="btn ghost small" (click)="cargar()">Actualizar</button>
        </div>
        <table>
          <thead><tr><th>Factura</th><th>Cliente</th><th>Pendientes</th><th>Estado</th><th>Caja</th><th></th></tr></thead>
          <tbody>
            @for (p of pedidos; track p.pedidoId) {
              <tr>
                <td><strong>{{ p.numeroFactura }}</strong></td>
                <td>{{ p.cliente || '—' }}</td>
                <td>{{ p.pendientes }}/{{ p.items }}</td>
                <td><span class="badge">{{ p.estado }}</span></td>
                <td>{{ p.cajaNombre || '—' }}</td>
                <td><button class="btn small" (click)="abrir(p)">Pickear</button></td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="muted">No tienes pedidos asignados.</td></tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <div class="card">
        <div class="row" style="align-items:center">
          <h3 style="flex:1">Recorrido · {{ facturaActual }}</h3>
          <span class="badge">Avance {{ hechos }} / {{ total }}</span>
          <button class="btn ghost small" (click)="cerrar()">Volver</button>
        </div>

        @if (current) {
          <div class="card" style="background:var(--surface-2)">
            <h3 style="margin:0">{{ current.nombre }}</h3>
            <p style="font-size:18px; color:var(--primary); font-weight:700; margin:6px 0">
              Línea {{ current.lineaNumero ?? '—' }} · Posición {{ current.posicionNumero ?? '—' }}
            </p>
            <p style="margin:0">Cantidad: <strong>{{ current.cantidad }}</strong> · Código: {{ current.codigoBarras }}</p>

            <div class="row" style="margin-top:12px">
              <div class="field" style="flex:1; min-width:200px; margin:0">
                <label>Escanea o teclea el código</label>
                <input [(ngModel)]="codigo" (keyup.enter)="confirmar()" placeholder="Código de barras">
              </div>
              <button class="btn" (click)="confirmar()" [disabled]="!codigo">Confirmar</button>
              <button class="btn ghost" (click)="scanning = !scanning">{{ scanning ? 'Cerrar cámara' : 'Cámara' }}</button>
            </div>

            @if (scanning) {
              <div style="margin-top:10px">
                <app-camera-scan (code)="onCode($event)"></app-camera-scan>
              </div>
            }

            <button class="btn ghost" style="margin-top:10px" (click)="faltante()">Marcar faltante</button>
          </div>
        } @else {
          <p [style.color]="incompleto ? 'var(--danger)' : 'var(--ok)'" style="font-weight:700">
            {{ incompleto ? 'Pedido INCOMPLETO (con faltantes).' : '¡Pedido COMPLETO!' }}
          </p>
        }

        <table style="margin-top:12px">
          <thead><tr><th>Ubicación</th><th>Producto</th><th>Cant.</th><th>Estado</th></tr></thead>
          <tbody>
            @for (it of items; track it.pedidoDetalleId) {
              <tr>
                <td>L{{ it.lineaNumero ?? '-' }}·P{{ it.posicionNumero ?? '-' }}</td>
                <td>{{ it.nombre }}</td>
                <td>{{ it.cantidad }}</td>
                <td>{{ it.estado }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class MiPickingComponent implements OnInit {
  pedidos: PickeadorPedido[] = [];
  pedidoId: number | null = null;
  facturaActual = '';
  items: WizardItem[] = [];
  codigo = '';
  scanning = false;
  info = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void { this.api.miPickingPedidos().subscribe((p) => (this.pedidos = p)); }

  get current(): WizardItem | undefined { return this.items.find((i) => i.estado === 'PENDIENTE'); }
  get total(): number { return this.items.length; }
  get hechos(): number { return this.items.filter((i) => i.estado !== 'PENDIENTE').length; }
  get incompleto(): boolean { return this.items.some((i) => i.estado === 'FALTANTE'); }

  abrir(p: PickeadorPedido): void {
    this.pedidoId = p.pedidoId;
    this.facturaActual = p.numeroFactura;
    this.info = ''; this.error = '';
    this.recargarItems();
  }

  cerrar(): void { this.pedidoId = null; this.scanning = false; this.cargar(); }

  recargarItems(): void {
    if (this.pedidoId) { this.api.miPickingItems(this.pedidoId).subscribe((i) => (this.items = i)); }
  }

  onCode(code: string): void {
    this.scanning = false;
    this.codigo = code;
    this.confirmar();
  }

  confirmar(): void {
    const c = this.current;
    if (!c || !this.codigo) { return; }
    this.error = '';
    this.api.pickearItem(c.pedidoDetalleId, this.codigo.trim()).subscribe({
      next: () => { this.info = 'Pickeado: ' + c.nombre; this.codigo = ''; this.recargarItems(); },
      error: (e) => (this.error = e?.error?.message || 'El código no corresponde al producto.'),
    });
  }

  faltante(): void {
    const c = this.current;
    if (!c) { return; }
    this.api.faltanteItem(c.pedidoDetalleId, 0).subscribe({
      next: () => { this.info = 'Marcado faltante: ' + c.nombre; this.recargarItems(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }
}
