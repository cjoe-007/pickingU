import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Linea, Posicion } from '../../core/models';

@Component({
  selector: 'app-lineas',
  standalone: true,
  imports: [FormsModule],
  template: `
    <p class="muted">Líneas y posiciones son <strong>por sede</strong>. La línea 1 es la <em>base</em>;
      las demás son <em>espejo</em> e idénticas (heredan posiciones y matrícula de la base).</p>
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>¿Cuántas líneas tiene la sede?</h3>
      <div class="row">
        <input type="number" min="1" [(ngModel)]="cantLineas" style="width:120px">
        <button class="btn" (click)="generarLineas()" [disabled]="!cantLineas">Aplicar</button>
        <span class="muted">Crea 1 base + (n−1) espejos. Reducir quita espejos sobrantes.</span>
      </div>
    </div>

    <div class="card">
      <div class="card-head">
        <h3 style="margin:0">Líneas de la sede</h3>
        @if (lineas.length) {
          <button class="btn ghost small" (click)="imprimirCodigos()">🖨️ Imprimir códigos</button>
        }
      </div>
      <table>
        <thead><tr><th>#</th><th>Tipo</th><th>Código de barras</th><th>Posiciones</th></tr></thead>
        <tbody>
          @for (l of lineas; track l.id) {
            <tr>
              <td>{{ l.numero }}</td>
              <td>{{ l.esBase ? 'BASE' : 'Espejo' }}</td>
              <td><code>{{ l.codigoBarras }}</code></td>
              <td>{{ l.totalPosiciones }}</td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="muted">Sin líneas. Define la cantidad arriba.</td></tr>
          }
        </tbody>
      </table>
      <p class="muted" style="font-size:12px">Imprime los códigos, pégalos en cada pasillo y el pickeador los escanea para empezar.</p>
    </div>

    <div class="card">
      <h3>¿Cuántas posiciones tiene la línea?</h3>
      <p class="muted">Se definen sobre la base y valen para todas las líneas de la sede.</p>
      <div class="row">
        <input type="number" min="0" [(ngModel)]="cantPosiciones" style="width:120px" [disabled]="!tieneBase">
        <button class="btn" (click)="generarPosiciones()" [disabled]="!tieneBase">Aplicar</button>
      </div>
      @if (posiciones.length) {
        <div class="chips">
          @for (p of posiciones; track p.id) { <span class="chip">Pos {{ p.numero }}</span> }
        </div>
      }
    </div>
  `,
  styles: [`
    .row { display: flex; align-items: center; gap: 10px; flex-wrap: wrap; }
    .card-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
    .chips { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 12px; }
    .chip { background: var(--surface-2); border: 1px solid var(--border); border-radius: 999px;
      padding: 3px 10px; font-size: 13px; }
    code { font-size: 12px; }
  `],
})
export class LineasComponent implements OnInit {
  lineas: Linea[] = [];
  posiciones: Posicion[] = [];
  cantLineas: number | null = null;
  cantPosiciones: number | null = null;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  get tieneBase(): boolean { return this.lineas.some((l) => l.esBase); }

  cargar(): void {
    this.api.lineas().subscribe({
      next: (l) => {
        this.lineas = l;
        this.cantLineas = l.length || null;
        if (this.tieneBase) { this.cargarPosiciones(); }
      },
      error: (e) => (this.error = e?.error?.message || 'No se pudieron cargar las líneas (¿elegiste sede?).'),
    });
  }

  cargarPosiciones(): void {
    this.api.posiciones().subscribe({
      next: (p) => { this.posiciones = p; this.cantPosiciones = p.length; },
      error: () => { this.posiciones = []; },
    });
  }

  generarLineas(): void {
    this.error = '';
    this.api.generarLineas(this.cantLineas!).subscribe({
      next: (l) => { this.lineas = l; if (this.tieneBase) { this.cargarPosiciones(); } },
      error: (e) => (this.error = e?.error?.message || 'Error al generar líneas.'),
    });
  }

  generarPosiciones(): void {
    this.error = '';
    this.api.generarPosiciones(this.cantPosiciones ?? 0).subscribe({
      next: (p) => { this.posiciones = p; this.cantPosiciones = p.length; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al generar posiciones.'),
    });
  }

  imprimirCodigos(): void {
    this.error = '';
    this.api.lineaCodigosPdf().subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => URL.revokeObjectURL(url), 60000);
      },
      error: (e) => (this.error = e?.error?.message || 'Error al generar el PDF.'),
    });
  }
}
