import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';

export interface Talento {
  id: number;
  nombre: string;
  rol: string;
  correo?: string | null;
  activo: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class TalentoService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/talentos`;

  listar(): Observable<Talento[]> {

    return this.http.get<Talento[]>(
      this.apiUrl
    );
  }

  listarActivos(): Observable<Talento[]> {

    return this.http.get<Talento[]>(
      `${this.apiUrl}/activos`
    );
  }

  listarPorRol(
    rol: string
  ): Observable<Talento[]> {

    return this.http.get<Talento[]>(
      `${this.apiUrl}/rol/${encodeURIComponent(rol)}`
    );
  }
}