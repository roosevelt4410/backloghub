
import { Routes } from '@angular/router';

import { Dashboard } from './features/dashboard/dashboard';
import { Backlog } from './features/backlog/backlog';
import { BacklogDetail } from './features/backlog-detail/backlog-detail';
import { SprintPlanning } from './features/sprint-planning/sprint-planning';
import { Kanban } from './features/kanban/kanban';
import { Executive } from './features/executive/executive';
import { ExecutiveAnalysis } from './features/executive-analysis/executive-analysis';
import { GestionCapacidadComponent } from './features/gestion-capacidad/gestion-capacidad';
import { Login } from './features/login/login';
import { DashboardAnalitico } from './features/dashboard-analitico/dashboard-analitico';
import { DemandaSolicitudes } from './features/demanda-solicitudes/demanda-solicitudes';
import { AppLayout } from './layout/app-layout/app-layout';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    component: Login
  },
  {
    path: '',
    component: AppLayout,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        redirectTo: 'backlog',
        pathMatch: 'full'
      },

      // ==========================================
      // GENERAL
      // ==========================================
      {
        path: 'dashboard',
        component: Backlog
      },
      {
        path: 'dashboard-analitico',
        component: DashboardAnalitico
      },

      // ==========================================
      // ORGANIZACIÓN Y ADMINISTRACIÓN
      // ==========================================
      {
        path: 'organizacion',
        loadComponent: () =>
          import('./features/organizacion/organizacion')
            .then(m => m.Organizacion)
      },
      {
        path: 'catalogos',
        loadComponent: () =>
          import('./features/catalogos/catalogos')
            .then(m => m.Catalogos)
      },
      {
        path: 'proveedores',
        loadComponent: () =>
          import('./pages/proveedores/proveedores')
            .then(m => m.Proveedores)
      },
      {
        path: 'administracion/responsables',
        loadComponent: () =>
          import('./features/responsables-frente/responsables-frente')
            .then(m => m.ResponsablesFrente)
      },

      // ==========================================
      // BACKLOG
      // ==========================================
      {
        path: 'backlog',
        component: Backlog
      },
      {
        path: 'backlog/:id',
        component: BacklogDetail
      },

      // ==========================================
      // GESTIÓN DE LA DEMANDA
      // ==========================================

      // Centro principal de Gestión de la Demanda
      {
        path: 'demanda',
        pathMatch: 'full',
        loadComponent: () =>
          import('./features/demanda-inicio/demanda-inicio')
            .then(m => m.DemandaInicio)
      },

      // Registro de nuevas solicitudes
      {
        path: 'demanda/solicitudes/nueva',
        component: DemandaSolicitudes
      },

      // Actividades asignadas al usuario
      {
        path: 'demanda/mi-trabajo',
        loadComponent: () =>
          import('./features/demanda-mi-trabajo/demanda-mi-trabajo')
            .then(m => m.DemandaMiTrabajo)
      },

      // Consulta de solicitudes
      {
        path: 'demanda/consultar',
        loadComponent: () =>
          import('./features/demanda-consulta/demanda-consulta')
            .then(m => m.DemandaConsulta)
      },

      // Expediente de solicitud y simulador
      {
        path: 'demanda/solicitudes/:id',
        loadComponent: () =>
          import('./features/demanda-detalle/demanda-detalle')
            .then(m => m.DemandaDetalle)
      },

      // ==========================================
      // SPRINT, CAPACIDAD Y KANBAN
      // ==========================================
      {
        path: 'sprint-planning',
        component: SprintPlanning
      },
      {
        path: 'gestion-capacidad',
        component: GestionCapacidadComponent
      },
      {
        path: 'kanban',
        component: Kanban
      },

      // ==========================================
      // INTELIGENCIA Y VISTAS EJECUTIVAS
      // ==========================================
      {
        path: 'executive',
        component: Executive
      },
      {
        path: 'executive-analysis',
        component: ExecutiveAnalysis
      }
    ]
  },

  // ==========================================
  // RUTA NO ENCONTRADA
  // ==========================================
  {
    path: '**',
    redirectTo: 'dashboard'
  }
];
