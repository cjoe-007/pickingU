import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [RouterLink],
  template: `
    <h2>Dashboard</h2>
    <div class="grid">
      <div class="card stat">
        <div class="num">{{ olas }}</div>
        <div class="muted">Olas</div>
        <a routerLink="/olas" class="muted">Ver olas →</a>
      </div>
      <div class="card stat">
        <div class="num">{{ pedidosSinOla }}</div>
        <div class="muted">Pedidos sin asignar</div>
        <a routerLink="/importar" class="muted">Importar más →</a>
      </div>
    </div>
  `,
  styles: [`
    .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; }
    .stat .num { font-size: 40px; font-weight: 800; color: var(--primary); }
  `],
})
export class DashboardComponent implements OnInit {
  olas = 0;
  pedidosSinOla = 0;

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.api.olas().subscribe((o) => (this.olas = o.length));
    this.api.pedidos({ sinOla: true }).subscribe((p) => (this.pedidosSinOla = p.length));
  }
}
