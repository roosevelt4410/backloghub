import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnDestroy, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, finalize, takeUntil, timeout } from 'rxjs';
import { DemandaService, IniciativaAsignadaDemanda } from '../../services/demanda.service';

/** Contrato existente del backend: MiActividadDemandaResponse.java */
export interface MiActividadDemandaResponse {
  actividadId: number;
  iniciativaId: number;
  wo: string | null;
  titulo: string | null;
  equipoDestino: string | null;
  codigoActividad: string | null;
  nombreActividad: string | null;
  estadoActividad: string | null;
  estadoSolicitud: string | null;
  responsable: string | null;
  fechaCreacion: string | null;
}

type VistaTrabajo = 'actividades' | 'iniciativas';
type OrdenTrabajo = 'recientes' | 'antiguas' | 'nombre';

@Component({
  selector: 'app-demanda-mi-trabajo',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './demanda-mi-trabajo.html',
  styleUrl: './demanda-mi-trabajo.css'
})
export class DemandaMiTrabajo implements OnInit, OnDestroy {
  private readonly demandaService = inject(DemandaService);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroy$ = new Subject<void>();

  actividades: MiActividadDemandaResponse[] = [];
  iniciativas: IniciativaAsignadaDemanda[] = [];
  vistaActiva: VistaTrabajo = 'actividades';
  orden: OrdenTrabajo = 'recientes';
  cargandoActividades = false;
  cargandoIniciativas = false;
  errorActividades = '';
  errorIniciativas = '';
  busqueda = '';
  filtroEstado = '';
  filtroEquipo = '';
  ultimaActualizacion: Date | null = null;

  ngOnInit(): void { this.actualizarBandeja(); }
  ngOnDestroy(): void { this.destroy$.next(); this.destroy$.complete(); }

  get cargando(): boolean { return this.cargandoActividades || this.cargandoIniciativas; }
  get totalSolicitudes(): number { return new Set(this.actividades.map(a => a.iniciativaId)).size; }
  get totalEquipos(): number { return this.valoresUnicos(this.actividades.map(a => a.equipoDestino)).length; }
  get totalIniciativasActivas(): number {
    return this.iniciativas.filter(i => !['cerrado', 'cancelado', 'finalizado'].some(e => this.normalizar(i.estado).includes(e))).length;
  }
  get estados(): string[] {
    return this.valoresUnicos(this.vistaActiva === 'actividades'
      ? this.actividades.map(a => a.estadoActividad)
      : this.iniciativas.map(i => i.estado));
  }
  get equipos(): string[] {
    return this.valoresUnicos(this.vistaActiva === 'actividades'
      ? this.actividades.map(a => a.equipoDestino)
      : this.iniciativas.map(i => i.frente));
  }
  get filtrosActivos(): boolean {
    return !!(this.busqueda.trim() || this.filtroEstado || this.filtroEquipo);
  }
  get actividadesFiltradas(): MiActividadDemandaResponse[] {
    const q = this.normalizar(this.busqueda);
    const items = this.actividades.filter(a =>
      (!this.filtroEstado || a.estadoActividad === this.filtroEstado) &&
      (!this.filtroEquipo || a.equipoDestino === this.filtroEquipo) &&
      (!q || [a.wo, a.titulo, a.nombreActividad, a.codigoActividad, a.responsable,
        a.equipoDestino, a.estadoActividad, a.estadoSolicitud, String(a.iniciativaId)]
        .some(v => this.normalizar(v).includes(q)))
    );
    return items.sort((a, b) => {
      if (this.orden === 'nombre') return (a.titulo ?? '').localeCompare(b.titulo ?? '', 'es');
      const diff = this.fechaNumero(b.fechaCreacion) - this.fechaNumero(a.fechaCreacion);
      return this.orden === 'recientes' ? diff : -diff;
    });
  }
  get iniciativasFiltradas(): IniciativaAsignadaDemanda[] {
    const q = this.normalizar(this.busqueda);
    const items = this.iniciativas.filter(i =>
      (!this.filtroEstado || i.estado === this.filtroEstado) &&
      (!this.filtroEquipo || i.frente === this.filtroEquipo) &&
      (!q || [i.wo, i.nombreWo, i.descripcionWo, i.frente, i.estado,
        i.clasificacion, i.sprint, i.aplicativo, i.epicaPadre,
        String(i.id), String(i.numero ?? '')].some(v => this.normalizar(v).includes(q)))
    );
    return items.sort((a, b) => {
      if (this.orden === 'nombre') return (a.nombreWo ?? '').localeCompare(b.nombreWo ?? '', 'es');
      const diff = Number(b.id) - Number(a.id);
      return this.orden === 'recientes' ? diff : -diff;
    });
  }

