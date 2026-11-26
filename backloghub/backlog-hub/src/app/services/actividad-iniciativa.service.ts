import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface ActividadRol {
  id: number;
  nombre: string;
  rol: string;
  horasEstimadas: number;
  activo: boolean;
}

export interface TalentoActividad {
  id: number;
  nombre: string;
  rol: string;
  correo?: string | null;
  activo: boolean;
}

export interface ActividadIniciativa {
  id: number;

  iniciativa: {
    id: number;
    wo?: string;
    sprint?: string;
    tema?: string;
  };

  talento: TalentoActividad;
  actividadRol: ActividadRol;

  horasEstimadas: number;
  horasReales?: number | null;

  estado: string;
  observacion?: string | null;
}

export interface CrearActividadIniciativaRequest {
  horasEstimadas?: number | null;
  estado?: string | null;
  observacion?: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class ActividadIniciativaService {

  private readonly apiUrl =
    `${environment.apiUrl}/actividades-iniciativa`;

  constructor(
    private readonly http: HttpClient
  ) {}

  crear(
    iniciativaId: number,
    talentoId: number,
    actividadRolId: number,
    datos: CrearActividadIniciativaRequest = {}
  ): Observable<ActividadIniciativa> {

    return this.http.post<ActividadIniciativa>(
      `${this.apiUrl}/iniciativa/${iniciativaId}` +
      `/talento/${talentoId}` +
      `/actividad/${actividadRolId}`,
      datos
    );
  }

  listarPorIniciativa(
    iniciativaId: number
  ): Observable<ActividadIniciativa[]> {

    return this.http.get<ActividadIniciativa[]>(
      `${this.apiUrl}/iniciativa/${iniciativaId}`
    );
  }

  listarPorTalento(
    talentoId: number
  ): Observable<ActividadIniciativa[]> {

    return this.http.get<ActividadIniciativa[]>(
      `${this.apiUrl}/talento/${talentoId}`
    );
  }

  listarPorTalentoYSprint(
    talentoId: number,
    sprint: string
  ): Observable<ActividadIniciativa[]> {

    return this.http.get<ActividadIniciativa[]>(
      `${this.apiUrl}/talento/${talentoId}` +
      `/sprint/${encodeURIComponent(sprint)}`
    );
  }

  actualizar(
    id: number,
    datos: CrearActividadIniciativaRequest
  ): Observable<ActividadIniciativa> {

    return this.http.put<ActividadIniciativa>(
      `${this.apiUrl}/${id}`,
      datos
    );
  }

  eliminar(
    id: number
  ): Observable<void> {

    return this.http.delete<void>(
      `${this.apiUrl}/${id}`
    );
  }
}