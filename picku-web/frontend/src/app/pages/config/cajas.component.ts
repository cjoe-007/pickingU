import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Producto, ProductoBody } from '../../core/models';

@Component({
  selector: 'app-cajas',
  standalone: true,
  imports: [FormsModule],
  template: `
    <p class="muted">Las cajas son productos tipo <strong>EMPAQUE</strong>: su peso suma al pesaje y su
      volumen define la capacidad para elegir la caja de cada pedido.</p>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>{{ edit ? 'Editar caja' : 'Nueva caja' }}</h3>
      <div class="grid">
        <div class="field"><label>Código de barras</label><input [(ngModel)]="f.codigoBarras"></div>
        <div class="field"><label>Nombre</label><input [(ngModel)]="f.nombre"></div>
        <div class="field"><label>Peso (g)</label><input type="number" [(ngModel)]="f.pesoGr"></div>
        <div class="field"><label>Alto (cm)</label><input type="number" [(ngModel)]="f.altoCm"></div>
        <div class="field"><label>Ancho (cm)</label><input type="number" [(ngModel)]="f.anchoCm"></div>
        <div class="field"><label>Largo (cm)</label><input type="number" [(ngModel)]="f.largoCm"></div>
      </div>
      <div class="row">
        <button class="btn" (click)="guardar()" [disabled]="!f.codigoBarras || !f.nombre">{{ edit ? 'Guardar' : 'Crear' }}</button>
        @if (edit) { <button class="btn ghost" (click)="cancelar()">Cancelar</button> }
      </div>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>Código</th><th>Nombre</th><th>Peso (g)</th><th>Capacidad (cm³)</th><th></th></tr></thead>
        <tbody>
          @for (p of cajas; track p.id) {
            <tr>
              <td><code>{{ p.codigoBarras }}</code></td>
              <td>{{ p.nombre }}</td>
              <td>{{ p.pesoGr ?? '—' }}</td>
              <td>{{ p.volumenCm3 ?? '—' }}</td>
              <td class="actions">
                <button class="btn ghost small" (click)="editar(p)">Editar</button>
                <button class="btn ghost small" (click)="eliminar(p)">Eliminar</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Sin cajas.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
  styles: [`
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: 12px; margin-bottom: 12px; }
    .field { margin: 0; }
    .row { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
    .actions { display: flex; gap: 6px; }
    code { font-size: 12px; }
  `],
})
export class CajasComponent implements OnInit {
  cajas: Producto[] = [];
  edit: Producto | null = null;
  f: ProductoBody = this.vacio();
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  private vacio(): ProductoBody {
    return { codigoBarras: '', nombre: '', tipo: 'EMPAQUE', pesoGr: null, altoCm: null, anchoCm: null, largoCm: null, pickeable: false };
  }

  cargar(): void { this.api.productos('EMPAQUE').subscribe((p) => (this.cajas = p)); }

  editar(p: Producto): void {
    this.edit = p;
    this.f = { codigoBarras: p.codigoBarras, nombre: p.nombre, tipo: 'EMPAQUE',
      pesoGr: p.pesoGr, altoCm: p.altoCm, anchoCm: p.anchoCm, largoCm: p.largoCm, pickeable: p.pickeable };
  }

  cancelar(): void { this.edit = null; this.f = this.vacio(); }

  guardar(): void {
    this.error = '';
    const body: ProductoBody = { ...this.f, tipo: 'EMPAQUE' };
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
}
