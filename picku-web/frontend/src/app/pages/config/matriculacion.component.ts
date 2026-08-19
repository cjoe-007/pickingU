import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Linea, Matricula, Posicion, Producto } from '../../core/models';

@Component({
  selector: 'app-matriculacion',
  standalone: true,
  imports: [FormsModule],
  template: `
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <div class="field" style="max-width:260px">
        <label>Línea</label>
        <select [(ngModel)]="lineaId" (ngModelChange)="onLinea()">
          <option [ngValue]="null">— elegir línea —</option>
          @for (l of lineas; track l.id) { <option [ngValue]="l.id">Línea {{ l.numero }}</option> }
        </select>
      </div>

      @if (lineaId) {
        <div class="row" style="margin-top:8px">
          <div class="field" style="width:200px; margin:0">
            <label>Posición</label>
            <select [(ngModel)]="posicionId">
              <option [ngValue]="null">— posición —</option>
              @for (p of posiciones; track p.id) { <option [ngValue]="p.id">Posición {{ p.numero }}</option> }
            </select>
          </div>
          <div class="field" style="flex:1; min-width:220px; margin:0">
            <label>Producto</label>
            <select [(ngModel)]="productoId">
              <option [ngValue]="null">— producto —</option>
              @for (pr of productos; track pr.id) { <option [ngValue]="pr.id">{{ pr.codigoBarras }} · {{ pr.nombre }}</option> }
            </select>
          </div>
          <button class="btn" (click)="asignar()" [disabled]="posicionId == null || productoId == null">Asignar</button>
        </div>
      }
    </div>

    @if (lineaId) {
      <div class="card">
        <table>
          <thead><tr><th>Posición</th><th>Producto</th><th>Código</th><th></th></tr></thead>
          <tbody>
            @for (m of matriculas; track m.id) {
              <tr>
                <td>{{ m.numeroPosicion }}</td>
                <td>{{ m.productoNombre }}</td>
                <td>{{ m.codigoBarras }}</td>
                <td><button class="btn ghost small" (click)="eliminar(m)">Quitar</button></td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="muted">Sin productos matriculados en esta línea.</td></tr>
            }
          </tbody>
        </table>
      </div>
    }
  `,
})
export class MatriculacionComponent implements OnInit {
  lineas: Linea[] = [];
  productos: Producto[] = [];
  posiciones: Posicion[] = [];
  matriculas: Matricula[] = [];
  lineaId: number | null = null;
  posicionId: number | null = null;
  productoId: number | null = null;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.lineas().subscribe((l) => (this.lineas = l));
    this.api.productos().subscribe((p) => (this.productos = p));
  }

  onLinea(): void {
    this.posicionId = null;
    this.productoId = null;
    if (this.lineaId == null) { this.posiciones = []; this.matriculas = []; return; }
    this.api.posiciones(this.lineaId).subscribe((p) => (this.posiciones = p));
    this.recargarMatriculas();
  }

  recargarMatriculas(): void {
    if (this.lineaId != null) {
      this.api.matriculas(this.lineaId).subscribe((m) => (this.matriculas = m));
    }
  }

  asignar(): void {
    this.error = '';
    this.api.asignarMatricula(this.posicionId!, this.productoId!).subscribe({
      next: () => { this.posicionId = null; this.productoId = null; this.recargarMatriculas(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  eliminar(m: Matricula): void {
    this.api.eliminarMatricula(m.id).subscribe({
      next: () => this.recargarMatriculas(),
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }
}
