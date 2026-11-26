
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

// =========================================================
// MODELOS
// =========================================================

export interface Catalogo {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string | null;
  administrable: boolean;
  activo: boolean;
  orden: number;
  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface CatalogoValor {
  id: number;
  catalogoId: number;
  codigo: string;
  nombre: string;
  orden: number;
  activo: boolean;
  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface CatalogoValorRequest {
  codigo: string;
  nombre: string;
  orden: number;
  activo: boolean;
}

// =========================================================
// SERVICIO DE CATÁLOGOS
// =========================================================

@Injectable({
  providedIn: 'root'
})
export class CatalogosService {

  private readonly http = inject(HttpClient);

  // Utiliza la misma configuración del backend
  // que el resto de Backlog Hub.
  private readonly apiUrl =
    `${environment.apiUrl}/catalogos`;

  // =======================================================
  // CONSULTAR CATÁLOGOS
  // =======================================================

  listarCatalogos(): Observable<Catalogo[]> {
    return this.http.get<Catalogo[]>(
      this.apiUrl
    );
  }

  // =======================================================
  // CONSULTAR VALORES DE UN CATÁLOGO
  // =======================================================

  listarValores(
    codigo: string
  ): Observable<CatalogoValor[]> {

    return this.http.get<CatalogoValor[]>(
      `${this.apiUrl}/${encodeURIComponent(codigo)}/valores`
    );
  }

  // =======================================================
  // CREAR VALOR
  // =======================================================

  crearValor(
    codigo: string,
    request: CatalogoValorRequest
  ): Observable<CatalogoValor> {

    return this.http.post<CatalogoValor>(
      `${this.apiUrl}/${encodeURIComponent(codigo)}/valores`,
      request
    );
  }

  // =======================================================
  // ACTUALIZAR VALOR
  // =======================================================

  actualizarValor(
    codigo: string,
    id: number,
    request: CatalogoValorRequest
  ): Observable<CatalogoValor> {

    return this.http.put<CatalogoValor>(
      `${this.apiUrl}/${encodeURIComponent(codigo)}/valores/${id}`,
      request
    );
  }

  // =======================================================
  // ACTIVAR / DESACTIVAR VALOR
  // =======================================================

  cambiarEstado(
    codigo: string,
    id: number,
    activo: boolean
  ): Observable<CatalogoValor> {

    return this.http.patch<CatalogoValor>(
      `${this.apiUrl}/${encodeURIComponent(codigo)}/valores/${id}/estado`,
      { activo }
    );
  }
}
