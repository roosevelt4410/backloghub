import {
  Injectable,
  inject
} from '@angular/core';

import {
  HttpClient
} from '@angular/common/http';

import {
  Observable
} from 'rxjs';

import {
  Epica
} from '../core/models/epica.model';

import {
  environment
} from '../../environments/environment';


@Injectable({
  providedIn: 'root'
})
export class EpicaService {

  private readonly http =
    inject(HttpClient);

  private readonly apiUrl =
    `${environment.apiUrl}/epicas`;


  listar(): Observable<Epica[]> {

    return this.http.get<Epica[]>(
      this.apiUrl
    );
  }


  listarActivas(): Observable<Epica[]> {

    return this.http.get<Epica[]>(
      `${this.apiUrl}/activas`
    );
  }


  buscarPorId(
    id: number
  ): Observable<Epica> {

    return this.http.get<Epica>(
      `${this.apiUrl}/${id}`
    );
  }


  crear(
    epica: Pick<
      Epica,
      'nombre' |
      'descripcion' |
      'estado'
    >
  ): Observable<Epica> {

    return this.http.post<Epica>(
      this.apiUrl,
      epica
    );
  }


  actualizar(
    id: number,
    epica: Pick<
      Epica,
      'nombre' |
      'descripcion' |
      'estado'
    >
  ): Observable<Epica> {

    return this.http.put<Epica>(
      `${this.apiUrl}/${id}`,
      epica
    );
  }
}