import { Component, OnInit } from '@angular/core';
import { ApiService } from '../core/api.service';
import { Faltante, Productividad, ReporteEstado } from '../core/models';

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [],
  template: `
    <div class="row" style="align-items:center">
      <h2 style="flex:1">Reportes</h2>
      <button class="btn" (click)="descargarExcel()">Descargar Excel</button>
    </div>

    <div class="card">
      <h3>Productos por estado</h3>
      <div class="row">
        @for (e of estados; track e.estado) {
          <span class="badge">{{ e.estado }}: <strong>{{ e.cantidad }}</strong></span>
        } @empty {
          <span class="muted">Sin datos.</span>
        }
      </div>
    </div>

    <div class="card">
      <h3>Productividad por pesador</h3>
      <table>
        <thead><tr><th>Pesador</th><th>Movimientos</th><th>Unidades</th></tr></thead>
        <tbody>
          @for (p of productividad; track p.pesador) {
            <tr><td>{{ p.pesador }}</td><td>{{ p.movimientos }}</td><td>{{ p.unidades }}</td></tr>
          } @empty {
            <tr><td colspan="3" class="muted">Sin movimientos aún.</td></tr>
          }
        </tbody>
      </table>
    </div>

    <div class="card">
      <h3>Faltantes</h3>
      <table>
        <thead><tr><th>Orden</th><th>SKU</th><th>Producto</th><th>Solicitada</th><th>Pickeada</th></tr></thead>
        <tbody>
          @for (f of faltantes; track f.numeroOrden + f.sku) {
            <tr>
              <td>{{ f.numeroOrden }}</td><td>{{ f.sku }}</td><td>{{ f.descripcion }}</td>
              <td>{{ f.cantidadSolicitada }}</td><td>{{ f.cantidadPickeada }}</td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Sin faltantes.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class ReportesComponent implements OnInit {
  estados: ReporteEstado[] = [];
  productividad: Productividad[] = [];
  faltantes: Faltante[] = [];

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.reporteEstados().subscribe((e) => (this.estados = e));
    this.api.reporteProductividad().subscribe((p) => (this.productividad = p));
    this.api.reporteFaltantes().subscribe((f) => (this.faltantes = f));
  }

  descargarExcel(): void {
    this.api.reporteExcel().subscribe((blob) => {
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'reporte-picking.xlsx';
      a.click();
      URL.revokeObjectURL(url);
    });
  }
}
