import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { LineaScan, WizardItem, WizardResponse } from '../core/models';
import { CameraScanComponent } from './camera-scan.component';

type Fase = 'LINEA' | 'FACTURA' | 'WIZARD';

@Component({
  selector: 'app-mipicking',
  standalone: true,
  imports: [FormsModule, CameraScanComponent],
  template: `
    <h2>Mi picking</h2>

    <!-- Paso a paso -->
    <div class="steps">
      <span class="step" [class.on]="fase === 'LINEA'" [class.done]="!!linea">1 · Línea</span>
      <span class="step" [class.on]="fase === 'FACTURA'" [class.done]="!!wizard">2 · Factura</span>
      <span class="step" [class.on]="fase === 'WIZARD'">3 · Productos</span>
    </div>

    @if (error) { <div class="alert error">{{ error }}</div> }

    @if (camara) {
      <div class="card">
        <app-camera-scan (code)="onScan($event)"></app-camera-scan>
        <button class="btn ghost small" (click)="camara = false">Cerrar cámara</button>
      </div>
    }

    <!-- PASO 1: LÍNEA -->
    @if (fase === 'LINEA') {
      <div class="card">
        <h3>🔒 Escanea la línea para empezar</h3>
        <div class="scan-row">
          <input [(ngModel)]="inputLinea" placeholder="Código de la línea" (keyup.enter)="desbloquear()">
          <button class="btn" (click)="desbloquear()" [disabled]="!inputLinea">Desbloquear</button>
          <button class="btn ghost" (click)="camara = true">📷 Cámara</button>
        </div>
      </div>
    }

    <!-- PASO 2: FACTURA -->
    @if (fase === 'FACTURA' && linea) {
      <div class="card">
        <p class="ubic">🔓 {{ linea.empresaNombre }} · {{ linea.sedeNombre }} · Línea {{ linea.numero }}
          ({{ linea.tipo }})</p>
        <h3>Escanea la factura</h3>
        <div class="scan-row">
          <input [(ngModel)]="inputFactura" placeholder="Número de factura" (keyup.enter)="buscarFactura()">
          <button class="btn" (click)="buscarFactura()" [disabled]="!inputFactura">Buscar</button>
          <button class="btn ghost" (click)="camara = true">📷 Cámara</button>
        </div>
        <button class="btn ghost small" (click)="cambiarLinea()">← Cambiar línea</button>
      </div>
    }

    <!-- PASO 3: WIZARD -->
    @if (fase === 'WIZARD' && wizard) {
      <div class="card">
        <div class="wiz-head">
          <div>
            <h3>Factura {{ wizard.numeroFactura }}</h3>
            <p class="muted">{{ wizard.cliente ?? 'sin cliente' }} · Caja: {{ wizard.cajaNombre ?? 'sin caja' }}</p>
          </div>
          <span class="badge" [class]="wizard.estado">{{ wizard.estado }}</span>
        </div>

        @if (wizard.noMatriculados > 0) {
          <div class="alert warn">{{ wizard.noMatriculados }} producto(s) sin posición (s/p) — aparecen igual para pickear.</div>
        }

        @if (!terminado) {
          <div class="scan-row">
            <input [(ngModel)]="inputProducto" placeholder="Escanea un producto" (keyup.enter)="confirmar()">
            <button class="btn" (click)="confirmar()" [disabled]="!inputProducto">Confirmar</button>
            <button class="btn ghost" (click)="camara = true">📷 Cámara</button>
          </div>
        }

        <table>
          <thead><tr><th>Pos</th><th>Producto</th><th>Avance</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            @for (it of wizard.items; track it.pedidoDetalleId) {
              <tr [class.ok]="it.estado === 'PICKEADO'" [class.falta]="it.estado === 'FALTANTE'" [class.nopk]="!it.pickeable">
                <td>{{ it.posicionNumero != null ? 'Pos ' + it.posicionNumero : 's/p' }}</td>
                <td>{{ it.nombre }}<br><code>{{ it.codigoBarras }}</code></td>
                <td>{{ it.cantidadPickeada }} / {{ it.cantidad }}</td>
                <td>{{ it.pickeable ? it.estado : 'NO PICKEABLE' }}</td>
                <td class="row-acc">
                  @if (!it.pickeable) {
                    <span class="muted">—</span>
                  } @else if (it.cantidadPickeada > 0 || it.estado === 'PICKEADO' || it.estado === 'FALTANTE') {
                    <button class="btn ghost small" (click)="deshacer(it)">Deshacer</button>
                  } @else if (!terminado) {
                    <button class="btn ghost small" (click)="marcarFaltante(it)">Faltante</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>

        @if (terminado) {
          <div class="alert" [class.success]="wizard.estado === 'PICKEADO'" [class.warn]="wizard.estado === 'INCOMPLETO'">
            @if (wizard.estado === 'PICKEADO') { ✅ Factura completa. }
            @else { ⚠️ Factura marcada INCOMPLETA (hay faltantes). }
          </div>
          <div class="scan-row">
            <button class="btn" (click)="siguienteFactura()">Siguiente factura →</button>
            <button class="btn ghost" (click)="cambiarLinea()">Cambiar línea</button>
          </div>
        }
      </div>
    }
  `,
  styles: [`
    .steps { display: flex; gap: 8px; margin-bottom: 16px; }
    .step { padding: 6px 12px; border-radius: 999px; background: var(--surface-2); border: 1px solid var(--border);
      font-size: 13px; font-weight: 600; color: var(--text-soft); }
    .step.on { background: var(--primary); color: #fff; border-color: var(--primary); }
    .step.done { border-color: #16a34a; color: #16a34a; }
    .scan-row { display: flex; gap: 8px; flex-wrap: wrap; margin: 10px 0; }
    .scan-row input { flex: 1; min-width: 180px; }
    .ubic { font-size: 13px; color: var(--text-soft); }
    .wiz-head { display: flex; align-items: flex-start; justify-content: space-between; }
    .badge { font-size: 12px; padding: 3px 10px; border-radius: 999px; background: var(--surface-2); border: 1px solid var(--border); }
    .badge.PICKEADO { background: #16a34a; color: #fff; border-color: #16a34a; }
    .badge.INCOMPLETO { background: #d97706; color: #fff; border-color: #d97706; }
    .badge.EN_PROCESO { background: #2563eb; color: #fff; border-color: #2563eb; }
    tr.ok td { color: #16a34a; }
    tr.falta td { color: #d97706; }
    tr.nopk td { opacity: .5; }
    code { font-size: 12px; }
    .alert.warn { background: #fef3c7; color: #92400e; border: 1px solid #fde68a; }
  `],
})
export class MiPickingComponent {
  fase: Fase = 'LINEA';
  linea: LineaScan | null = null;
  wizard: WizardResponse | null = null;
  inputLinea = '';
  inputFactura = '';
  inputProducto = '';
  camara = false;
  error = '';

