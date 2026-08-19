import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { CargaPickeador, Ola, OlaDetail, PendientePedido, UsuarioResponse } from '../core/models';

@Component({
  selector: 'app-olas',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Olas y asignación</h2>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (alerta) {
      <div class="alert warn">
        ⚠️ {{ alerta }} <em>(La asignación se aplicó igual; esto es solo una advertencia.)</em>
        @if (sugeridos.length) {
          <div style="margin-top:6px">Con menos carga:
            @for (s of sugeridos; track s.pickeadorId) {
              <span class="badge">{{ s.nombre }} ({{ s.unidades }} und)</span>
            }
          </div>
        }
      </div>
    }
    @if (msg) { <div class="alert ok">{{ msg }}</div> }

    <div class="card">
      <h3>Nueva ola</h3>
      <div class="row">
        <div class="field" style="width:180px; margin:0">
          <label>Código</label>
          <input [(ngModel)]="codigo" placeholder="OLA-001">
        </div>
        <div class="field" style="width:180px; margin:0">
          <label>Margen desequilibrio</label>
          <input type="number" [(ngModel)]="margen">
        </div>
        <button class="btn" (click)="crear()" [disabled]="!codigo">Crear</button>
      </div>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>Código</th><th>Estado</th><th>Pickeadores</th><th>Asignados</th><th></th></tr></thead>
        <tbody>
          @for (o of olas; track o.id) {
            <tr [class.sel]="o.id === sel?.id">
              <td><strong>{{ o.codigo }}</strong></td>
              <td><span class="badge">{{ o.estado }}</span></td>
              <td>{{ o.totalPickeadores }}</td>
              <td>{{ o.totalAsignados }}</td>
              <td><button class="btn ghost small" (click)="abrir(o)">Abrir</button></td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Sin olas.</td></tr>
          }
        </tbody>
      </table>
    </div>

    @if (sel) {
      <div class="card">
        <h3>Ola {{ sel.codigo }} · pickeadores activos</h3>
        <div class="row" style="gap:16px">
          @for (u of pickeadores; track u.id) {
            <label style="display:flex; align-items:center; gap:6px; font-weight:600; color:var(--text)">
              <input type="checkbox" style="width:auto" [(ngModel)]="pickSel[u.id]" [ngModelOptions]="{standalone:true}"> {{ u.nombreCompleto }}
            </label>
          } @empty {
            <span class="muted">No hay usuarios con rol PICKEADOR. Créalos en Usuarios.</span>
          }
        </div>
        <button class="btn" style="margin-top:12px" (click)="guardarPickeadores()">Guardar pickeadores</button>
      </div>

      <div class="card">
        <h3>Carga por pickeador</h3>
        <table>
          <thead><tr><th>Pickeador</th><th>Pedidos</th><th>Unidades</th></tr></thead>
          <tbody>
            @for (c of sel.cargas; track c.pickeadorId) {
              <tr><td>{{ c.nombre }}</td><td>{{ c.pedidos }}</td><td>{{ c.unidades }}</td></tr>
            } @empty {
              <tr><td colspan="3" class="muted">Sin pickeadores activos.</td></tr>
            }
          </tbody>
        </table>
      </div>

      <div class="card">
        <h3>Asignar pedidos</h3>
        <div class="row">
          <button class="btn" (click)="asignarAuto()" [disabled]="sel.cargas.length === 0">Asignar automático (equilibrado)</button>
        </div>
        <div class="row" style="margin-top:12px">
          <div class="field" style="flex:1; min-width:220px; margin:0">
            <label>Pedido pendiente</label>
            <select [(ngModel)]="pedidoId">
              <option [ngValue]="null">— pedido —</option>
              @for (p of pendientes; track p.id) {
                <option [ngValue]="p.id">{{ p.numeroFactura }} · {{ p.unidades }} und{{ p.cajaNombre ? ' · ' + p.cajaNombre : '' }}</option>
              }
            </select>
          </div>
          <div class="field" style="width:220px; margin:0">
            <label>Pickeador</label>
            <select [(ngModel)]="pickeadorId">
              <option [ngValue]="null">— pickeador —</option>
              @for (c of sel.cargas; track c.pickeadorId) { <option [ngValue]="c.pickeadorId">{{ c.nombre }}</option> }
            </select>
          </div>
          <button class="btn" (click)="asignarManual()" [disabled]="pedidoId == null || pickeadorId == null">Asignar</button>
        </div>
        <p class="muted" style="margin-top:6px">Pendientes: {{ pendientes.length }}. Una factura no se divide entre pickeadores.</p>
      </div>

      <div class="card">
        <h3>Asignaciones</h3>
        <table>
          <thead><tr><th>Factura</th><th>Cliente</th><th>Unidades</th><th>Pickeador</th><th></th></tr></thead>
          <tbody>
            @for (a of sel.asignaciones; track a.id) {
              <tr>
                <td>{{ a.numeroFactura }}</td><td>{{ a.cliente || '—' }}</td>
                <td>{{ a.unidades }}</td><td>{{ a.pickeadorNombre }}</td>
                <td><button class="btn ghost small" (click)="desasignar(a.id!)">Quitar</button></td>
              </tr>
            } @empty {
              <tr><td colspan="5" class="muted">Sin asignaciones.</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
  styles: [`tr.sel { outline: 2px solid var(--primary); }`],
})
export class OlasComponent implements OnInit {
  olas: Ola[] = [];
  pickeadores: UsuarioResponse[] = [];
  sel: OlaDetail | null = null;
  pendientes: PendientePedido[] = [];
  pickSel: Record<number, boolean> = {};
  codigo = '';
  margen: number | null = 10;
  pedidoId: number | null = null;
  pickeadorId: number | null = null;
  alerta: string | null = null;
  sugeridos: CargaPickeador[] = [];
  error = '';
  msg = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
    this.api.usuarios('PICKEADOR').subscribe((u) => (this.pickeadores = u));
  }

  cargar(): void { this.api.olas().subscribe((o) => (this.olas = o)); }

  crear(): void {
    this.error = '';
    this.api.crearOla(this.codigo, this.margen).subscribe({
      next: () => { this.codigo = ''; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  abrir(o: Ola): void {
    this.alerta = null; this.msg = '';
    this.api.ola(o.id).subscribe((d) => {
      this.sel = d;
      this.pickSel = {};
      d.cargas.forEach((c) => (this.pickSel[c.pickeadorId] = true));
    });
    this.cargarPendientes();
  }

  cargarPendientes(): void { this.api.pendientes().subscribe((p) => (this.pendientes = p)); }

  private refrescar(): void {
    if (this.sel) { this.api.ola(this.sel.id).subscribe((d) => (this.sel = d)); }
    this.cargarPendientes();
    this.cargar();
  }

  guardarPickeadores(): void {
    if (!this.sel) { return; }
    const ids = Object.keys(this.pickSel).filter((k) => this.pickSel[+k]).map((k) => +k);
    this.error = '';
    this.api.setPickeadores(this.sel.id, ids).subscribe({
      next: (d) => { this.sel = d; this.msg = 'Pickeadores guardados.'; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  asignarManual(): void {
    if (!this.sel) { return; }
    this.error = ''; this.alerta = null;
    this.api.asignarManual(this.sel.id, this.pedidoId!, this.pickeadorId!).subscribe({
      next: (r) => { this.alerta = r.alerta; this.sugeridos = r.sugeridos || []; this.pedidoId = null; this.refrescar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  asignarAuto(): void {
    if (!this.sel) { return; }
    this.error = ''; this.alerta = null;
    this.api.asignarAutomatico(this.sel.id).subscribe({
      next: () => { this.msg = 'Pedidos distribuidos.'; this.refrescar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  desasignar(asignacionId: number): void {
    if (!this.sel) { return; }
    this.api.desasignar(this.sel.id, asignacionId).subscribe({
      next: () => this.refrescar(),
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }
}
