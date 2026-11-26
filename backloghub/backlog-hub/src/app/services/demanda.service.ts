
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

import {
  CrearSolicitudDemandaRequest,
  CorregirSolicitudDemandaRequest,
  SolicitudDemandaResponse,
  DecisionDemandaRequest,
  CompletarActividadDemandaRequest,
  ActividadConfiguracionDemanda,
  ActividadPendienteDemanda,
  HistorialDemanda,
  AsignacionDemanda,
  GuardarFormularioActividadRequest,
  FormularioActividadDemanda
} from '../core/models/demanda.model';

// =====================================================
// MODELO DE INICIATIVAS ASIGNADAS
// =====================================================

export interface IniciativaAsignadaDemanda {
  id: number;
  numero: number | null;
  wo: string | null;
  nombreWo: string | null;
  descripcionWo: string | null;
  frente: string | null;
  estado: string | null;
  clasificacion: string | null;
  sprint: string | null;
  aplicativo: string | null;
  epicaPadre: string | null;
  prioridadBacklog: number | null;
  ingenieroSoluciones: string | null;
  ingenieroRequerimientos: string | null;
  expertoTecnico: string | null;
  expertoFuncional: string | null;
  projectLead: string | null;
  updatedAt: string | null;
}

// =====================================================
// NUEVO: INGENIEROS DISPONIBLES POR FRENTE
// =====================================================

export interface IngenieroDisponibleDemanda {
  id: number;
  username: string;
  frente: string;
  cargoFuncional: string;
}

// =====================================================
// NUEVO: SOLICITUD DE ASIGNACIÓN
// =====================================================

export interface AsignarResponsableDemandaRequest {
  cargoFuncional: string;
  username: string;
}

// =====================================================
// NUEVO: RESPUESTA DE ASIGNACIÓN
// =====================================================

