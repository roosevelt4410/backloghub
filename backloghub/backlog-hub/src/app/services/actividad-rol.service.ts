import { Injectable, inject } from '@angular/core';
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

@Injectable({
  providedIn: 'root'
})
export class ActividadRolService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/actividades-rol`;

  listar(): Observable<ActividadRol[]> {

    return this.http.get<ActividadRol[]>(
      this.apiUrl
    );
  }

  listarPorRol(
    rol: string
  ): Observable<ActividadRol[]> {

    return this.http.get<ActividadRol[]>(
      `${this.apiUrl}/rol/${encodeURIComponent(rol)}`
    );
  }
}