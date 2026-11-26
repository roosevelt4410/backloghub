
import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, timeout } from 'rxjs';

import { DemandaService } from '../../services/demanda.service';

@Component({
  selector: 'app-demanda-consulta',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: 'demanda-consulta.html',
  styleUrl: 'demanda-consulta.css'
})
export class DemandaConsulta {

  private readonly demandaService = inject(DemandaService);
  private readonly router = inject(Router);

  identificador = '';

  readonly consultando = signal(false);
  readonly error = signal('');
  readonly resultado = signal<{
    id: number;
    wo: string;
    titulo: string;
    estado: string;
    faseActual: string;
  } | null>(null);

  consultar(): void {
    const valor = this.identificador.trim();

    if (!/^[1-9]\d*$/.test(valor)) {
      this.error.set(
        'Ingresa un identificador numérico válido.'
      );
      this.resultado.set(null);
      return;
    }

    const id = Number(valor);

    if (!Number.isSafeInteger(id)) {
      this.error.set(
        'El identificador está fuera del rango permitido.'
      );
      return;
    }

    if (this.consultando()) return;

    this.error.set('');
    this.resultado.set(null);
    this.consultando.set(true);

    this.demandaService.consultarSolicitud(id)
      .pipe(
        timeout(15000),
        finalize(() => this.consultando.set(false))
      )
      .subscribe({
        next: solicitud => {
          const datos = solicitud as unknown as
            Record<string, unknown>;

          this.resultado.set({
            id,
            wo: String(datos['wo'] ?? 'Sin WO'),
            titulo: String(
              datos['titulo'] ??
              datos['nombreWo'] ??
              'Solicitud de demanda'
            ),
            estado: String(
              datos['estado'] ?? 'Sin estado'
            ),
            faseActual: String(
              datos['faseActual'] ?? 'No informada'
            )
          });
        },
        error: (err: unknown) => {
          if (err instanceof HttpErrorResponse) {
            switch (err.status) {
              case 0:
                this.error.set(
                  'No fue posible conectar con el backend.'
                );
                break;
              case 401:
                this.error.set(
                  'La sesión ha expirado.'
                );
                break;
              case 403:
                this.error.set(
                  'No tienes permiso para consultar esta solicitud.'
                );
                break;
              case 404:
                this.error.set(
                  'No se encontró una solicitud con ese identificador.'
                );
                break;
              default:
                this.error.set(
                  'No fue posible consultar la solicitud.'
                );
            }
          } else {
            this.error.set(
              'La consulta no pudo completarse.'
            );
          }
        }
      });
  }

  abrirDetalle(): void {
    const solicitud = this.resultado();

    if (!solicitud) return;

    this.router.navigate([
      '/demanda/solicitudes',
      solicitud.id
    ]);
  }

  volver(): void {
    this.router.navigate([
      '/demanda/mi-trabajo'
    ]);
  }
}
