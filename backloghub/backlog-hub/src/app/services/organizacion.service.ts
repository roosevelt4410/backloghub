import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Direccion { id: number; codigo: string; nombre: string; activo: boolean; }
export interface Equipo { id: number; direccionId: number; codigo: string; nombre: string; activo: boolean; }
export interface Integrante { id: number; equipoId: number; usuarioId: number; rolFuncional: string; dedicacionPorcentaje: number; activo: boolean; }
export interface UsuarioOrganizacion { id: number; usuarioRed: string; nombreCompleto: string; correo: string | null; }
export type DireccionForm = Omit<Direccion, 'id'>;
export type EquipoForm = Omit<Equipo, 'id'>;
export type IntegranteForm = Omit<Integrante, 'id'>;

@Injectable({ providedIn: 'root' })
export class OrganizacionService {
  private readonly http = inject(HttpClient);
  // Mismo patrón /api usado por el backend. Configura proxy de Angular en desarrollo.
  private readonly base = `${environment.apiUrl}/organizacion`;

  direcciones(): Observable<Direccion[]> { return this.http.get<Direccion[]>(`${this.base}/direcciones`); }
  guardarDireccion(v: DireccionForm, id?: number): Observable<Direccion> {
    return id == null ? this.http.post<Direccion>(`${this.base}/direcciones`, v)
      : this.http.put<Direccion>(`${this.base}/direcciones/${id}`, v);
  }
  equipos(): Observable<Equipo[]> { return this.http.get<Equipo[]>(`${this.base}/equipos`); }
  guardarEquipo(v: EquipoForm, id?: number): Observable<Equipo> {
    return id == null ? this.http.post<Equipo>(`${this.base}/equipos`, v)
      : this.http.put<Equipo>(`${this.base}/equipos/${id}`, v);
  }
  integrantes(equipoId: number): Observable<Integrante[]> {
    return this.http.get<Integrante[]>(`${this.base}/equipos/${equipoId}/integrantes`);
  }
  guardarIntegrante(v: IntegranteForm, id?: number): Observable<Integrante> {
    return id == null ? this.http.post<Integrante>(`${this.base}/integrantes`, v)
      : this.http.put<Integrante>(`${this.base}/integrantes/${id}`, v);
  }
  usuarios(): Observable<UsuarioOrganizacion[]> {
    return this.http.get<UsuarioOrganizacion[]>(`${this.base}/usuarios`);
  }
}