  constructor(private api: ApiService) {}

  get terminado(): boolean {
    return this.wizard?.estado === 'PICKEADO' || this.wizard?.estado === 'INCOMPLETO';
  }

  onScan(code: string): void {
    this.camara = false;
    if (this.fase === 'LINEA') { this.inputLinea = code; this.desbloquear(); }
    else if (this.fase === 'FACTURA') { this.inputFactura = code; this.buscarFactura(); }
    else if (this.fase === 'WIZARD') { this.inputProducto = code; this.confirmar(); }
  }

  desbloquear(): void {
    this.error = '';
    this.api.escanearLinea(this.inputLinea.trim()).subscribe({
      next: (l) => { this.linea = l; this.fase = 'FACTURA'; this.inputLinea = ''; },
      error: (e) => (this.error = e?.error?.message || 'Línea no reconocida.'),
    });
  }

  buscarFactura(): void {
    if (!this.linea) { return; }
    this.error = '';
    this.api.escanearFactura(this.linea.codigoBarras, this.inputFactura.trim()).subscribe({
      next: (w) => { this.wizard = w; this.fase = 'WIZARD'; this.inputFactura = ''; },
      error: (e) => (this.error = e?.error?.message || 'No se pudo abrir la factura.'),
    });
  }

  confirmar(): void {
    if (!this.wizard) { return; }
    this.error = '';
    const code = this.inputProducto.trim();
    this.api.pick(this.wizard.pedidoId, code).subscribe({
      next: () => { this.inputProducto = ''; this.refrescar(); },
      error: (e) => { this.error = e?.error?.message || 'Producto no válido.'; this.inputProducto = ''; },
    });
  }

  marcarFaltante(it: WizardItem): void {
    this.error = '';
    this.api.faltante(it.pedidoDetalleId).subscribe({
      next: () => this.refrescar(),
      error: (e) => (this.error = e?.error?.message || 'Error al marcar faltante.'),
    });
  }

  deshacer(it: WizardItem): void {
    this.error = '';
    this.api.deshacerPick(it.pedidoDetalleId).subscribe({
      next: () => this.refrescar(),
      error: (e) => (this.error = e?.error?.message || 'Error al deshacer.'),
    });
  }

  private refrescar(): void {
    if (!this.wizard) { return; }
    this.api.pickItems(this.wizard.pedidoId).subscribe((w) => (this.wizard = w));
  }

  siguienteFactura(): void {
    this.wizard = null;
    this.inputProducto = '';
    this.fase = 'FACTURA';
  }

  cambiarLinea(): void {
    this.wizard = null;
    this.linea = null;
    this.inputFactura = '';
    this.inputProducto = '';
    this.fase = 'LINEA';
  }
}
