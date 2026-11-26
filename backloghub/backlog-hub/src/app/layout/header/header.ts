import {
  Component,
  EventEmitter,
  HostListener,
  Input,
  Output,
  inject,
  signal
} from '@angular/core';

import {
  NavigationEnd,
  Router
} from '@angular/router';

import { filter } from 'rxjs/operators';

import Swal from 'sweetalert2';

import { AuthService } from '../../services/auth.service';


interface PageContext {
  section: string;
  title: string;
  description: string;
}


@Component({
  selector: 'app-header',
  standalone: true,
  imports: [],
  templateUrl: './header.html',
  styleUrl: './header.css'
})
export class Header {

  // =========================================================
  // INPUTS / OUTPUTS DEL APP SHELL
  // =========================================================

  @Input()
  sidebarCollapsed = false;

  @Output()
  toggleSidebar = new EventEmitter<void>();

  @Output()
  openMobileMenu = new EventEmitter<void>();


  // =========================================================
  // SERVICIOS
  // =========================================================

  private readonly authService =
    inject(AuthService);

  private readonly router =
    inject(Router);


  // =========================================================
  // USUARIO REAL
  // =========================================================

  readonly username =
    this.authService.obtenerUsername()
      ?? 'Usuario';

  readonly iniciales =
    this.obtenerIniciales(
      this.username
    );


  // =========================================================
  // ESTADO
  // =========================================================

  readonly menuPerfilAbierto =
    signal(false);


  page: PageContext = {
    section: 'Portafolio',
    title: 'Inicio',
    description: 'Visión general del portafolio tecnológico'
  };


  // =========================================================
  // MAPA DE PÁGINAS
  // =========================================================

  private readonly pages: Record<string, PageContext> = {

    '/dashboard': {
      section: 'Portafolio',
      title: 'Inicio',
      description: 'Visión general del portafolio tecnológico'
    },

    '/backlog': {
      section: 'Gestión',
      title: 'Backlog',
      description: 'Administración de iniciativas y requerimientos'
    },

    '/sprint-planning': {
      section: 'Gestión',
      title: 'Sprint Planning',
      description: 'Planeación y organización de entregas'
    },

    '/gestion-capacidad': {
      section: 'Gestión',
      title: 'Gestión de capacidad',
      description: 'Carga, disponibilidad y distribución del equipo'
    },

    '/kanban': {
      section: 'Gestión',
      title: 'Kanban',
      description: 'Seguimiento visual del flujo de trabajo'
    },

    '/dashboard-analitico': {
      section: 'Inteligencia',
      title: 'Observabilidad',
      description: 'Métricas y comportamiento del portafolio'
    },

    '/executive': {
      section: 'Inteligencia',
      title: 'Vista ejecutiva',
      description: 'Lectura estratégica del portafolio'
    },

    '/executive-analysis': {
      section: 'Inteligencia',
      title: 'Análisis ejecutivo',
      description: 'Insights del portafolio tecnológico'
    }

  };


  // =========================================================
  // CONSTRUCTOR
  // =========================================================

  constructor() {

    this.resolverPagina(
      this.router.url
    );


    this.router.events
      .pipe(
        filter(
          (event): event is NavigationEnd =>
            event instanceof NavigationEnd
        )
      )
      .subscribe(event => {

        this.resolverPagina(
          event.urlAfterRedirects
        );

        this.menuPerfilAbierto.set(false);

      });

  }


  // =========================================================
  // SIDEBAR
  // =========================================================

  abrirMenuMobile(
    event: MouseEvent
  ): void {

    event.stopPropagation();

    this.openMobileMenu.emit();

  }


  alternarSidebar(
    event: MouseEvent
  ): void {

    event.stopPropagation();

    this.toggleSidebar.emit();

  }


  // =========================================================
  // PERFIL
  // =========================================================

  toggleMenuPerfil(
    event: MouseEvent
  ): void {

    event.stopPropagation();

    this.menuPerfilAbierto.update(
      abierto => !abierto
    );

  }


  cerrarMenuPerfil(): void {

    this.menuPerfilAbierto.set(false);

  }


  // =========================================================
  // CLICK EXTERIOR
  // =========================================================

  @HostListener('document:click')
  onDocumentClick(): void {

    if (
      this.menuPerfilAbierto()
    ) {

      this.menuPerfilAbierto.set(false);

    }

  }


  // =========================================================
  // LOGOUT ORIGINAL
  // =========================================================

  async cerrarSesion(
    event?: MouseEvent
  ): Promise<void> {

    event?.stopPropagation();

    this.menuPerfilAbierto.set(false);


    const resultado =
      await Swal.fire({

        title:
          '¿Cerrar sesión?',

        text:
          'Tu sesión actual finalizará y tendrás que iniciar sesión nuevamente.',

        icon:
          'question',

        showCancelButton:
          true,

        confirmButtonText:
          'Sí, cerrar sesión',

        cancelButtonText:
          'Cancelar',

        reverseButtons:
          true,

        focusCancel:
          true,

        confirmButtonColor:
          '#148447',

        cancelButtonColor:
          '#64748b',

        background:
          '#ffffff',

        color:
          '#0f172a',

        customClass: {

          popup:
            'rounded-[24px]',

          confirmButton:
            'rounded-xl px-5 py-3 font-semibold',

          cancelButton:
            'rounded-xl px-5 py-3 font-semibold'

        }

      });


    if (
      !resultado.isConfirmed
    ) {

      return;

    }


    this.authService.logout();


    await this.router.navigateByUrl(
      '/login',
      {
        replaceUrl: true
      }
    );

  }


  // =========================================================
  // RESOLVER CONTEXTO
  // =========================================================

  private resolverPagina(
    url: string
  ): void {

    const cleanUrl =
      url
        .split('?')[0]
        .split('#')[0];


    if (
      this.pages[cleanUrl]
    ) {

      this.page =
        this.pages[cleanUrl];

      return;

    }


    const matchingRoute =
      Object.keys(this.pages)

        .filter(
          route =>
            cleanUrl.startsWith(
              `${route}/`
            )
        )

        .sort(
          (a, b) =>
            b.length - a.length
        )[0];


    if (
      matchingRoute
    ) {

      this.page =
        this.pages[matchingRoute];

      return;

    }


    this.page = {
      section: 'Soluciones TI',
      title: 'Backlog Hub',
      description: 'Gestión y observabilidad del portafolio tecnológico'
    };

  }


  // =========================================================
  // INICIALES
  // =========================================================

  private obtenerIniciales(
    username: string
  ): string {

    const valor =
      username
        ?.trim()
        .toUpperCase();


    if (
      !valor
    ) {

      return 'US';

    }


    const partes =
      valor
        .split(/\s+/)
        .filter(Boolean);


    if (
      partes.length >= 2
    ) {

      return (
        partes[0].charAt(0) +
        partes[1].charAt(0)
      );

    }


    return valor.substring(
      0,
      2
    );

  }

}