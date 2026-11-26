
import { inject } from '@angular/core';
import {
  HttpErrorResponse,
  HttpInterceptorFn
} from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { AuthService } from '../../services/auth.service';
import { environment } from '../../../environments/environment';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);
  const router = inject(Router);

  // =====================================================
  // IDENTIFICAR PETICIONES DE NUESTRA API
  // =====================================================

  const apiBase = environment.apiUrl.replace(/\/+$/, '');

  const esRutaRelativa =
    req.url === '/api' ||
    req.url.startsWith('/api/');

  const esRutaAbsoluta =
    req.url === apiBase ||
    req.url.startsWith(`${apiBase}/`);

  const esPeticionApi =
    esRutaRelativa || esRutaAbsoluta;

  if (!esPeticionApi) {
    return next(req);
  }

  // =====================================================
  // IDENTIFICAR LOGIN
  // =====================================================

  const esLogin =
    req.url === '/api/auth/login' ||
    req.url === `${apiBase}/auth/login`;

  // =====================================================
  // OBTENER JWT
  // =====================================================

  const token = authService.obtenerToken();

  // =====================================================
  // ADJUNTAR TOKEN
  // =====================================================

  const requestConToken =
    !esLogin && token
      ? req.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`
          }
        })
      : req;

  // =====================================================
  // EJECUTAR SOLICITUD
  // =====================================================

  return next(requestConToken).pipe(

    catchError((error: HttpErrorResponse) => {

      if (error.status === 401 && !esLogin) {

        authService.logout();

        if (!router.url.startsWith('/login')) {

          void router.navigate(['/login'], {
            queryParams: {
              sesionExpirada: 'true'
            }
          });

        }
      }

      return throwError(() => error);

    })

  );

};
