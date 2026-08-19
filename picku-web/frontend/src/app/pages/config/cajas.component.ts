import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Caja } from '../../core/models';

@Component({
  selector: 'app-cajas',
  standalone: true,
  imports: [FormsModule],
  template: `
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>{{ f.id ? 'Editar caja' : 'Nueva caja' }}</h3>
      <div class="row">
        <div class="field" style="width:150px; margin:0">
          <label>Nombre</label>
          <input [(ngModel)]="f.nombre" placeholder="Caja A">
        </div>
        <div class="field" style="width:110px; margin:0">
          <label>Largo (cm)</label>
          <input type="number" [(ngModel)]="f.largoCm">
        </div>
        <div class="field" style="width:110px; margin:0">
          <label>Ancho (cm)</label>
          <input type="number" [(ngModel)]="f.anchoCm">
        </div>
        <div class="field" style="width:110px; margin:0">
          <label>Alto (cm)</label>
          <input type="number" [(ngModel)]="f.altoCm">
        </div>
        <button class="btn" (click)="guardar()">{{ f.id ? 'Guardar' : 'Crear' }}</button>
        @if (f.id) { <button class="btn ghost" (click)="nuevo()">Cancelar</button> }
      </div>
      <p class="muted" style="margin-top:8px">El volumen se calcula automáticamente (largo × ancho × alto).</p>
    </div>

    <div class="card">
      <table>
        <thead><tr><th>Nombre</th><th>Largo</th><th>Ancho</th><th>Alto</th><th>Vol. (cm³)</th><th></th></tr></thead>
        <tbody>
          @for (c of cajas; track c.id) {
            <tr>
              <td><strong>{{ c.nombre }}</strong></td>
              <td>{{ c.largoCm }}</td><td>{{ c.anchoCm }}</td><td>{{ c.altoCm }}</td>
              <td>{{ c.volumenCm3 }}</td>
              <td style="white-space:nowrap">
                <button class="btn ghost small" (click)="editar(c)">Editar</button>
                <button class="btn ghost small" (click)="eliminar(c)">Eliminar</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="6" class="muted">Sin cajas.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class CajasComponent implements OnInit {
  cajas: Caja[] = [];
  f = this.vacio();
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  private vacio() {
    return { id: null as number | null, nombre: '', largoCm: null as number | null,
      anchoCm: null as number | null, altoCm: null as number | null };
  }

  cargar(): void { this.api.cajas().subscribe((c) => (this.cajas = c)); }

  nuevo(): void { this.f = this.vacio(); this.error = ''; }

  editar(c: Caja): void {
    this.f = { id: c.id, nombre: c.nombre, largoCm: c.largoCm, anchoCm: c.anchoCm, altoCm: c.altoCm };
  }

  guardar(): void {
    this.error = '';
    const body = { nombre: this.f.nombre, largoCm: this.f.largoCm, anchoCm: this.f.anchoCm, altoCm: this.f.altoCm };
    const op = this.f.id ? this.api.actualizarCaja(this.f.id, body) : this.api.crearCaja(body);
    op.subscribe({
      next: () => { this.nuevo(); this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  eliminar(c: Caja): void {
    this.api.eliminarCaja(c.id).subscribe({
      next: () => this.cargar(),
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }
}
