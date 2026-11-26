
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface ResponsableFrente {
  id: number;
  equipoDestino: string;
  cargoFuncional: string;
  username: string;
  activo: boolean;
}

export interface ResponsableFrenteRequest {
  equipoDestino: string;
  cargoFuncional: string;
  username: string;
}

@Injectable({
  providedIn: 'root'
})
export class ResponsablesFrenteService {

  private readonly http = inject(HttpClient);

  private readonly base =
    `${environment.apiUrl}/demanda/admin/responsables`;

  listar(): Observable<ResponsableFrente[]> {
    return this.http.get<ResponsableFrente[]>(this.base);
  }

  crear(
    request: ResponsableFrenteRequest
  ): Observable<ResponsableFrente> {
    return this.http.post<ResponsableFrente>(
      this.base,
      request
    );
  }

  actualizar(
    id: number,
    request: ResponsableFrenteRequest
  ): Observable<ResponsableFrente> {
    return this.http.put<ResponsableFrente>(
      `${this.base}/${id}`,
      request
    );
  }

  activar(id: number): Observable<ResponsableFrente> {
    return this.http.patch<ResponsableFrente>(
      `${this.base}/${id}/activar`,
      {}
    );
  }

  desactivar(id: number): Observable<ResponsableFrente> {
    return this.http.patch<ResponsableFrente>(
      `${this.base}/${id}/desactivar`,
      {}
    );
  }
}
