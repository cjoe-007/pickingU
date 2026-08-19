import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-cuenta',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Mi cuenta</h2>

    <div class="card">
      <p><strong>{{ auth.user?.nombreCompleto }}</strong> ({{ auth.user?.username }})</p>
      <p class="muted">Empresa: {{ auth.user?.empresaNombre }} · Roles: {{ auth.user?.perfiles?.join(', ') }}</p>
    </div>

    <div class="card" style="max-width:420px">
      <h3>Cambiar contraseña</h3>
      @if (msg) { <div class="alert ok">{{ msg }}</div> }
      @if (error) { <div class="alert error">{{ error }}</div> }
      <div class="field">
        <label>Contraseña actual</label>
        <input type="password" [(ngModel)]="actual">
      </div>
      <div class="field">
        <label>Nueva contraseña</label>
        <input type="password" [(ngModel)]="nueva">
      </div>
      <div class="field">
        <label>Repetir nueva contraseña</label>
        <input type="password" [(ngModel)]="confirmar">
      </div>
      <button class="btn" (click)="guardar()" [disabled]="loading">
        {{ loading ? 'Guardando…' : 'Cambiar contraseña' }}
      </button>
    </div>
  `,
})
export class CuentaComponent {
  actual = '';
  nueva = '';
  confirmar = '';
  msg = '';
  error = '';
  loading = false;

  constructor(public auth: AuthService) {}

  guardar(): void {
    this.error = '';
    this.msg = '';
    if (!this.actual || !this.nueva) { this.error = 'Completa los campos.'; return; }
    if (this.nueva !== this.confirmar) { this.error = 'Las contraseñas nuevas no coinciden.'; return; }
    this.loading = true;
    this.auth.cambiarPassword(this.actual, this.nueva).subscribe({
      next: () => { this.msg = 'Contraseña actualizada.'; this.actual = this.nueva = this.confirmar = ''; this.loading = false; },
      error: (e) => { this.error = e?.error?.message || 'No se pudo cambiar.'; this.loading = false; },
    });
  }
}
