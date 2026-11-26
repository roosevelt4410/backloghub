
import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  ActivatedRoute,
  Router
} from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { AuthService } from '../../services/auth.service';

import {
  ChangeDetectorRef,

} from '@angular/core';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: 'login.html',
  styleUrl: 'login.css'
})
export class Login implements OnInit {

  username = '';
  password = '';

  cargando = false;
  error = '';
  mensajeSesion = '';

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute,
     private cdr: ChangeDetectorRef
  ) {}

  // =========================================================
  // INICIALIZACIÓN
  // =========================================================

  ngOnInit(): void {

    const sesionExpirada =
      this.route.snapshot.queryParamMap.get(
        'sesionExpirada'
      );

    if (sesionExpirada === 'true') {
        this.mensajeSesion = 'Tu sesión ha finalizado.';
    }
  }

  // =========================================================
  // LOGIN
  // =========================================================
ingresar(): void {

  if (this.cargando) {
    return;
  }

  this.error = '';
  this.mensajeSesion = '';

  if (!this.username.trim()) {
    this.error = 'Ingresa tu usuario corporativo.';
    return;
  }

  if (!this.password.trim()) {
    this.error = 'Ingresa tu contraseña.';
    return;
  }

  this.cargando = true;

  this.authService.login(
    this.username.trim(),
    this.password
  ).subscribe({

    next: () => {

      this.cargando = false;
      this.password = '';

      this.cdr.detectChanges();

      void this.router.navigate(
        ['/dashboard'],
        { replaceUrl: true }
      );
    },

    error: (err: HttpErrorResponse) => {

      console.log(
        '[BACKLOG HUB] Error recibido:',
        err.status
      );

      this.cargando = false;

      if (err.status === 401 || err.status === 403) {

        this.error =
          'Verifica que tu usuario y contraseña sean correctos e inténtalo nuevamente.';

      } else if (err.status === 0) {

        this.error =
          'No pudimos conectar con el servicio de autenticación. Inténtalo más tarde.';

      } else {

        this.error =
          'No fue posible iniciar sesión. Inténtalo nuevamente.';

      }

      this.password = '';

      // Forzar actualización visual del componente
      this.cdr.detectChanges();

      console.log(
        '[BACKLOG HUB] Estado actualizado:',
        {
          cargando: this.cargando,
          error: this.error
        }
      );

    }

  });

}
  
}
