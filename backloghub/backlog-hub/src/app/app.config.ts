import { ApplicationConfig } from '@angular/core';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import { provideRouter } from '@angular/router';

import { routes } from './app.routes';

import {
  authInterceptor
} from './core/interceptors/auth.interceptor';

export const appConfig: ApplicationConfig = {

  providers: [

    // =======================================================
    // ROUTER
    // =======================================================

    provideRouter(
      routes
    ),

    // =======================================================
    // HTTP CLIENT + JWT INTERCEPTOR
    // =======================================================

    provideHttpClient(
      withInterceptors([
        authInterceptor
      ])
    )

  ]

};