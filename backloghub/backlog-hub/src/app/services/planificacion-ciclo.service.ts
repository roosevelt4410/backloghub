import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export type EstadoPlanificacion = 'PLANEADO' | 'ACTIVO' | 'CERRADO';
export interface CicloDto {
  id: number; codigo: string; nombre: string; fecha_inicio: string; fecha_fin: string;
  porcentaje_reserva: number; horas_productivas_dia: number;
  estado: EstadoPlanificacion; observacion: string | null; creado_por: string | null;
}
export interface CicloRequest {
  codigo: string; nombre: string; fechaInicio: string; fechaFin: string;
  porcentajeReserva: number; horasProductivasDia: number;
  estado: EstadoPlanificacion; observacion: string | null; creadoPor: string | null;
}
export interface SprintDto {
  id: number; ciclo_id: number; proveedor_id: number; bolsa_id: number | null;
  nombre: string; fecha_inicio: string; fecha_fin: string; horas_capacidad: number;
  horas_comprometidas: number; estado: EstadoPlanificacion;
}
export interface SprintRequest {
  proveedorId: number; bolsaId: number | null; nombre: string; fechaInicio: string;
  fechaFin: string; horasCapacidad: number; horasComprometidas: number; estado: EstadoPlanificacion;
}
export interface WoDto {
  id: number; ciclo_id: number; iniciativa_id: number; sprint_id: number | null;
  horas_estimadas: number; observacion: string | null;
}
export interface WoRequest { iniciativaId: number; sprintId: number | null; horasEstimadas: number; observacion: string | null; }
export interface AusenciaDto {
  id: number; ciclo_id: number; talento_id: number; tipo: string; fecha_inicio: string;
  fecha_fin: string; horas_ausencia: number; observacion: string | null;
}
export interface AusenciaRequest {
  talentoId: number; tipo: string; fechaInicio: string; fechaFin: string;
  horasAusencia: number; observacion: string | null;
}
export interface ProveedorDto { id: number; nombre: string; tipo: string; activo: boolean; capacidadSprintReferencia: number; }

@Injectable({ providedIn: 'root' })
export class PlanificacionCicloService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/planificacion/ciclos`;
  listar(): Observable<CicloDto[]> { return this.http.get<CicloDto[]>(this.url); }
  obtener(id: number): Observable<CicloDto> { return this.http.get<CicloDto>(`${this.url}/${id}`); }
  crear(r: CicloRequest): Observable<CicloDto> { return this.http.post<CicloDto>(this.url, r); }
  actualizar(id: number, r: CicloRequest): Observable<CicloDto> { return this.http.put<CicloDto>(`${this.url}/${id}`, r); }
  listarSprints(id: number): Observable<SprintDto[]> { return this.http.get<SprintDto[]>(`${this.url}/${id}/sprints`); }
  crearSprint(id: number, r: SprintRequest): Observable<SprintDto> { return this.http.post<SprintDto>(`${this.url}/${id}/sprints`, r); }
  actualizarSprint(id: number, sprintId: number, r: SprintRequest): Observable<SprintDto> { return this.http.put<SprintDto>(`${this.url}/${id}/sprints/${sprintId}`, r); }
  eliminarSprint(id: number, sprintId: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}/sprints/${sprintId}`); }
  listarWo(id: number): Observable<WoDto[]> { return this.http.get<WoDto[]>(`${this.url}/${id}/wo`); }
  asignarWo(id: number, r: WoRequest): Observable<WoDto> { return this.http.post<WoDto>(`${this.url}/${id}/wo`, r); }
  actualizarWo(id: number, asignacionId: number, r: WoRequest): Observable<WoDto> { return this.http.put<WoDto>(`${this.url}/${id}/wo/${asignacionId}`, r); }
  quitarWo(id: number, asignacionId: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}/wo/${asignacionId}`); }
  listarAusencias(id: number): Observable<AusenciaDto[]> { return this.http.get<AusenciaDto[]>(`${this.url}/${id}/ausencias`); }
  crearAusencia(id: number, r: AusenciaRequest): Observable<AusenciaDto> { return this.http.post<AusenciaDto>(`${this.url}/${id}/ausencias`, r); }
  actualizarAusencia(id: number, ausenciaId: number, r: AusenciaRequest): Observable<AusenciaDto> { return this.http.put<AusenciaDto>(`${this.url}/${id}/ausencias/${ausenciaId}`, r); }
  eliminarAusencia(id: number, ausenciaId: number): Observable<void> { return this.http.delete<void>(`${this.url}/${id}/ausencias/${ausenciaId}`); }
  listarProveedores(): Observable<ProveedorDto[]> { return this.http.get<ProveedorDto[]>(`${environment.apiUrl}/proveedores`, { params: { activos: 'true' } }); }
}
