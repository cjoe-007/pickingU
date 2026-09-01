import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { ImportResultado, Producto, ProductoBody } from '../../core/models';

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [FormsModule],
  template: `
    <p class="muted">Productos de la empresa (compartidos por todas las sedes).</p>
    @if (error) { <div class="alert error">{{ error }}</div> }
    @if (imp) {
      <div class="alert success">
        Importados: {{ imp.importados }} · Actualizados: {{ imp.actualizados }} · Errores: {{ imp.errores }}
        @if (imp.mensajes.length) {
          <ul>@for (m of imp.mensajes; track m) { <li>{{ m }}</li> }</ul>
        }
      </div>
    }

    <div class="card">
      <h3>{{ edit ? 'Editar producto' : 'Nuevo producto' }}</h3>
      <div class="grid">
        <div class="field"><label>Código de barras</label><input [(ngModel)]="f.codigoBarras"></div>
        <div class="field"><label>Nombre</label><input [(ngModel)]="f.nombre"></div>
        <div class="field"><label>Peso (g)</label><input type="number" [(ngModel)]="f.pesoGr"></div>
        <div class="field"><label>Alto (cm)</label><input type="number" [(ngModel)]="f.altoCm"></div>
        <div class="field"><label>Ancho (cm)</label><input type="number" [(ngModel)]="f.anchoCm"></div>
        <div class="field"><label>Largo (cm)</label><input type="number" [(ngModel)]="f.largoCm"></div>
      </div>
      <div class="row">
        <label class="chk"><input type="checkbox" [(ngModel)]="f.pickeable"> Se puede pickear</label>
        <button class="btn" (click)="guardar()" [disabled]="!f.codigoBarras || !f.nombre">{{ edit ? 'Guardar' : 'Crear' }}</button>
        @if (edit) { <button class="btn ghost" (click)="cancelar()">Cancelar</button> }
        <span class="spacer"></span>
        <label class="btn ghost" style="cursor:pointer">
          Importar Excel <input type="file" accept=".xlsx,.xls" (change)="importar($event)" hidden>
        </label>
      </div>
      <p class="muted" style="font-size:12px">Columnas del Excel: <code>codigo_barras, nombre, tipo, peso_gr, alto_cm, ancho_cm, largo_cm</code>.</p>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>Código</th><th>Nombre</th><th>Peso (g)</th><th>Volumen (cm³)</th><th>Pickeable</th><th></th></tr></thead>
        <tbody>
          @for (p of productos; track p.id) {
            <tr>
              <td><code>{{ p.codigoBarras }}</code></td>
              <td>{{ p.nombre }}</td>
              <td>{{ p.pesoGr ?? '—' }}</td>
              <td>{{ p.volumenCm3 ?? '—' }}</td>
              <td>{{ p.pickeable ? 'Sí' : 'No' }}</td>
              <td class="actions">
                <button class="btn ghost small" (click)="editar(p)">Editar</button>
                <button class="btn ghost small" (click)="eliminar(p)">Eliminar</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="muted">Sin productos.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: [`
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 12px; margin-bottom: 12px; }
    .field { margin: 0; }
    .row { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
    .chk { display: flex; align-items: center; gap: 6px; font-size: 14px; }
    .spacer { flex: 1; }
    .actions { display: flex; gap: 6px; }
    code { font-size: 12px; }
  `],
})
export class ProductosComponent implements OnInit {
  productos: Producto[] = [];
  edit: Producto | null = null;
  f: ProductoBody = this.vacio();
  error = '';
  imp: ImportResultado | null = null;

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  private vacio(): ProductoBody {
    return { codigoBarras: '', nombre: '', tipo: 'PRODUCTO', pesoGr: null, altoCm: null, anchoCm: null, largoCm: null, pickeable: true };
  }

  cargar(): void { this.api.productos('PRODUCTO').subscribe((p) => (this.productos = p)); }

  editar(p: Producto): void {
    this.edit = p;
    this.f = { codigoBarras: p.codigoBarras, nombre: p.nombre, tipo: 'PRODUCTO',
      pesoGr: p.pesoGr, altoCm: p.altoCm, anchoCm: p.anchoCm, largoCm: p.largoCm, pickeable: p.pickeable };
  }

  cancelar(): void { this.edit = null; this.f = this.vacio(); }

  guardar(): void {
    this.error = '';
    const body: ProductoBody = { ...this.f, tipo: 'PRODUCTO' };
    const req = this.edit ? this.api.actualizarProducto(this.edit.id, body) : this.api.crearProducto(body);
    req.subscribe({
      next: () => { this.cancelar(); this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al guardar.'),
    });
  }

  eliminar(p: Producto): void {
    this.error = '';
    this.api.eliminarProducto(p.id).subscribe({
      next: () => this.cargar(),
      error: (e) => (this.error = e?.error?.message || 'Error al eliminar.'),
    });
  }

  importar(ev: Event): void {
    this.error = ''; this.imp = null;
    const input = ev.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) { return; }
    this.api.importarProductos(file).subscribe({
      next: (r) => { this.imp = r; this.cargar(); input.value = ''; },
      error: (e) => { this.error = e?.error?.message || 'Error al importar.'; input.value = ''; },
    });
  }
}
