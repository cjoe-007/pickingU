import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const token = localStorage.getItem('picku_token');
  const headers: Record<string, string> = {};
  if (token) { headers['Authorization'] = `Bearer ${token}`; }
  const sede = localStorage.getItem('picku_sede');
  if (sede) { headers['X-Sede-Id'] = String((JSON.parse(sede) as { id: number }).id); }
  const authReq = Object.keys(headers).length ? req.clone({ setHeaders: headers }) : req;

  return next(authReq).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401) {
        localStorage.removeItem('picku_token');
        localStorage.removeItem('picku_user');
        router.navigate(['/login']);
      }
      return throwError(() => err);
    }),
  );
};
