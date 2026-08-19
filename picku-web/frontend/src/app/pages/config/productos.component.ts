import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { ImportResultado, Producto } from '../../core/models';

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [FormsModule],
  template: `
    @if (msg) { <div class="alert ok">{{ msg }}</div> }
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>Cargar por Excel</h3>
      <p class="muted">Columnas (fila 1 = cabecera): <code>CodigoBarras · Nombre · Peso · Alto · Ancho · Largo</code> (cm).</p>
      <div class="row">
        <input type="file" accept=".xlsx" (change)="onFile($event)" style="max-width:340px">
        <button class="btn" (click)="importar()" [disabled]="!file || cargando">
          {{ cargando ? 'Procesando…' : 'Importar' }}
        </button>
      </div>
      @if (resultado) {
        <p style="margin-top:10px">
          <span class="badge" style="color:var(--ok);border-color:var(--ok)">Nuevos: {{ resultado.importados }}</span>
          <span class="badge">Actualizados: {{ resultado.actualizados }}</span>
          <span class="badge" style="color:var(--danger);border-color:var(--danger)">Errores: {{ resultado.errores }}</span>
        </p>
        @if (resultado.mensajes.length) {
          <ul class="muted">@for (m of resultado.mensajes; track m) { <li>{{ m }}</li> }</ul>
        }
      }
    </div>

    <div class="card">
      <h3>{{ f.id ? 'Editar producto' : 'Nuevo producto' }}</h3>
      <div class="row">
        <div class="field" style="width:170px; margin:0">
          <label>Código de barras</label>
          <input [(ngModel)]="f.codigoBarras" [disabled]="!!f.id">
        </div>
        <div class="field" style="flex:1; min-width:180px; margin:0">
          <label>Nombre</label>
          <input [(ngModel)]="f.nombre">
        </div>
        <div class="field" style="width:110px; margin:0">
          <label>Peso (g)</label>
          <input type="number" [(ngModel)]="f.pesoGr">
        </div>
        <div class="field" style="width:90px; margin:0">
          <label>Alto (cm)</label>
          <input type="number" [(ngModel)]="f.altoCm">
        </div>
        <div class="field" style="width:90px; margin:0">
          <label>Ancho (cm)</label>
          <input type="number" [(ngModel)]="f.anchoCm">
        </div>
        <div class="field" style="width:90px; margin:0">
          <label>Largo (cm)</label>
          <input type="number" [(ngModel)]="f.largoCm">
        </div>
      </div>
      <div class="row" style="margin-top:12px">
        <button class="btn" (click)="guardar()">{{ f.id ? 'Guardar' : 'Crear' }}</button>
        @if (f.id) { <button class="btn ghost" (click)="nuevo()">Cancelar</button> }
      </div>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>Código</th><th>Nombre</th><th>Peso</th><th>Vol. (cm³)</th><th></th></tr></thead>
        <tbody>
          @for (p of productos; track p.id) {
            <tr>
              <td>{{ p.codigoBarras }}</td>
              <td>{{ p.nombre }}</td>
              <td>{{ p.pesoGr ?? '—' }}</td>
              <td>{{ p.volumenCm3 ?? '—' }}</td>
              <td style="white-space:nowrap">
                <button class="btn ghost small" (click)="editar(p)">Editar</button>
                <button class="btn ghost small" (click)="eliminar(p)">Eliminar</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Sin productos.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class ProductosComponent implements OnInit {
  productos: Producto[] = [];
  f = this.vacio();
  file?: File;
  resultado?: ImportResultado;
  cargando = false;
  msg = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  private vacio() {
    return { id: null as number | null, codigoBarras: '', nombre: '', pesoGr: null as number | null,
      altoCm: null as number | null, anchoCm: null as number | null, largoCm: null as number | null };
  }

  cargar(): void { this.api.productos().subscribe((p) => (this.productos = p)); }

  nuevo(): void { this.f = this.vacio(); this.error = ''; }

  editar(p: Producto): void {
    this.f = { id: p.id, codigoBarras: p.codigoBarras, nombre: p.nombre, pesoGr: p.pesoGr,
      altoCm: p.altoCm, anchoCm: p.anchoCm, largoCm: p.largoCm };
  }

  guardar(): void {
    this.error = '';
    const body = {
      codigoBarras: this.f.codigoBarras, nombre: this.f.nombre, pesoGr: this.f.pesoGr,
      altoCm: this.f.altoCm, anchoCm: this.f.anchoCm, largoCm: this.f.largoCm,
    };
    const op = this.f.id
      ? this.api.actualizarProducto(this.f.id, body)
      : this.api.crearProducto(body);
    op.subscribe({
      next: () => { this.msg = 'Producto guardado.'; this.nuevo(); this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  eliminar(p: Producto): void {
    this.error = '';
    this.api.eliminarProducto(p.id).subscribe({
      next: () => this.cargar(),
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  onFile(e: Event): void {
    this.file = (e.target as HTMLInputElement).files?.[0];
  }

  importar(): void {
    if (!this.file) { return; }
    this.cargando = true;
    this.error = '';
    this.resultado = undefined;
    this.api.importarProductos(this.file).subscribe({
      next: (r) => { this.resultado = r; this.cargando = false; this.cargar(); },
      error: (e) => { this.error = e?.error?.message || 'Error al importar.'; this.cargando = false; },
    });
  }
}
