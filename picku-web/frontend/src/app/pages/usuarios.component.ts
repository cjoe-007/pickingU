import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../core/api.service';
import { ROLES, UsuarioResponse } from '../core/models';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [FormsModule],
  template: `
    <h2>Usuarios</h2>
    @if (msg) { <div class="alert ok">{{ msg }}</div> }
    @if (error) { <div class="alert error">{{ error }}</div> }

    <div class="card">
      <h3>{{ editMode ? 'Editar usuario' : 'Nuevo usuario' }}</h3>
      <div class="row">
        <div class="field" style="width:200px; margin:0">
          <label>Usuario</label>
          <input [(ngModel)]="f.username" [disabled]="editMode" placeholder="jperez">
        </div>
        <div class="field" style="flex:1; min-width:200px; margin:0">
          <label>Nombre completo</label>
          <input [(ngModel)]="f.nombreCompleto" placeholder="Juan Pérez">
        </div>
        <div class="field" style="width:220px; margin:0">
          <label>{{ editMode ? 'Nueva contraseña (opcional)' : 'Contraseña' }}</label>
          <input type="password" [(ngModel)]="f.password" placeholder="••••••">
        </div>
      </div>

      <div class="field" style="margin-top:12px">
        <label>Roles</label>
        <div class="row" style="gap:16px">
          @for (r of roles; track r) {
            <label style="display:flex; align-items:center; gap:6px; font-weight:600; color:var(--text)">
              <input type="checkbox" style="width:auto" [(ngModel)]="f.roles[r]" [ngModelOptions]="{standalone:true}"> {{ r }}
            </label>
          }
        </div>
      </div>

      @if (editMode) {
        <label style="display:flex; align-items:center; gap:6px; margin-top:8px; font-weight:600; color:var(--text)">
          <input type="checkbox" style="width:auto" [(ngModel)]="f.activo" [ngModelOptions]="{standalone:true}"> Activo
        </label>
      }

      <div class="row" style="margin-top:14px">
        <button class="btn" (click)="guardar()">{{ editMode ? 'Guardar cambios' : 'Crear usuario' }}</button>
        @if (editMode) { <button class="btn ghost" (click)="nuevo()">Cancelar</button> }
      </div>
    </div>

    <div class="card">
      <table>
        <thead>
          <tr><th>Nombre</th><th>Usuario</th><th>Roles</th><th>Estado</th><th></th></tr>
        </thead>
        <tbody>
          @for (u of usuarios; track u.id) {
            <tr>
              <td>{{ u.nombreCompleto }}</td>
              <td>{{ u.username }}</td>
              <td>{{ u.perfiles.join(', ') }}</td>
              <td>
                <span class="badge" [style.color]="u.activo ? 'var(--ok)' : 'var(--danger)'"
                      [style.border-color]="u.activo ? 'var(--ok)' : 'var(--danger)'">
                  {{ u.activo ? 'Activo' : 'Inactivo' }}
                </span>
              </td>
              <td style="white-space:nowrap">
                <button class="btn ghost small" (click)="editar(u)">Editar</button>
                @if (u.activo) {
                  <button class="btn ghost small" (click)="cambiarActivo(u, false)">Desactivar</button>
                } @else {
                  <button class="btn ghost small" (click)="cambiarActivo(u, true)">Activar</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="muted">Sin usuarios.</td></tr>
          }
        </tbody>
      </table>
      <p class="muted" style="margin-top:8px">
        Para <strong>restablecer una contraseña</strong>: pulsa <em>Editar</em> sobre el usuario y escribe la nueva contraseña.
      </p>
    </div>
  `,
})
export class UsuariosComponent implements OnInit {
  roles = ROLES;
  usuarios: UsuarioResponse[] = [];
  editMode = false;
  error = '';
  msg = '';

  f: { id: number | null; username: string; nombreCompleto: string; password: string; activo: boolean; roles: Record<string, boolean> } =
    this.formVacio();

  constructor(private api: ApiService) {}

  ngOnInit(): void {
    this.cargar();
  }

  private formVacio() {
    const roles: Record<string, boolean> = {};
    ROLES.forEach((r) => (roles[r] = false));
    return { id: null as number | null, username: '', nombreCompleto: '', password: '', activo: true, roles };
  }

  cargar(): void {
    this.api.usuarios().subscribe((u) => (this.usuarios = u));
  }

  nuevo(): void {
    this.editMode = false;
    this.f = this.formVacio();
    this.error = '';
  }

  editar(u: UsuarioResponse): void {
    this.editMode = true;
    this.error = '';
    const roles: Record<string, boolean> = {};
    ROLES.forEach((r) => (roles[r] = u.perfiles.includes(r)));
    this.f = { id: u.id, username: u.username, nombreCompleto: u.nombreCompleto, password: '', activo: u.activo, roles };
  }

  private perfilesSel(): string[] {
    return ROLES.filter((r) => this.f.roles[r]);
  }

  guardar(): void {
    this.error = '';
    const perfiles = this.perfilesSel();
    if (!perfiles.length) { this.error = 'Selecciona al menos un rol.'; return; }

    if (this.editMode && this.f.id != null) {
      this.api.actualizarUsuario(this.f.id, {
        nombreCompleto: this.f.nombreCompleto,
        perfiles,
        activo: this.f.activo,
        password: this.f.password ? this.f.password : null,
      }).subscribe({
        next: () => { this.msg = 'Usuario actualizado.'; this.nuevo(); this.cargar(); },
        error: (e) => (this.error = e?.error?.message || 'Error al actualizar.'),
      });
    } else {
      this.api.crearUsuario({
        username: this.f.username,
        password: this.f.password,
        nombreCompleto: this.f.nombreCompleto,
        perfiles,
      }).subscribe({
        next: () => { this.msg = 'Usuario creado.'; this.nuevo(); this.cargar(); },
        error: (e) => (this.error = e?.error?.message || 'Error al crear.'),
      });
    }
  }

  cambiarActivo(u: UsuarioResponse, activo: boolean): void {
    const op = activo ? this.api.activarUsuario(u.id) : this.api.desactivarUsuario(u.id);
    op.subscribe({ next: () => this.cargar(), error: (e) => (this.error = e?.error?.message || 'Error.') });
  }
}
