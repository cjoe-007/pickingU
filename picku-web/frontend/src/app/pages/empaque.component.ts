import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { EmpaquePedido } from '../core/models';

@Component({
  selector: 'app-empaque',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Empaque</h2>
    @if (msg) { <div class="alert ok">{{ msg }}</div> }
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <p class="muted">Órdenes completadas/parciales listas para pesar, cerrar e imprimir la lista de empaque.</p>
      <table>
        <thead>
          <tr><th>Orden</th><th>Cliente</th><th>Estado</th><th>Items</th><th>Peso (kg)</th><th>Bultos</th><th></th></tr>
        </thead>
        <tbody>
          @for (p of pedidos; track p.id) {
            <tr>
              <td><strong>{{ p.numeroOrden }}</strong></td>
              <td>{{ p.cliente || '—' }}</td>
              <td><span class="badge">{{ p.estado }}</span></td>
              <td>{{ p.items }}</td>
              <td style="width:110px"><input type="number" step="0.001" [(ngModel)]="peso[p.id]" [ngModelOptions]="{standalone:true}"></td>
              <td style="width:90px"><input type="number" [(ngModel)]="bultos[p.id]" [ngModelOptions]="{standalone:true}"></td>
              <td style="white-space:nowrap">
                <button class="btn small" (click)="cerrar(p.id)">Cerrar</button>
                <button class="btn ghost small" (click)="imprimir(p.id)">Lista de empaque</button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="7" class="muted">No hay órdenes pendientes de empaque.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `,
})
export class EmpaqueComponent implements OnInit {
  pedidos: EmpaquePedido[] = [];
  peso: { [id: number]: number | null } = {};
  bultos: { [id: number]: number | null } = {};
  msg = '';
  error = '';

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.api.empaquePendientes().subscribe((p) => (this.pedidos = p));
  }

  cerrar(id: number): void {
    this.error = '';
    this.api.empaqueCerrar(id, this.peso[id] ?? null, this.bultos[id] ?? null).subscribe({
      next: () => { this.msg = 'Orden cerrada (empacada).'; this.cargar(); },
      error: (e) => (this.error = e?.error?.message || 'Error al cerrar.'),
    });
  }

  imprimir(id: number): void {
    this.api.packingListPdf(id).subscribe((blob) => {
      const url = URL.createObjectURL(blob);
      window.open(url, '_blank');
    });
  }
}
