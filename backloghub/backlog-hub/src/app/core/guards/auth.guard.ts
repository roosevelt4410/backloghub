import { inject } from '@angular/core';
import {
  CanActivateFn,
  Router
} from '@angular/router';

import { AuthService } from '../../services/auth.service';

export const authGuard: CanActivateFn = () => {

  const authService = inject(AuthService);
  const router = inject(Router);

  // =========================================================
  // VALIDAR SI EXISTE SESIÓN
  // =========================================================

  if (authService.estaAutenticado()) {
    return true;
  }

  // =========================================================
  // SIN TOKEN -> LOGIN
  // =========================================================

  return router.createUrlTree([
    '/login'
  ]);
};