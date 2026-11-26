
import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

// =====================================================
// TIPOS
// =====================================================

export type TipoProveedor = 'DESARROLLO' | 'CALIDAD';

export type TipoTarifa = 'UNICA' | 'POR_PERFIL';

// =====================================================
// PROVEEDORES
// =====================================================

export interface Proveedor {
  id: number;
  nombre: string;
  nit: string | null;
  tipo: TipoProveedor;
  capacidadSprintReferencia: number | null;
  activo: boolean;
  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface ProveedorRequest {
  nombre: string;
  nit: string | null;
  tipo: TipoProveedor;
  capacidadSprintReferencia: number | null;
  activo: boolean;
}

// =====================================================
// BOLSAS DE HORAS
// =====================================================

export interface Bolsa {
  id: number;

  proveedorId: number;
  proveedorNombre: string;

  servicioCatalogoValorId: number;
  servicioNombre: string | null;

  direccionId: number;
  direccionNombre: string | null;

  equipoId: number | null;
  equipoNombre: string | null;

  numeroContrato: string | null;

  fechaInicio: string;
  fechaFin: string;

  horasContratadas: number;
  horasEjecutadasIniciales: number;

  tipoTarifa: TipoTarifa;
  tarifaHora: number | null;

  activa: boolean;

  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface BolsaRequest {
  proveedorId: number;

  servicioCatalogoValorId: number;
  direccionId: number;
  equipoId: number | null;

  numeroContrato: string | null;

  fechaInicio: string;
  fechaFin: string;

  horasContratadas: number;
  horasEjecutadasIniciales: number;

  tipoTarifa: TipoTarifa;
  tarifaHora: number | null;

  activa: boolean;
}

// =====================================================
// TARIFAS POR PERFIL
// =====================================================

export interface Tarifa {
  id: number;
  bolsaId: number;

  perfil: string;
  tarifaHora: number;
  activo: boolean;

  fechaCreacion: string;
  fechaActualizacion: string | null;
}

export interface TarifaRequest {
  perfil: string;
  tarifaHora: number;
  activo: boolean;
}

// =====================================================
// EJECUCIONES DE HORAS
// =====================================================

export interface Ejecucion {
  id: number;

  bolsaId: number;

  iniciativaId: number;
  iniciativaNombre: string | null;

  tarifaPerfilId: number | null;
  perfil: string | null;

  fechaEjecucion: string;
  horasEjecutadas: number;

  tarifaHoraAplicada: number;
  valorEjecutado: number;

  observacion: string | null;
  registradoPor: string;

  fechaCreacion: string;
}

export interface EjecucionRequest {
  bolsaId: number;
  iniciativaId: number;

  tarifaPerfilId: number | null;

  fechaEjecucion: string;
  horasEjecutadas: number;

  observacion: string | null;
}

// =====================================================
// RESUMEN DE BOLSA
// =====================================================

export interface ResumenBolsa {
  bolsaId: number;

  horasContratadas: number;
  horasEjecutadasIniciales: number;
  horasEjecutadasRegistradas: number;
  horasEjecutadasTotales: number;

  horasDisponibles: number;
  porcentajeEjecucion: number;

  valorEjecutado: number;
}

// =====================================================
// DETALLE COMPLETO
// =====================================================

export interface DetalleBolsa {
  bolsa: Bolsa;
  resumen: ResumenBolsa;
  tarifas: Tarifa[];
  ejecuciones: Ejecucion[];
}

// =====================================================
// SERVICE
// =====================================================

@Injectable({
  providedIn: 'root'
})
export class ProveedoresService {

  private readonly http = inject(HttpClient);

  private readonly baseUrl =
    `${environment.apiUrl}/proveedores`;

  private readonly bolsasUrl =
    `${this.baseUrl}/bolsas`;

  // ===================================================
  // PROVEEDORES
  // ===================================================

  listarProveedores(): Observable<Proveedor[]> {
    return this.http.get<Proveedor[]>(
      this.baseUrl
    );
  }

