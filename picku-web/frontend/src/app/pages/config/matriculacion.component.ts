import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Matricula, Posicion, Producto } from '../../core/models';

@Component({
  selector: 'app-matriculacion',
  standalone: true,
  imports: [FormsModule],
  template: `
    <p class="muted">Asigna un producto a cada posición de la <strong>línea base</strong>.
      Los espejos heredan estas matrículas automáticamente.</p>
    @if (error) { <div class="alert error">{{ error }}</div> }

    @if (!posiciones.length) {
      <div class="card muted">No hay posiciones. Genera líneas y posiciones primero.</div>
    } @else {
      <div class="card">
        <table>
          <thead><tr><th>Posición</th><th>Producto matriculado</th><th style="width:320px"></th></tr></thead>
          <tbody>
            @for (p of posiciones; track p.id) {
              <tr>
                <td>Pos {{ p.numero }}</td>
                @if (matriculaDe(p); as m) {
                  <td>{{ m.productoNombre }} <code>{{ m.productoCodigoBarras }}</code></td>
                  <td><button class="btn ghost small" (click)="quitar(m)">Quitar</button></td>
                } @else {
                  <td class="muted">— sin asignar —</td>
                  <td class="asignar">
                    <select [(ngModel)]="seleccion[p.id]">
                      <option [ngValue]="undefined">Elegir producto…</option>
                      @for (pr of disponibles(); track pr.id) {
                        <option [ngValue]="pr.id">{{ pr.nombre }} ({{ pr.codigoBarras }})</option>
                      }
                    </select>
                    <button class="btn small" (click)="asignar(p)" [disabled]="!seleccion[p.id]">Asignar</button>
                  </td>
                }
              </tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
  styles: [`
    .asignar { display: flex; gap: 8px; }
    .asignar select { flex: 1; }
    code { font-size: 12px; }
  `],
})
export class MatriculacionComponent implements OnInit {
  posiciones: Posicion[] = [];
  productos: Producto[] = [];
  matriculas: Matricula[] = [];
  seleccion: Record<number, number | undefined> = {};
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void {
    this.api.posiciones().subscribe({
      next: (p) => (this.posiciones = p),
      error: (e) => (this.error = e?.error?.message || 'No se pudieron cargar las posiciones (¿elegiste sede?).'),
    });
    this.api.productos('PRODUCTO').subscribe((p) => (this.productos = p));
    this.cargarMatriculas();
  }

  cargarMatriculas(): void {
    this.api.matriculas().subscribe((m) => (this.matriculas = m));
  }

  matriculaDe(p: Posicion): Matricula | undefined {
    return this.matriculas.find((m) => m.posicionId === p.id);
  }

  /** Productos aún no matriculados (un producto vive en una sola posición). */
  disponibles(): Producto[] {
    const usados = new Set(this.matriculas.map((m) => m.productoId));
    return this.productos.filter((p) => !usados.has(p.id));
  }

  asignar(p: Posicion): void {
    this.error = '';
    const productoId = this.seleccion[p.id];
    if (!productoId) { return; }
    this.api.asignarMatricula(p.id, productoId).subscribe({
      next: () => { this.seleccion[p.id] = undefined; this.cargarMatriculas(); },
      error: (e) => (this.error = e?.error?.message || 'Error al asignar.'),
    });
  }

  quitar(m: Matricula): void {
    this.error = '';
    this.api.eliminarMatricula(m.id).subscribe({
      next: () => this.cargarMatriculas(),
      error: (e) => (this.error = e?.error?.message || 'Error al quitar.'),
    });
  }
}
