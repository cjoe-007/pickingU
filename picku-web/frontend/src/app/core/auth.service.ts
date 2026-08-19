import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { LoginResponse, UsuarioResponse } from './models';

const TOKEN_KEY = 'picku_token';
const USER_KEY = 'picku_user';

@Injectable({ providedIn: 'root' })
export class AuthService {

  constructor(private http: HttpClient) {}

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, { username, password })
      .pipe(tap((r) => {
        localStorage.setItem(TOKEN_KEY, r.accessToken);
        localStorage.setItem(USER_KEY, JSON.stringify(r.usuario));
      }));
  }

  cambiarPassword(actual: string, nueva: string): Observable<void> {
    return this.http.post<void>(`${environment.apiUrl}/auth/cambiar-password`, { actual, nueva });
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  }

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  get user(): UsuarioResponse | null {
    const s = localStorage.getItem(USER_KEY);
    return s ? JSON.parse(s) as UsuarioResponse : null;
  }

  get isLoggedIn(): boolean {
    return !!this.token;
  }

  tieneRol(...roles: string[]): boolean {
    const perfiles = this.user?.perfiles ?? [];
    return roles.some((r) => perfiles.includes(r));
  }
}