  obtenerProveedor(
    id: number
  ): Observable<Proveedor> {
    return this.http.get<Proveedor>(
      `${this.baseUrl}/${id}`
    );
  }

  crearProveedor(
    request: ProveedorRequest
  ): Observable<Proveedor> {
    return this.http.post<Proveedor>(
      this.baseUrl,
      request
    );
  }

  actualizarProveedor(
    id: number,
    request: ProveedorRequest
  ): Observable<Proveedor> {
    return this.http.put<Proveedor>(
      `${this.baseUrl}/${id}`,
      request
    );
  }

  cambiarEstadoProveedor(
    id: number,
    activo: boolean
  ): Observable<Proveedor> {
    return this.http.patch<Proveedor>(
      `${this.baseUrl}/${id}/estado`,
      { activo }
    );
  }

  // ===================================================
  // BOLSAS DE HORAS
  // ===================================================

  listarBolsas(
    proveedorId?: number
  ): Observable<Bolsa[]> {

    let params = new HttpParams();

    if (proveedorId !== undefined && proveedorId !== null) {
      params = params.set(
        'proveedorId',
        String(proveedorId)
      );
    }

    return this.http.get<Bolsa[]>(
      this.bolsasUrl,
      { params }
    );
  }

  obtenerBolsa(
    id: number
  ): Observable<Bolsa> {
    return this.http.get<Bolsa>(
      `${this.bolsasUrl}/${id}`
    );
  }

  crearBolsa(
    request: BolsaRequest
  ): Observable<Bolsa> {
    return this.http.post<Bolsa>(
      this.bolsasUrl,
      request
    );
  }

  actualizarBolsa(
    id: number,
    request: BolsaRequest
  ): Observable<Bolsa> {
    return this.http.put<Bolsa>(
      `${this.bolsasUrl}/${id}`,
      request
    );
  }

  cambiarEstadoBolsa(
    id: number,
    activo: boolean
  ): Observable<Bolsa> {
    return this.http.patch<Bolsa>(
      `${this.bolsasUrl}/${id}/estado`,
      { activo }
    );
  }

  // ===================================================
  // TARIFAS
  // ===================================================

  listarTarifas(
    bolsaId: number
  ): Observable<Tarifa[]> {
    return this.http.get<Tarifa[]>(
      `${this.bolsasUrl}/${bolsaId}/tarifas`
    );
  }

  crearTarifa(
    bolsaId: number,
    request: TarifaRequest
  ): Observable<Tarifa> {
    return this.http.post<Tarifa>(
      `${this.bolsasUrl}/${bolsaId}/tarifas`,
      request
    );
  }

  actualizarTarifa(
    bolsaId: number,
    tarifaId: number,
    request: TarifaRequest
  ): Observable<Tarifa> {
    return this.http.put<Tarifa>(
      `${this.bolsasUrl}/${bolsaId}/tarifas/${tarifaId}`,
      request
    );
  }

  // ===================================================
  // EJECUCIONES
  // ===================================================

  listarEjecuciones(
    bolsaId: number
  ): Observable<Ejecucion[]> {
    return this.http.get<Ejecucion[]>(
      `${this.bolsasUrl}/${bolsaId}/ejecuciones`
    );
  }

  registrarEjecucion(
    bolsaId: number,
    request: EjecucionRequest
  ): Observable<Ejecucion> {
    return this.http.post<Ejecucion>(
      `${this.bolsasUrl}/${bolsaId}/ejecuciones`,
      request
    );
  }

  // ===================================================
  // RESUMEN
  // ===================================================

  obtenerResumen(
    bolsaId: number
  ): Observable<ResumenBolsa> {
    return this.http.get<ResumenBolsa>(
      `${this.bolsasUrl}/${bolsaId}/resumen`
    );
  }

  // ===================================================
  // DETALLE COMPLETO
  // ===================================================

  obtenerDetalle(
    bolsaId: number
  ): Observable<DetalleBolsa> {
    return this.http.get<DetalleBolsa>(
      `${this.bolsasUrl}/${bolsaId}/detalle`
    );
  }
}
