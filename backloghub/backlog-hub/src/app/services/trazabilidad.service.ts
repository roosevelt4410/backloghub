import {
  Injectable,
  inject
} from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

import {
  EtapaIniciativa
} from '../core/models/etapa-iniciativa.model';

import {
  Seguimiento,
  SeguimientoRequest
} from '../core/models/seguimiento.model';

import {
  environment
} from '../../environments/environment';


@Injectable({
  providedIn: 'root'
})
export class TrazabilidadService {

  // =========================================================
  // HTTP
  // =========================================================

  private readonly http =
    inject(HttpClient);


  // =========================================================
  // API
  // =========================================================

  private readonly apiUrl =
    `${environment.apiUrl}/iniciativas`;


  // =========================================================
  // ETAPAS
  // =========================================================

  /**
   * Obtiene todo el historial de etapas de una iniciativa.
   *
   * GET
   * /api/iniciativas/{id}/etapas
   */
  obtenerEtapas(
    iniciativaId: number
  ): Observable<EtapaIniciativa[]> {

    return this.http.get<EtapaIniciativa[]>(
      `${this.apiUrl}/${iniciativaId}/etapas`
    );
  }


  /**
   * Obtiene únicamente la etapa activa.
   *
   * GET
   * /api/iniciativas/{id}/etapas/actual
   */
  obtenerEtapaActual(
    iniciativaId: number
  ): Observable<EtapaIniciativa> {

    return this.http.get<EtapaIniciativa>(
      `${this.apiUrl}/${iniciativaId}/etapas/actual`
    );
  }


  // =========================================================
  // SEGUIMIENTOS
  // =========================================================

  /**
   * Obtiene todos los seguimientos de una iniciativa.
   *
   * GET
   * /api/iniciativas/{id}/seguimientos
   */
  obtenerSeguimientos(
    iniciativaId: number
  ): Observable<Seguimiento[]> {

    return this.http.get<Seguimiento[]>(
      `${this.apiUrl}/${iniciativaId}/seguimientos`
    );
  }


  /**
   * Crea un seguimiento.
   *
   * Si estadoNuevo es diferente al estado actual,
   * Spring Boot realizará la transición de etapa.
   *
   * POST
   * /api/iniciativas/{id}/seguimientos
   */
  crearSeguimiento(
    iniciativaId: number,
    request: SeguimientoRequest
  ): Observable<Seguimiento> {

    return this.http.post<Seguimiento>(
      `${this.apiUrl}/${iniciativaId}/seguimientos`,
      request
    );
  }
}