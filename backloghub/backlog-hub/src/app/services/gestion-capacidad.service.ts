import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  GestionCapacidad,
  ResumenCapacidadRol
} from '../core/models/gestion-capacidad.model';

import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class GestionCapacidadService {

  // =========================================================
  // API
  // =========================================================

  private readonly apiUrl =
    `${environment.apiUrl}/gestion-capacidad`;

  constructor(
    private readonly http: HttpClient
  ) {}

  // =========================================================
  // DETALLE COMPLETO DEL PERIODO
  // =========================================================
  //
  // GET:
  // /api/gestion-capacidad/periodo/SP5
  //
  // Devuelve capacidad individual por persona.
  // =========================================================

  obtenerPorPeriodo(
    periodo: string
  ): Observable<GestionCapacidad[]> {

    return this.http.get<GestionCapacidad[]>(
      `${this.apiUrl}/periodo/${encodeURIComponent(periodo)}`
    );
  }

  // =========================================================
  // DETALLE DE UNA PERSONA
  // =========================================================
  //
  // GET:
  // /api/gestion-capacidad/talento/1/periodo/SP5
  //
  // =========================================================

  obtenerPorTalentoYPeriodo(
    talentoId: number,
    periodo: string
  ): Observable<GestionCapacidad> {

    return this.http.get<GestionCapacidad>(
      `${this.apiUrl}/talento/${talentoId}/periodo/${encodeURIComponent(periodo)}`
    );
  }

  // =========================================================
  // RESUMEN EJECUTIVO POR ROL
  // =========================================================
  //
  // GET:
  // /api/gestion-capacidad/periodo/SP5/resumen-roles
  //
  // Este endpoint será uno de los principales del dashboard.
  // =========================================================

  obtenerResumenRoles(
    periodo: string
  ): Observable<ResumenCapacidadRol[]> {

    return this.http.get<ResumenCapacidadRol[]>(
      `${this.apiUrl}/periodo/${encodeURIComponent(periodo)}/resumen-roles`
    );
  }
}