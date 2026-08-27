import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ThemeService } from '../core/theme.service';
import { ApiService } from '../core/api.service';
import { SedeService } from '../core/sede.service';
import { Sede } from '../core/models';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule],
  template: `
    <header class="topbar">
      <div class="left">
        <svg viewBox="0 0 120 120" width="30" height="30" aria-hidden="true">
          <defs><linearGradient id="tg" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="#0891b2"/><stop offset="1" stop-color="#4f46e5"/>
          </linearGradient></defs>
          <rect width="120" height="120" rx="27" fill="url(#tg)"/>
          <path d="M42,42 V66 A18,18 0 0 0 78,66 V42" fill="none" stroke="#fff" stroke-width="13" stroke-linecap="round" stroke-linejoin="round"/>
          <rect x="49" y="14" width="22" height="22" rx="6" fill="#f59e0b"/>
          <path d="M54,25 L58.5,29.5 L67,19" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <strong>PickU</strong>
        @if (esSuperAdmin) {
          <span class="empresa super">Super Admin</span>
        } @else {
          <span class="empresa">{{ auth.user?.empresaNombre }}</span>
        }
        <nav>
          @if (esSuperAdmin) {
            <a routerLink="/empresas" routerLinkActive="active">Empresas</a>
          } @else {
            @if (auth.tieneRol('ADMIN')) {
              <a routerLink="/sedes" routerLinkActive="active">Sedes</a>
            }
            @if (auth.tieneRol('ADMIN','MATRICULADOR','PESADOR')) {
              <a routerLink="/config" routerLinkActive="active">Configuración</a>
            }
            @if (auth.tieneRol('ADMIN','PESADOR')) {
              <a routerLink="/olas" routerLinkActive="active">Olas</a>
            }
            @if (auth.tieneRol('ADMIN','PICKEADOR')) {
              <a routerLink="/mi-picking" routerLinkActive="active">Mi picking</a>
            }
            @if (auth.tieneRol('ADMIN','PESADOR')) {
              <a routerLink="/pesaje" routerLinkActive="active">Pesaje</a>
            }
            @if (auth.tieneRol('ADMIN','MATRICULADOR')) {
              <a routerLink="/usuarios" routerLinkActive="active">Usuarios</a>
            }
            @if (auth.tieneRol('ADMIN')) {
              <a routerLink="/auditoria" routerLinkActive="active">Auditoría</a>
            }
          }
          <a routerLink="/cuenta" routerLinkActive="active">Mi cuenta</a>
        </nav>
      </div>
      <div class="right">
        @if (auth.tieneRol('ADMIN','PESADOR','MATRICULADOR') && sedes.length) {
          <select class="sede-sel" [ngModel]="sedeService.id" (ngModelChange)="cambiarSede($event)" title="Sede actual">
            @for (s of sedes; track s.id) {
              <option [ngValue]="s.id">{{ s.nombre }}</option>
            }
          </select>
        }
        <button class="btn ghost small" (click)="theme.toggle()" title="Cambiar tema">
          {{ theme.current === 'dark' ? '☀︎ Claro' : '☾ Oscuro' }}
        </button>
        <span class="muted">{{ auth.user?.nombreCompleto }}</span>
        <button class="btn ghost small" (click)="logout()">Salir</button>
      </div>
    </header>
    <main><router-outlet></router-outlet></main>
  `,
  styles: [`
    .topbar { display: flex; align-items: center; justify-content: space-between;
      padding: 10px 20px; background: var(--surface); border-bottom: 1px solid var(--border);
      position: sticky; top: 0; z-index: 10; }
    .left { display: flex; align-items: center; gap: 14px; }
    .empresa { font-size: 12px; color: var(--text-soft); border: 1px solid var(--border); padding: 2px 8px; border-radius: 999px; }
    .empresa.super { color: #fff; background: #4f46e5; border-color: #4f46e5; }
    nav { display: flex; gap: 6px; }
    nav a { padding: 7px 12px; border-radius: 8px; color: var(--text-soft); font-weight: 600; font-size: 14px; }
    nav a.active { background: var(--surface-2); color: var(--text); }
    .right { display: flex; align-items: center; gap: 12px; }
    .sede-sel { padding: 6px 10px; border-radius: 8px; border: 1px solid var(--border);
      background: var(--surface-2); color: var(--text); font-weight: 600; font-size: 13px; }
    main { max-width: 1080px; margin: 0 auto; padding: 24px 20px; }
  `],
})
export class ShellComponent implements OnInit {
  sedes: Sede[] = [];

  constructor(
    public auth: AuthService,
    public theme: ThemeService,
    public sedeService: SedeService,
    private api: ApiService,
    private router: Router,
  ) {}

  get esSuperAdmin(): boolean {
    return this.auth.tieneRol('SUPER_ADMIN');
  }

  ngOnInit(): void {
    if (this.esSuperAdmin) { return; }
    this.api.sedes().subscribe((s) => {
      this.sedes = s;
      const actual = this.sedeService.actual();
      // Si no hay sede elegida (o ya no existe/activa), toma la primera activa.
      const vigente = actual && s.some((x) => x.id === actual.id);
      if (!vigente) {
        this.sedeService.seleccionar(s.find((x) => x.activo) ?? s[0] ?? null);
      }
    });
  }

  cambiarSede(id: number): void {
    const sede = this.sedes.find((s) => s.id === id) ?? null;
    this.sedeService.seleccionar(sede);
  }

  logout(): void {
    this.sedeService.seleccionar(null);
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
