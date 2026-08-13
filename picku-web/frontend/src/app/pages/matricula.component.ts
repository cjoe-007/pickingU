import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { Linea, Ola, Pedido, UsuarioResponse } from '../core/models';

@Component({
  selector: 'app-matricula',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <a routerLink="/olas" class="muted">← Volver a olas</a>
    <h2>
      Matriculación
      @if (ola) { <span class="badge">{{ ola.codigo }}</span> <span class="badge">{{ ola.estado }}</span> }
    </h2>

    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (msg) { <div class="alert ok">{{ msg }}</div> }

    <!-- 1. Agregar órdenes a la ola -->
    <div class="card">
      <h3>1 · Agregar órdenes a la ola</h3>
      @if (pedidosSinOla.length) {
        <table>
          <thead><tr><th></th><th>Orden</th><th>Ítems</th></tr></thead>
          <tbody>
            @for (p of pedidosSinOla; track p.id) {
              <tr>
                <td><input type="checkbox" [(ngModel)]="seleccion[p.id]" [ngModelOptions]="{standalone:true}" style="width:auto"></td>
                <td>{{ p.numeroOrden }}</td>
                <td>{{ p.items }}</td>
              </tr>
            }
          </tbody>
        </table>
        <button class="btn" style="margin-top:12px" (click)="agregar()">Agregar seleccionadas</button>
      } @else {
        <p class="muted">No hay pedidos sin asignar. Importa más en la sección Importar.</p>
      }
    </div>

    <!-- 2. Líneas de sacado -->
    <div class="card">
      <h3>2 · Líneas de sacado (estaciones)</h3>
      <div class="row" style="margin-bottom:14px">
        <div class="field" style="width:120px; margin:0">
          <label>Número</label>
          <input type="number" [(ngModel)]="nuevoNumero" [ngModelOptions]="{standalone:true}">
        </div>
        <div class="field" style="width:160px; margin:0">
          <label>Tipo</label>
          <select [(ngModel)]="nuevoTipo" [ngModelOptions]="{standalone:true}">
            <option value="BASE">Base</option>
            <option value="ESPEJO">Espejo</option>
          </select>
        </div>
        @if (nuevoTipo === 'ESPEJO') {
          <div class="field" style="width:200px; margin:0">
            <label>Línea base (origen)</label>
            <select [(ngModel)]="origenId" [ngModelOptions]="{standalone:true}">
              <option [ngValue]="null">— elegir —</option>
              @for (b of bases; track b.id) { <option [ngValue]="b.id">Línea {{ b.numero }}</option> }
            </select>
          </div>
        }
        <button class="btn" (click)="crearLinea()">Agregar línea</button>
      </div>

      @for (l of ola?.lineas || []; track l.id) {
        <div class="linea">
          <div>
            <strong>Línea {{ l.numero }}</strong>
            <span class="badge" [class.espejo]="l.tipo === 'ESPEJO'">{{ l.tipo }}</span>
            @if (l.lineaOrigenId) { <span class="muted">(espejo de #{{ l.lineaOrigenId }})</span> }
          </div>
          <div class="muted">
            {{ l.posiciones.length }} posición(es):
            @for (pos of l.posiciones; track pos.numeroPosicion) {
              <span class="badge">P{{ pos.numeroPosicion }} → {{ pos.numeroOrden }}</span>
            }
          </div>
          <div class="row" style="margin-top:4px">
            <select [(ngModel)]="pesadorSel[l.id]" [ngModelOptions]="{standalone:true}" style="width:220px">
              <option [ngValue]="null">— asignar pesador —</option>
              @for (ps of pesadores; track ps.id) {
                <option [ngValue]="ps.id">{{ ps.nombreCompleto }}</option>
              }
            </select>
            <button class="btn small" (click)="asignarPesador(l.id)" [disabled]="pesadorSel[l.id] == null">
              Asignar + notificar
            </button>
          </div>
        </div>
      }
    </div>

    <!-- 3. Matricular -->
    <div class="card">
      <h3>3 · Matricular (asignar órdenes a posiciones)</h3>
      <div class="field" style="max-width:260px">
        <label>Estación destino</label>
        <select [(ngModel)]="lineaSel" [ngModelOptions]="{standalone:true}">
          <option [ngValue]="null">— elegir línea —</option>
          @for (l of ola?.lineas || []; track l.id) {
            <option [ngValue]="l.id">Línea {{ l.numero }} ({{ l.tipo }})</option>
          }
        </select>
      </div>

      @if (pedidosOla.length) {
        <table>
          <thead><tr><th>Orden</th><th>Ítems</th><th>Actual</th><th>Posición</th></tr></thead>
          <tbody>
            @for (p of pedidosOla; track p.id) {
              <tr>
                <td>{{ p.numeroOrden }}</td>
                <td>{{ p.items }}</td>
                <td class="muted">{{ posicionActual(p.id) }}</td>
                <td style="width:120px">
                  <input type="number" min="1" [(ngModel)]="posMap[p.id]" [ngModelOptions]="{standalone:true}" placeholder="—">
                </td>
              </tr>
            }
          </tbody>
        </table>
        <button class="btn" style="margin-top:12px" (click)="guardarMatricula()" [disabled]="lineaSel == null">
          Guardar matriculación
        </button>
        <p class="muted">La orden nunca se parte: si ya estaba en otra línea, se reubica en la elegida.</p>
      } @else {
        <p class="muted">Primero agrega órdenes a la ola (paso 1).</p>
      }
    </div>

    <div class="card">
      <button class="btn" (click)="liberar()">Liberar ola (a EN_PROCESO)</button>
    </div>
  `,
  styles: [`
    .linea { padding: 10px 0; border-bottom: 1px solid var(--border); display: flex; flex-direction: column; gap: 4px; }
    .linea:last-child { border-bottom: none; }
    .badge { margin-right: 4px; }
  `],
})
export class MatriculaComponent implements OnInit {
  olaId!: number;
  ola?: Ola;
  pedidosOla: Pedido[] = [];
  pedidosSinOla: Pedido[] = [];

  seleccion: { [id: number]: boolean } = {};
  nuevoNumero = 1;
  nuevoTipo = 'BASE';
  origenId: number | null = null;
  lineaSel: number | null = null;
  posMap: { [pedidoId: number]: number | null } = {};

  pesadores: UsuarioResponse[] = [];
  pesadorSel: { [lineaId: number]: number | null } = {};

  error = '';
  msg = '';

  constructor(private api: ApiService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    this.olaId = Number(this.route.snapshot.paramMap.get('id'));
    this.api.usuarios('PESADOR').subscribe((u) => (this.pesadores = u));
    this.recargar();
  }

  asignarPesador(lineaId: number): void {
    const pesadorId = this.pesadorSel[lineaId];
    if (pesadorId == null) { return; }
    this.error = '';
    this.api.asignarPesador(this.olaId, lineaId, pesadorId).subscribe({
      next: () => { this.msg = 'Pesador asignado y notificado.'; this.recargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al asignar el pesador.'),
    });
  }

  get bases(): Linea[] {
    return (this.ola?.lineas || []).filter((l) => l.tipo === 'BASE');
  }

  recargar(): void {
    this.api.ola(this.olaId).subscribe((o) => {
      this.ola = o;
      this.nuevoNumero = (o.lineas.length || 0) + 1;
    });
    this.api.pedidos({ olaId: this.olaId }).subscribe((p) => (this.pedidosOla = p));
    this.api.pedidos({ sinOla: true }).subscribe((p) => (this.pedidosSinOla = p));
  }

  posicionActual(pedidoId: number): string {
    for (const l of this.ola?.lineas || []) {
      const pos = l.posiciones.find((x) => x.pedidoId === pedidoId);
      if (pos) { return `L${l.numero}·P${pos.numeroPosicion}`; }
    }
    return '—';
  }

  agregar(): void {
    const ids = Object.keys(this.seleccion)
      .filter((k) => this.seleccion[+k])
      .map((k) => +k);
    if (!ids.length) { return; }
    this.error = '';
    this.api.asignarPedidos(this.olaId, ids).subscribe({
      next: () => { this.seleccion = {}; this.msg = 'Órdenes agregadas.'; this.recargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al agregar.'),
    });
  }

  crearLinea(): void {
    this.error = '';
    const body = {
      numero: this.nuevoNumero,
      tipo: this.nuevoTipo,
      lineaOrigenId: this.nuevoTipo === 'ESPEJO' ? this.origenId : null,
    };
    this.api.crearLinea(this.olaId, body).subscribe({
      next: () => { this.msg = 'Línea creada.'; this.origenId = null; this.recargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al crear la línea.'),
    });
  }

  guardarMatricula(): void {
    if (this.lineaSel == null) { return; }
    const asignaciones = Object.keys(this.posMap)
      .filter((k) => this.posMap[+k] != null && String(this.posMap[+k]) !== '')
      .map((k) => ({ numeroPosicion: Number(this.posMap[+k]), pedidoId: +k }));
    if (!asignaciones.length) { this.error = 'Indica al menos una posición.'; return; }
    this.error = '';
    this.api.matricular(this.olaId, this.lineaSel, asignaciones).subscribe({
      next: () => { this.msg = 'Matriculación guardada.'; this.posMap = {}; this.recargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al matricular.'),
    });
  }

  liberar(): void {
    this.error = '';
    this.api.liberar(this.olaId).subscribe({
      next: () => { this.msg = 'Ola liberada.'; this.recargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al liberar.'),
    });
  }
}
