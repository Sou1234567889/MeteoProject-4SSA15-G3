
import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { from, switchMap, catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);

  const url = new URL(req.url, window.location.origin);

  const isApi =
    url.pathname.startsWith('/api/') &&
    (
      url.origin === window.location.origin ||
      url.origin === 'http://localhost:8085'
    );

  if (!isApi || !authService.isAuthenticated()) {
    return next(req);
  }

  return from(authService.refreshToken()).pipe(

    catchError(error => {
      return throwError(() => error);
    }),

    switchMap(() => {

      const token = authService.getToken();

      if (!token) {
        return throwError(() =>
          new Error('Token JWT indisponible')
        );
      }

      const authRequest = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });

      return next(authRequest);
    })
  );
};
