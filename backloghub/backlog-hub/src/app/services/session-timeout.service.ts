import { AuthService } from './auth.service';

import { Injectable, NgZone, OnDestroy, inject } from '@angular/core';
import { Router } from '@angular/router';



@Injectable({
  providedIn: 'root'
})
export class SessionTimeoutService implements OnDestroy {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly zone = inject(NgZone);

  private readonly CHECK_INTERVAL = 10000;
  private readonly ACTIVITY_THROTTLE = 5000;

  private intervalId?: ReturnType<typeof setInterval>;
  private ultimaActualizacion = 0;
  private iniciado = false;

  private readonly eventos = [
    'pointerdown',
    'keydown',
    'scroll',
    'touchstart'
  ];

  private readonly registrarActividad = (): void => {
  const ahora = Date.now();

  if (!this.authService.estaAutenticado()) {
    this.finalizarSesion();
    return;
  }

  if (
    ahora - this.ultimaActualizacion <
    this.ACTIVITY_THROTTLE
  ) {
    return;
  }

  this.ultimaActualizacion = ahora;
  this.authService.registrarActividad();
};

  private readonly comprobarSesion = (): void => {
    if (!this.authService.estaAutenticado()) {
      this.finalizarSesion();
    }
  };

  iniciar(): void {
    if (this.iniciado) {
      return;
    }

    if (!this.authService.estaAutenticado()) {
      this.finalizarSesion();
      return;
    }

    this.iniciado = true;

    this.zone.runOutsideAngular(() => {
      this.eventos.forEach(evento => {
        window.addEventListener(
          evento,
          this.registrarActividad,
          { passive: true }
        );
      });

      document.addEventListener(
        'visibilitychange',
        this.comprobarSesion
      );

      window.addEventListener(
        'focus',
        this.comprobarSesion
      );

      this.intervalId = setInterval(
        this.comprobarSesion,
        this.CHECK_INTERVAL
      );
    });
  }

  detener(): void {
    if (!this.iniciado) {
      return;
    }

    this.eventos.forEach(evento => {
      window.removeEventListener(
        evento,
        this.registrarActividad
      );
    });

    document.removeEventListener(
      'visibilitychange',
      this.comprobarSesion
    );

    window.removeEventListener(
      'focus',
      this.comprobarSesion
    );

    if (this.intervalId !== undefined) {
      clearInterval(this.intervalId);
      this.intervalId = undefined;
    }

    this.iniciado = false;
  }

  private finalizarSesion(): void {
    this.detener();
    this.authService.logout();

    this.zone.run(() => {
      void this.router.navigate(['/login'], {
        replaceUrl: true,
        queryParams: {
          sesionExpirada: 'true'
        }
      });
    });
  }

  ngOnDestroy(): void {
    this.detener();
  }
}
