import { Component } from '@angular/core';
import { ApiService } from '../core/api.service';
import { ImportacionResultado } from '../core/models';

@Component({
  selector: 'app-importar',
  standalone: true,
  imports: [],
  template: `
    <h2>Importar pedidos (Excel)</h2>
    <div class="card">
      <p class="muted">
        Archivo <strong>.xlsx</strong>. Columnas esperadas (fila 1 = cabecera):
        <code>Orden · CodProducto · Nombre · Cantidad</code>.
      </p>
      <div class="row">
        <input type="file" accept=".xlsx" (change)="onFile($event)" style="max-width: 360px">
        <button class="btn" (click)="subir()" [disabled]="!file || loading">
          {{ loading ? 'Procesando…' : 'Importar' }}
        </button>
      </div>
      @if (error) { <div class="alert error">{{ error }}</div> }
    </div>

    @if (result) {
      <div class="card">
        <h3>Resultado</h3>
        <p>
          <span class="badge">Registros: {{ result.totalRegistros }}</span>
          <span class="badge" style="color:var(--ok);border-color:var(--ok)">OK: {{ result.totalOk }}</span>
          <span class="badge" style="color:var(--danger);border-color:var(--danger)">Errores: {{ result.totalError }}</span>
          <span class="badge">Estado: {{ result.estado }}</span>
        </p>
        @if (result.errores.length) {
          <ul class="muted">
            @for (e of result.errores; track e) { <li>{{ e }}</li> }
          </ul>
        }
      </div>
    }
  `,
})
export class ImportarComponent {
  file?: File;
  result?: ImportacionResultado;
  loading = false;
  error = '';

  constructor(private api: ApiService) {}

  onFile(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.file = input.files?.[0];
  }

  subir(): void {
    if (!this.file) { return; }
    this.loading = true;
    this.error = '';
    this.result = undefined;
    this.api.importar(this.file).subscribe({
      next: (r) => { this.result = r; this.loading = false; },
      error: (e) => { this.error = e?.error?.message || 'Error al importar.'; this.loading = false; },
    });
  }
}