  actualizarBandeja(): void { this.cargarActividades(); this.cargarIniciativas(); }

  cargarActividades(): void {
    if (this.cargandoActividades) return;
    this.cargandoActividades = true;
    this.errorActividades = '';
    this.cdr.markForCheck();
    this.demandaService.consultarMisActividades().pipe(
      timeout(15000), takeUntil(this.destroy$),
      finalize(() => { this.cargandoActividades = false; this.cdr.markForCheck(); })
    ).subscribe({
      next: respuesta => {
        this.actividades = Array.isArray(respuesta) ? respuesta as MiActividadDemandaResponse[] : [];
        this.ultimaActualizacion = new Date();
        this.cdr.markForCheck();
      },
      error: (error: unknown) => {
        console.error('[MI TRABAJO] Actividades:', error);
        this.errorActividades = this.obtenerMensajeError(error, 'las actividades');
        this.cdr.markForCheck();
      }
    });
  }

  cargarIniciativas(): void {
    if (this.cargandoIniciativas) return;
    this.cargandoIniciativas = true;
    this.errorIniciativas = '';
    this.cdr.markForCheck();
    this.demandaService.consultarMisIniciativas().pipe(
      timeout(15000), takeUntil(this.destroy$),
      finalize(() => { this.cargandoIniciativas = false; this.cdr.markForCheck(); })
    ).subscribe({
      next: respuesta => {
        this.iniciativas = Array.isArray(respuesta) ? respuesta : [];
        this.ultimaActualizacion = new Date();
        this.cdr.markForCheck();
      },
      error: (error: unknown) => {
        console.error('[MI TRABAJO] Iniciativas:', error);
        this.errorIniciativas = this.obtenerMensajeError(error, 'las iniciativas');
        this.cdr.markForCheck();
      }
    });
  }

  cambiarVista(vista: VistaTrabajo): void {
    if (this.vistaActiva === vista) return;
    this.vistaActiva = vista;
    this.limpiarFiltros();
    this.orden = 'recientes';
    this.cdr.markForCheck();
  }
  limpiarFiltros(): void {
    this.busqueda = '';
    this.filtroEstado = '';
    this.filtroEquipo = '';
    this.cdr.markForCheck();
  }

  abrirSolicitud(actividad: MiActividadDemandaResponse): void {
    if (!actividad.iniciativaId || !actividad.actividadId) return;
    void this.router.navigate(['/demanda/solicitudes', actividad.iniciativaId], {
      queryParams: {
        actividadId: actividad.actividadId,
        codigoActividad: actividad.codigoActividad || undefined
      }
    });
  }

  abrirIniciativa(iniciativa: IniciativaAsignadaDemanda): void {
    if (!iniciativa.id) return;
    // Mantener la ruta histórica: algunas iniciativas no tienen solicitud de demanda.
    void this.router.navigate(['/backlog'], { queryParams: { iniciativaId: iniciativa.id } });
  }

  iniciales(texto: string | null): string {
    const partes = (texto ?? '').trim().split(/\s+/).filter(Boolean);
    return partes.length ? partes.slice(0, 2).map(p => p[0].toUpperCase()).join('') : '—';
  }

  private valoresUnicos(valores: (string | null | undefined)[]): string[] {
    return [...new Set(valores.map(v => v?.trim()).filter((v): v is string => !!v))]
      .sort((a, b) => a.localeCompare(b, 'es'));
  }
  private normalizar(valor: string | number | null | undefined): string {
    return String(valor ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
  }
  private fechaNumero(valor: string | null): number {
    const fecha = valor ? Date.parse(valor) : NaN;
    return Number.isFinite(fecha) ? fecha : 0;
  }
  private obtenerMensajeError(error: unknown, recurso: string): string {
    if (error instanceof HttpErrorResponse) {
      switch (error.status) {
        case 0: return 'No fue posible conectar con el backend.';
        case 401: return 'Tu sesión ha expirado. Inicia sesión nuevamente.';
        case 403: return `No tienes permisos para consultar ${recurso}.`;
        case 404: return `El servicio de ${recurso} no está disponible.`;
        case 500: return `El servidor presentó un error al consultar ${recurso}.`;
        default: return `No fue posible consultar ${recurso}.`;
      }
    }
    return `La consulta de ${recurso} tardó demasiado o no pudo completarse.`;
  }
}
