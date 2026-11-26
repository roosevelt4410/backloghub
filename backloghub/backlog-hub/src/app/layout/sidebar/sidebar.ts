import {
  Component,
  EventEmitter,
  Input,
  Output
} from '@angular/core';

import {
  RouterLink,
  RouterLinkActive
} from '@angular/router';

interface MenuItem {
  label: string;
  description: string;
  route: string;
  icon: string;
  exact?: boolean;
  badge?: string;
}

interface MenuSection {
  label: string;
  items: MenuItem[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css'
})
export class Sidebar {
  @Input() collapsed = false;
  @Input() mobileOpen = false;

  @Output() toggleCollapsed = new EventEmitter<void>();
  @Output() closeMobile = new EventEmitter<void>();

  readonly menuSections: MenuSection[] = [
    {
      label: 'Administración',
      items: [
        {
          label: 'Organización',
          description: 'Direcciones, equipos e integrantes',
          route: '/organizacion',
          icon: 'organization',
          exact: true
        },
        {
          label: 'Catálogos',
          description: 'Parámetros y listas del sistema',
          route: '/catalogos',
          icon: 'catalogos',
          exact: true
        },
        {
          label: 'Proveedores y Bolsas',
          description: 'Contratos, tarifas y consumo de horas',
          route: '/proveedores',
          icon: 'proveedores',
          exact: true
        }
      ]
    },
    {
      label: 'Gestión',
      items: [
        {
          label: 'Backlog',
          description: 'Iniciativas y requerimientos',
          route: '/backlog',
          icon: 'backlog'
        },
        {
          label: 'Gestión de la Demanda',
          description: 'Centro de solicitudes y expedientes',
          route: '/demanda',
          icon: 'consulta',
          exact: true
        },
        {
          label: 'Nueva solicitud',
          description: 'Registrar necesidad de demanda',
          route: '/demanda/solicitudes/nueva',
          icon: 'demanda',
          exact: true
        },
        {
          label: 'Mi trabajo',
          description: 'Actividades y decisiones pendientes',
          route: '/demanda/mi-trabajo',
          icon: 'mi-trabajo',
          exact: true
        },
        {
          label: 'Kanban',
          description: 'Flujo de trabajo',
          route: '/kanban',
          icon: 'kanban'
        },
        {
          label: 'Ciclos y Capacidad',
          description: 'Ciclos, sprints y capacidad del equipo',
          route: '/sprint-planning',
          icon: 'kanban',
          exact: true
        }
      ]
    },
    {
      label: 'Inteligencia',
      items: [
        {
          label: 'Observabilidad',
          description: 'Métricas y comportamiento',
          route: '/dashboard-analitico',
          icon: 'observability'
        },
        {
          label: 'Vista Ejecutiva',
          description: 'Lectura estratégica',
          route: '/executive',
          icon: 'executive'
        },
        {
          label: 'Análisis Ejecutivo',
          description: 'Insights del portafolio',
          route: '/executive-analysis',
          icon: 'analysis'
        }
      ]
    }
  ];

  onToggleCollapsed(): void {
    this.toggleCollapsed.emit();
  }

  onNavigate(): void {
    this.closeMobile.emit();
  }

  onCloseMobile(): void {
    this.closeMobile.emit();
  }
}
