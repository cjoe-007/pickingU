import { Injectable, signal } from '@angular/core';
import { Sede } from './models';

const SEDE_KEY = 'picku_sede';

/**
 * Sede actual del usuario (Admin/Pesador la eligen). Se persiste y se envía en
 * cada request como header X-Sede-Id (ver auth.interceptor).
 */
@Injectable({ providedIn: 'root' })
export class SedeService {

  /** Sede seleccionada; null si aún no eligió (o es SUPER_ADMIN). */
  readonly actual = signal<Sede | null>(this.leer());

  seleccionar(sede: Sede | null): void {
    if (sede) {
      localStorage.setItem(SEDE_KEY, JSON.stringify(sede));
    } else {
      localStorage.removeItem(SEDE_KEY);
    }
    this.actual.set(sede);
  }

  get id(): number | null {
    return this.actual()?.id ?? null;
  }

  static currentId(): number | null {
    const s = localStorage.getItem(SEDE_KEY);
    return s ? (JSON.parse(s) as Sede).id : null;
  }

  private leer(): Sede | null {
    const s = localStorage.getItem(SEDE_KEY);
    return s ? (JSON.parse(s) as Sede) : null;
  }
}
