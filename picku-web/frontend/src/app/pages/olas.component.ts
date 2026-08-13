import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';
import { Ola } from '../core/models';

@Component({
  selector: 'app-olas',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Olas</h2>

    <div class="card">
      <h3>Nueva ola</h3>
      <div class="row">
        <div class="field" style="flex:1; min-width:180px; margin:0">
          <label>Código</label>
          <input [(ngModel)]="codigo" placeholder="OLA-001">
        </div>
        <div class="field" style="width:200px; margin:0">
          <label>Método</label>
          <select [(ngModel)]="metodo">
            <option value="CART">Cart Picking</option>
            <option value="PICK_AND_PASS">Pick &amp; Pass</option>
          </select>
        </div>
        <button class="btn" (click)="crear()" [disabled]="!codigo">Crear</button>
      </div>
      @if (error) { <div class="alert error">{{ error }}</div> }
    </div>

    <div class="card">
      <table>
        <thead>
          <tr><th>Código</th><th>Método</th><th>Estado</th><th>Líneas</th><th></th></tr>
        </thead>
        <tbody>
          @for (o of olas; track o.id) {
            <tr>
              <td><strong>{{ o.codigo }}</strong></td>
              <td>{{ o.metodo }}</td>
              <td><span class="badge">{{ o.estado }}</span></td>
              <td>{{ o.lineas.length }}</td>
              <td><a class="btn ghost small" [routerLink]="['/olas', o.id, 'matricula']">Matricular</a></td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Aún no hay olas.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class OlasComponent implements OnInit {
  olas: Ola[] = [];
  codigo = '';
  metodo = 'CART';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.api.olas().subscribe((o) => (this.olas = o));
  }

  crear(): void {
    this.error = '';
    this.api.crearOla(this.codigo, this.metodo).subscribe({
      next: () => { this.codigo = ''; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al crear la ola.'),
    });
  }
}
