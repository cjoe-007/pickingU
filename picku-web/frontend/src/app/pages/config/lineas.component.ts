import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { Linea, Posicion } from '../../core/models';

@Component({
  selector: 'app-lineas',
  standalone: true,
  imports: [FormsModule],
  template: `
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="grid2">
      <div class="card">
        <h3>Líneas</h3>
        <div class="row">
          <div class="field" style="width:120px; margin:0">
            <label>Número</label>
            <input type="number" [(ngModel)]="nuevoNumero">
          </div>
          <button class="btn" (click)="crearLinea()" [disabled]="!nuevoNumero">Agregar</button>
        </div>
        <div class="row" style="margin-top:8px">
          <div class="field" style="width:120px; margin:0">
            <label>Generar 1..N</label>
            <input type="number" [(ngModel)]="hastaLineas">
          </div>
          <button class="btn ghost" (click)="generarLineas()" [disabled]="!hastaLineas">Generar</button>
        </div>

        <table style="margin-top:14px">
          <thead><tr><th>Línea</th><th>Posiciones</th><th></th></tr></thead>
          <tbody>
            @for (l of lineas; track l.id) {
              <tr [class.sel]="l.id === selected?.id">
                <td><strong>{{ l.numero }}</strong></td>
                <td>{{ l.totalPosiciones }}</td>
                <td style="white-space:nowrap">
                  <button class="btn ghost small" (click)="ver(l)">Posiciones</button>
                  <button class="btn ghost small" (click)="eliminarLinea(l)">Eliminar</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="3" class="muted">Aún no hay líneas.</td></tr>
            }
          </tbody>
        </table>
      </div>

      <div class="card">
        @if (selected) {
          <h3>Posiciones · Línea {{ selected.numero }}</h3>
          <div class="row">
            <div class="field" style="width:120px; margin:0">
              <label>Número</label>
              <input type="number" [(ngModel)]="nuevaPos">
            </div>
            <button class="btn" (click)="crearPos()" [disabled]="!nuevaPos">Agregar</button>
          </div>
          <div class="row" style="margin-top:8px">
            <div class="field" style="width:120px; margin:0">
              <label>Generar 1..N</label>
              <input type="number" [(ngModel)]="hastaPos">
            </div>
            <button class="btn ghost" (click)="generarPos()" [disabled]="!hastaPos">Generar</button>
          </div>

          <table style="margin-top:14px">
            <thead><tr><th>Posición</th><th></th></tr></thead>
            <tbody>
              @for (p of posiciones; track p.id) {
                <tr>
                  <td>{{ p.numero }}</td>
                  <td><button class="btn ghost small" (click)="eliminarPos(p)">Eliminar</button></td>
                </tr>
              } @empty {
                <tr><td colspan="2" class="muted">Sin posiciones.</td></tr>
              }
            </tbody>
          </table>
        } @else {
          <p class="muted">Selecciona una línea (botón «Posiciones») para configurar sus posiciones.</p>
        }
      </div>
    </div>
  `,
  styles: [`
    .grid2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
    @media (max-width: 760px) { .grid2 { grid-template-columns: 1fr; } }
    tr.sel { outline: 2px solid var(--primary); }
  `],
})
export class LineasComponent implements OnInit {
  lineas: Linea[] = [];
  posiciones: Posicion[] = [];
  selected: Linea | null = null;
  nuevoNumero: number | null = null;
  hastaLineas: number | null = null;
  nuevaPos: number | null = null;
  hastaPos: number | null = null;
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void { this.cargar(); }

  cargar(): void { this.api.lineas().subscribe((l) => (this.lineas = l)); }

  crearLinea(): void {
    this.error = '';
    this.api.crearLinea(this.nuevoNumero!).subscribe({
      next: () => { this.nuevoNumero = null; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  generarLineas(): void {
    this.error = '';
    this.api.generarLineas(this.hastaLineas!).subscribe({
      next: (l) => { this.lineas = l; this.hastaLineas = null; },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  eliminarLinea(l: Linea): void {
    this.api.eliminarLinea(l.id).subscribe({
      next: () => { if (this.selected?.id === l.id) { this.selected = null; this.posiciones = []; } this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  ver(l: Linea): void { this.selected = l; this.cargarPos(); }

  cargarPos(): void {
    if (this.selected) { this.api.posiciones(this.selected.id).subscribe((p) => (this.posiciones = p)); }
  }

  crearPos(): void {
    this.error = '';
    this.api.crearPosicion(this.selected!.id, this.nuevaPos!).subscribe({
      next: () => { this.nuevaPos = null; this.cargarPos(); this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  generarPos(): void {
    this.error = '';
    this.api.generarPosiciones(this.selected!.id, this.hastaPos!).subscribe({
      next: (p) => { this.posiciones = p; this.hastaPos = null; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }

  eliminarPos(p: Posicion): void {
    this.api.eliminarPosicion(p.id).subscribe({
      next: () => { this.cargarPos(); this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error.'),
    });
  }
}
