
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import { LoginRequest } from '../core/models/login-request.model';
import { LoginResponse } from '../core/models/login-response.model';
import { CurrentUser } from '../core/models/current-user.model';
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly apiUrl = `${environment.apiUrl}/auth`;

  private readonly TOKEN_KEY = 'backlog_hub_token';
  private readonly USERNAME_KEY = 'backlog_hub_username';
  private readonly LAST_ACTIVITY_KEY = 'backlog_hub_last_activity';

private readonly SESSION_TIMEOUT = 30 * 60 * 1000;

  constructor(private http: HttpClient) {}

  login(
    username: string,
    password: string
  ): Observable<LoginResponse> {

    const request: LoginRequest = {
      username,
      password
    };

    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      request
    ).pipe(
      tap(response => {
        localStorage.setItem(this.TOKEN_KEY, response.token);
        localStorage.setItem(this.USERNAME_KEY, response.username);

        this.registrarActividad();
      })
    );
  }

  obtenerUsuarioActual(): Observable<CurrentUser> {
    return this.http.get<CurrentUser>(
      `${this.apiUrl}/me`
    );
  }

  obtenerToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  obtenerUsername(): string | null {
    return localStorage.getItem(this.USERNAME_KEY);
  }

  registrarActividad(): void {
    if (this.obtenerToken()) {
      localStorage.setItem(
        this.LAST_ACTIVITY_KEY,
        Date.now().toString()
      );
    }
  }

  sesionInactiva(): boolean {
    const ultimaActividad = localStorage.getItem(
      this.LAST_ACTIVITY_KEY
    );

    if (!ultimaActividad) {
      return true;
    }

    const timestamp = Number(ultimaActividad);

    if (!Number.isFinite(timestamp)) {
      return true;
    }

    return Date.now() - timestamp >= this.SESSION_TIMEOUT;
  }

  tokenExpirado(): boolean {
    const token = this.obtenerToken();

    if (!token) {
      return true;
    }

    try {
      const payload = token.split('.')[1];

      if (!payload) {
        return true;
      }

      const base64 = payload
        .replace(/-/g, '+')
        .replace(/_/g, '/');

      const decoded = JSON.parse(atob(base64));

      if (typeof decoded.exp !== 'number') {
        return true;
      }

      return Date.now() >= decoded.exp * 1000;

    } catch {
      return true;
    }
  }

  estaAutenticado(): boolean {
    const token = this.obtenerToken();

    if (!token) {
      return false;
    }

    if (this.tokenExpirado() || this.sesionInactiva()) {
      this.logout();
      return false;
    }

    return true;
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USERNAME_KEY);
    localStorage.removeItem(this.LAST_ACTIVITY_KEY);
  }
}