export interface AsignacionResponsableDemandaResponse {
  id: number;
  solicitudId: number;
  cargoFuncional: string;
  username: string;
  activo: boolean;
  fechaAsignacion: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class DemandaService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/demanda`;

  private readonly solicitudesUrl =
    `${this.apiUrl}/solicitudes`;

  // =====================================================
  // SOLICITUDES
  // =====================================================

  crearSolicitud(
    request: CrearSolicitudDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      this.solicitudesUrl,
      request
    );
  }

  consultarSolicitud(
    iniciativaId: number
  ): Observable<SolicitudDemandaResponse> {

    return this.http.get<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}`
    );
  }

  corregirYReenviar(
    iniciativaId: number,
    request: CorregirSolicitudDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/corregir-reenviar`,
      request
    );
  }

  // =====================================================
  // FASE 1 - EVALUACIÓN DE SOLICITUD
  // =====================================================

  aprobarSolicitud(
    iniciativaId: number,
    request: DecisionDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/aprobar`,
      request
    );
  }

  devolverSolicitud(
    iniciativaId: number,
    request: DecisionDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/devolver`,
      request
    );
  }

  // =====================================================
  // FASE 2 - HISTORIA FUNCIONAL 2.5
  // =====================================================

  aprobarHistoriaFuncional(
    iniciativaId: number,
    request: DecisionDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/2.5/aprobar`,
      request
    );
  }

  devolverHistoriaFuncional(
    iniciativaId: number,
    request: DecisionDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/2.5/devolver`,
      request
    );
  }

  // =====================================================
  // MOTOR - REGISTRAR AVANCE
  // =====================================================

  completarActividad(
    iniciativaId: number,
    codigo: string,
    request: CompletarActividadDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    const payload = {
      observaciones: request.observaciones.trim(),
      horasEjecutadas: request.horasEjecutadas ?? null
    };

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/${encodeURIComponent(codigo)}/completar`,
      payload
    );
  }

  // =====================================================
  // MOTOR - APROBACIÓN GENÉRICA
  // =====================================================

  aprobarActividad(
    iniciativaId: number,
    codigo: string,
    request: DecisionDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/${encodeURIComponent(codigo)}/aprobar`,
      request
    );
  }

  // =====================================================
  // MOTOR - DEVOLUCIÓN GENÉRICA
  // =====================================================

  devolverActividad(
    iniciativaId: number,
    codigo: string,
    request: DecisionDemandaRequest
  ): Observable<SolicitudDemandaResponse> {

    return this.http.post<SolicitudDemandaResponse>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/${encodeURIComponent(codigo)}/devolver`,
      request
    );
  }

  // =====================================================
  // MI TRABAJO - ACTIVIDADES
  // =====================================================

  consultarMisActividades(): Observable<
    ActividadPendienteDemanda[]
  > {

    return this.http.get<ActividadPendienteDemanda[]>(
      `${this.apiUrl}/mis-actividades`
    );
  }

  // =====================================================
  // MI TRABAJO - INICIATIVAS
  // =====================================================

  consultarMisIniciativas(): Observable<
    IniciativaAsignadaDemanda[]
  > {

    return this.http.get<IniciativaAsignadaDemanda[]>(
      `${this.apiUrl}/mis-iniciativas`
    );
  }

  consultarIniciativasAsignadas(): Observable<
    IniciativaAsignadaDemanda[]
  > {

    return this.http.get<IniciativaAsignadaDemanda[]>(
      `${this.apiUrl}/mis-iniciativas/asignadas`
    );
  }

  // =====================================================
  // CONFIGURACIÓN DEL MOTOR
  // =====================================================

  consultarConfiguracion(): Observable<
    ActividadConfiguracionDemanda[]
  > {

    return this.http.get<ActividadConfiguracionDemanda[]>(
      `${this.apiUrl}/motor/actividades`
    );
  }

  // =====================================================
  // HISTORIAL
  // =====================================================

  consultarHistorial(
    iniciativaId: number
  ): Observable<HistorialDemanda[]> {

    return this.http.get<HistorialDemanda[]>(
      `${this.solicitudesUrl}/${iniciativaId}/historial`
    );
  }

  // =====================================================
  // ASIGNACIONES - HISTORIAL
  // =====================================================

  consultarAsignaciones(
    iniciativaId: number
  ): Observable<AsignacionDemanda[]> {

    return this.http.get<AsignacionDemanda[]>(
      `${this.solicitudesUrl}/${iniciativaId}/asignaciones`
    );
  }

  // =====================================================
  // ASIGNACIONES - ACTIVAS
  // =====================================================

  consultarAsignacionesActivas(
    iniciativaId: number
  ): Observable<AsignacionDemanda[]> {

    return this.http.get<AsignacionDemanda[]>(
      `${this.solicitudesUrl}/${iniciativaId}/asignaciones/activas`
    );
  }

  // =====================================================
  // NUEVO: CONSULTAR INGENIEROS POR FRENTE
  // =====================================================

consultarIngenierosPorFrente(
  frente: string
): Observable<IngenieroDisponibleDemanda[]> {

  const frenteCodificado = encodeURIComponent(frente.trim());

  return this.http.get<IngenieroDisponibleDemanda[]>(
    `${this.solicitudesUrl}/frentes/${frenteCodificado}/ingenieros`
  );
}

  // =====================================================
  // NUEVO: ASIGNAR O REASIGNAR RESPONSABLE
  // =====================================================

  asignarResponsable(
  iniciativaId: number,
  request: AsignarResponsableDemandaRequest
): Observable<AsignacionResponsableDemandaResponse> {

  const payload: AsignarResponsableDemandaRequest = {
    cargoFuncional: request.cargoFuncional.trim(),
    username: request.username.trim()
  };

  return this.http.post<AsignacionResponsableDemandaResponse>(
    `${this.solicitudesUrl}/${iniciativaId}/asignaciones`,
    payload
  );
}

  // =====================================================
  // FORMULARIOS DINÁMICOS - CONSULTAR
  // =====================================================

  consultarFormularioActividad(
    iniciativaId: number,
    actividadId: number
  ): Observable<FormularioActividadDemanda> {

    return this.http.get<FormularioActividadDemanda>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/${actividadId}/formulario`
    );
  }

  // =====================================================
  // FORMULARIOS DINÁMICOS - GUARDAR
  // =====================================================

  guardarFormularioActividad(
    iniciativaId: number,
    actividadId: number,
    request: GuardarFormularioActividadRequest
  ): Observable<FormularioActividadDemanda> {

    return this.http.put<FormularioActividadDemanda>(
      `${this.solicitudesUrl}/${iniciativaId}/actividades/${actividadId}/formulario`,
      request
    );
  }
}
