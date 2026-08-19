import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="login-wrap">
      <div class="card login-card">
        <div class="brand">
          <svg viewBox="0 0 120 120" width="56" height="56" aria-hidden="true">
            <defs><linearGradient id="lg" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0" stop-color="#0891b2"/><stop offset="1" stop-color="#4f46e5"/>
            </linearGradient></defs>
            <rect width="120" height="120" rx="27" fill="url(#lg)"/>
            <path d="M42,42 V66 A18,18 0 0 0 78,66 V42" fill="none" stroke="#fff" stroke-width="13" stroke-linecap="round" stroke-linejoin="round"/>
            <rect x="49" y="14" width="22" height="22" rx="6" fill="#f59e0b"/>
            <path d="M54,25 L58.5,29.5 L67,19" fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <h1>PickU</h1>
          <p class="muted">Consola de picking</p>
        </div>

        <form (ngSubmit)="submit()">
          <div class="field">
            <label for="u">Usuario</label>
            <input id="u" name="u" [(ngModel)]="username" autocomplete="username" required>
          </div>
          <div class="field">
            <label for="p">Contraseña</label>
            <input id="p" name="p" type="password" [(ngModel)]="password" autocomplete="current-password" required>
          </div>
          @if (error) { <div class="alert error">{{ error }}</div> }
          <button class="btn" style="width:100%; justify-content:center" [disabled]="loading">
            {{ loading ? 'Ingresando…' : 'Ingresar' }}
          </button>
        </form>
        <p class="muted" style="margin-top:14px; font-size:12px">
          ¿Olvidaste tu contraseña? Pídele a tu administrador que la restablezca.
        </p>
      </div>
    </div>
  `,
  styles: [`
    .login-wrap { min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 20px; }
    .login-card { width: 100%; max-width: 360px; }
    .brand { text-align: center; margin-bottom: 18px; }
    .brand h1 { margin: 8px 0 0; }
  `],
})
export class LoginComponent {
  username = '';
  password = '';
  error = '';
  loading = false;

  constructor(private auth: AuthService, private router: Router) {}

  submit(): void {
    this.loading = true;
    this.error = '';
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigate(['/']),
      error: (e) => {
        this.error = e?.error?.message || 'No se pudo iniciar sesión.';
        this.loading = false;
      },
    });
  }
}
