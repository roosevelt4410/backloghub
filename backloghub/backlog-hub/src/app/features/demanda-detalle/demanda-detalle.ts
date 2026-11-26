import { CommonModule } from '@angular/common';
import Swal from 'sweetalert2';
import { DemandaSimuladorComponent } from './demanda-simulador.component';
import {
  Component,
  OnInit,
  OnDestroy,
  inject,
  signal
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import {
  CAMPOS_FORMULARIO_DEMANDA,
  CampoFormularioDemanda
} from './demanda-formularios.config';
import {
  Subject,
  finalize,
  takeUntil,
  timeout
} from 'rxjs';
import {
  DemandaService,
  IngenieroDisponibleDemanda
} from '../../services/demanda.service';
import {
  ActividadConfiguracionDemanda,
  HistorialDemanda,
  AsignacionDemanda,
  SolicitudDemandaResponse
} from '../../core/models/demanda.model';
// =====================================================
// MODELOS DE LA VISTA
// =====================================================
export interface ActividadDetalleDemanda {
  id: number | null;
  codigo: string;
  nombre: string;
  estado: string;
  responsable: string | null;
}
export interface SolicitudDetalleDemanda {
  iniciativaId: number;
  wo: string | null;
  titulo: string;
  usuarioSolicitante: string | null;
  estado: string;
  faseActual: number | null;
  actividadActual: string | null;
  actividades: ActividadDetalleDemanda[];
  productOwner: string | null;
  centroCostos: string | null;
  areasIntervienen: string[];
  criteriosAceptacion: {
    dado: string;
    cuando: string;
    entonces: string;
  }[];
  criteriosTecnicos: string | null;
  urlPrototipo: string | null;
  // Frente de negocio de la iniciativa
  frente: string | null;
  equipoDestino: string | null;
}
type AccionDemanda = 'completar' | 'aprobar' | 'devolver';
interface AccionSeleccionada {
  codigo: string;
  nombre: string;
  tipo: AccionDemanda;
}
interface AsignacionIngenieroVista {
  cargoFuncional?: string | null;
  responsableFuncional?: string | null;
  username?: string | null;
  usuario?: string | null;
  activo?: boolean | null;
}
// =====================================================
// COMPONENTE
// =====================================================
@Component({
  selector: 'app-demanda-detalle',
  standalone: true,
  imports: [CommonModule, FormsModule, DemandaSimuladorComponent],
  templateUrl: './demanda-detalle.html',
  styleUrl: './demanda-detalle.css'
})
export class DemandaDetalle implements OnInit, OnDestroy {
  // =====================================================
  // INYECCIONES
  // =====================================================
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly demanda = inject(DemandaService);
  private readonly destroy$ = new Subject<void>();
  // =====================================================
  // ESTADO GENERAL
  // =====================================================
  readonly cargando = signal(false);
  readonly cargandoComplementos = signal(false);
  readonly ejecutandoAccion = signal(false);
  readonly cargandoConfiguracion = signal(false);
  readonly error = signal('');
  readonly errorComplementos = signal('');
  readonly errorConfiguracion = signal('');
  readonly errorAccion = signal('');
  readonly mensajeExito = signal('');
  readonly solicitud = signal<SolicitudDetalleDemanda | null>(null);
  readonly historial = signal<HistorialDemanda[]>([]);
  readonly asignaciones = signal<AsignacionDemanda[]>([]);
  readonly configuracion = signal<ActividadConfiguracionDemanda[]>([]);
  readonly accionSeleccionada =
    signal<AccionSeleccionada | null>(null);
  readonly modoDemo = signal(false);
  activarDemo(): void { this.modoDemo.set(true); }
  cerrarDemo(): void { this.modoDemo.set(false); }
  // Navegación visual del expediente. No modifica reglas del motor.
  readonly pestanasExpediente = [
    { id: 'actividades', nombre: 'Plan de actividades' },
    { id: 'ficha', nombre: 'Ficha WO' },
    { id: 'aprobaciones', nombre: 'Aprobaciones' },
    { id: 'documentos', nombre: 'Documentos' },
    { id: 'historial', nombre: 'Historial' }
  ] as const;
  readonly pestanaActiva = signal<
    typeof this.pestanasExpediente[number]['id']
  >('actividades');
  seleccionarPestana(
    id: typeof this.pestanasExpediente[number]['id']
  ): void {
    this.pestanaActiva.set(id);
  }
  readonly nombresFases = [
    'Gestionar la demanda',
    'Analizar requerimientos',
    'Diseñar la solución',
    'Construir la solución',
    'Validar la solución',
    'Liberación y despliegue',
    'Estabilización y soporte'
  ] as const;
  readonly fases = [1, 2, 3, 4, 5, 6, 7];
  // Selección visual: nunca cambia el estado real del motor.
  readonly faseSeleccionada = signal<number | null>(null);
  readonly actividadContextualId = signal<number | null>(null);
  seleccionarFase(fase: number): void {
    this.faseSeleccionada.set(fase);
    this.pestanaActiva.set('actividades');
    this.actividadContextualId.set(null);
  }
  faseVisible(): number {
    return this.faseSeleccionada() ?? this.solicitud()?.faseActual ?? 1;
  }
  seleccionarActividadContextual(actividad: ActividadDetalleDemanda): void {
    this.actividadContextualId.set(actividad.id);
  }
  actividadContextual(): ActividadDetalleDemanda | null {
    const actividades = this.actividadesDeFase(this.faseVisible());
    const seleccionada = actividades.find(
      actividad => actividad.id !== null && actividad.id === this.actividadContextualId()
    );
    return seleccionada ?? actividades.find(
      actividad => (actividad.estado ?? '').toUpperCase().includes('PEND')
    ) ?? actividades[0] ?? null;
  }
  observaciones = '';
  horasEjecutadas: number | null = null;
  private iniciativaId: number | null = null;
  // =====================================================
  // ESTADO DEL FORMULARIO DINÁMICO
  // =====================================================
  readonly cargandoFormulario = signal(false);
  readonly guardandoFormulario = signal(false);
  readonly errorFormulario = signal('');
  readonly mensajeFormulario = signal('');
  readonly actividadFormulario =
    signal<ActividadDetalleDemanda | null>(null);
  readonly actividadSeleccionadaId =
    signal<number | null>(null);
  valoresFormulario: Record<string, unknown> = {};
  private formularioRequestId = 0;
  // =====================================================
  // NUEVO: ASIGNACIÓN DE INGENIEROS DE SOLUCIONES
  // =====================================================
  readonly ingenierosDisponibles =
    signal<IngenieroDisponibleDemanda[]>([]);
  readonly cargandoIngenieros = signal(false);
  readonly guardandoIngeniero = signal(false);
  readonly errorIngenieros = signal('');
  readonly mensajeIngenieros = signal('');
  readonly frenteIniciativa = signal<string | null>(null);
  ingenieroSeleccionado = '';
  private ingenierosRequestId = 0;
  // =====================================================
  // ACTIVIDADES CON APROBACIÓN GENÉRICA
  // =====================================================
  private readonly aprobacionesGenericas = new Set([
    '3.4',
    '3.5',
    '3.6',
    '3.11',
    '4.8',
    '5.8'
  ]);
  // =====================================================
  // CICLO DE VIDA
  // =====================================================
  ngOnInit(): void {
    const id = Number(
      this.route.snapshot.paramMap.get('id')
    );
    if (!Number.isSafeInteger(id) || id <= 0) {
      this.error.set(
        'El identificador de solicitud no es válido.'
      );
      return;
    }
    this.iniciativaId = id;
    const actividadId = Number(
      this.route.snapshot.queryParamMap.get('actividadId')
    );
    this.actividadSeleccionadaId.set(
      Number.isSafeInteger(actividadId) && actividadId > 0
        ? actividadId
        : null
    );
    this.cargarConfiguracion();
    this.consultar(id);
  }
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
  // =====================================================
  // NAVEGACIÓN
  // =====================================================
  volver(): void {
    this.router.navigate(['/demanda/mi-trabajo']);
  }
  actualizar(): void {
    if (
      this.iniciativaId === null ||
      this.cargando() ||
      this.ejecutandoAccion() ||
      this.guardandoFormulario() ||
      this.guardandoIngeniero()
    ) {
      return;
    }
    this.mensajeExito.set('');
    this.consultar(this.iniciativaId);
    this.cargarConfiguracion();
  }
  // =====================================================
  // CONSULTA DE SOLICITUD
  // =====================================================
  esActividadSeleccionada(
    actividad: ActividadDetalleDemanda
  ): boolean {
    return actividad.id !== null &&
      actividad.id === this.actividadSeleccionadaId();
  }
  private consultar(id: number): void {
    if (this.cargando()) {
      return;
    }
    this.cargando.set(true);
    this.error.set('');
    this.demanda
      .consultarSolicitud(id)
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$),
        finalize(() => this.cargando.set(false))
      )
      .subscribe({
        next: response => {
          this.normalizarSolicitud(response, id);
          this.consultarComplementos(id);
          // NUEVO: identificar el frente de negocio
          this.cargarFrenteIniciativa(id);
          if (
            this.actividadSeleccionadaId() !== null &&
            this.actividadFormulario() === null
          ) {
            this.seleccionarActividadDesdeUrl();
          }
        },
        error: (err: HttpErrorResponse) => {
          this.solicitud.set(null);
          this.historial.set([]);
          this.asignaciones.set([]);
          this.frenteIniciativa.set(null);
          this.ingenierosDisponibles.set([]);
          this.ingenieroSeleccionado = '';
          this.error.set(this.mensajeError(err));
        }
      });
  }
  private normalizarSolicitud(
    response: SolicitudDemandaResponse,
    id: number
  ): void {
    const raw = response as unknown as
      Partial<SolicitudDetalleDemanda>;
    this.solicitud.set({
      iniciativaId: raw.iniciativaId ?? id,
      wo: raw.wo ?? null,
      titulo: raw.titulo ?? 'Solicitud sin título',
      usuarioSolicitante:
        raw.usuarioSolicitante ?? null,
      estado: raw.estado ?? 'Sin estado',
      faseActual: raw.faseActual ?? null,
      actividadActual: raw.actividadActual ?? null,
      actividades: Array.isArray(raw.actividades)
        ? raw.actividades
        : [],
      productOwner: raw.productOwner ?? null,
      centroCostos: raw.centroCostos ?? null,
      areasIntervienen: Array.isArray(
        raw.areasIntervienen
      )
        ? raw.areasIntervienen
        : [],
      criteriosAceptacion: Array.isArray(
        raw.criteriosAceptacion
      )
        ? raw.criteriosAceptacion
        : [],
      criteriosTecnicos:
        raw.criteriosTecnicos ?? null,
      urlPrototipo:
        raw.urlPrototipo ?? null,
      frente: raw.frente ?? null,
      equipoDestino: raw.equipoDestino ?? null
    });
  }
  // =====================================================
  // NUEVO: CONSULTAR FRENTE DE LA INICIATIVA
  // =====================================================
  private cargarFrenteIniciativa(
    iniciativaId: number
  ): void {
    const frenteSolicitud =
      this.solicitud()?.frente?.trim();
    if (frenteSolicitud) {
      this.frenteIniciativa.set(frenteSolicitud);
      this.cargarIngenieros(frenteSolicitud);
      return;
    }
    // Alternativa: consultar iniciativas asociadas
    // al usuario cuando la respuesta del detalle
    // no incluya el frente.
    this.frenteIniciativa.set(null);
    this.ingenierosDisponibles.set([]);
    this.ingenieroSeleccionado = '';
    this.demanda
      .consultarMisIniciativas()
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$)
      )
      .subscribe({
        next: iniciativas => {
          const iniciativa = iniciativas.find(
            item => item.id === iniciativaId
          );
          const frente =
            iniciativa?.frente?.trim();
          if (!frente) {
            this.frenteIniciativa.set(null);
            this.ingenierosDisponibles.set([]);
            this.errorIngenieros.set(
              'No fue posible identificar el frente ' +
              'de la iniciativa. El backend debe ' +
              'incluirlo en la respuesta del detalle.'
            );
            return;
          }
          this.frenteIniciativa.set(frente);
          this.cargarIngenieros(frente);
        },
        error: (err: HttpErrorResponse) => {
          this.frenteIniciativa.set(null);
          this.ingenierosDisponibles.set([]);
          this.errorIngenieros.set(
            this.mensajeError(err)
          );
        }
      });
  }
  // =====================================================
  // NUEVO: CONSULTAR INGENIEROS POR FRENTE
  // =====================================================
  cargarIngenieros(frente: string): void {
    const frenteNormalizado = frente.trim();
    if (!frenteNormalizado) {
      return;
    }
    const requestId = ++this.ingenierosRequestId;
    this.cargandoIngenieros.set(true);
    this.errorIngenieros.set('');
    this.demanda
      .consultarIngenierosPorFrente(frenteNormalizado)
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$),
        finalize(() => {
          if (requestId === this.ingenierosRequestId) {
            this.cargandoIngenieros.set(false);
          }
        })
      )
      .subscribe({
        next: ingenieros => {
          if (requestId !== this.ingenierosRequestId) {
            return;
          }
          const usuarios = new Set<string>();
          const disponibles = (
            Array.isArray(ingenieros) ? ingenieros : []
          ).filter(ingeniero => {
            const username =
              ingeniero.username?.trim();
            if (!username) {
              return false;
            }
            const clave = username.toLowerCase();
            if (usuarios.has(clave)) {
              return false;
            }
            usuarios.add(clave);
            return true;
          });
          this.ingenierosDisponibles.set(disponibles);
          const actual = this.ingenieroActual;
          if (
            actual &&
            disponibles.some(
              ingeniero =>
                ingeniero.username.toLowerCase() ===
                actual.toLowerCase()
            )
          ) {
            this.ingenieroSeleccionado = actual;
          } else {
            this.ingenieroSeleccionado = '';
          }
        },
        error: (err: HttpErrorResponse) => {
          if (requestId !== this.ingenierosRequestId) {
            return;
          }
          this.ingenierosDisponibles.set([]);
          this.errorIngenieros.set(
            this.mensajeError(err)
          );
        }
      });
  }
  // =====================================================
  // NUEVO: RESPONSABLE ACTUAL DE SOLUCIONES
  // =====================================================
  get ingenieroActual(): string | null {
    const asignacionesActivas = this.asignaciones()
      .map(item =>
        item as unknown as AsignacionIngenieroVista
      )
      .filter(item => {
        if (item.activo !== true) {
          return false;
        }
        const cargo = (
          item.cargoFuncional ??
          item.responsableFuncional ??
          ''
        )
          .trim()
          .toLowerCase();
        return cargo === 'ing. soluciones' ||
          cargo === 'ingeniero de soluciones';
      });
    if (asignacionesActivas.length !== 1) {
      return null;
    }
    const actual = asignacionesActivas[0];
    return (
      actual.username ??
      actual.usuario ??
      null
    )?.trim() || null;
  }
  // =====================================================
  // NUEVO: ASIGNAR O REASIGNAR INGENIERO
  // =====================================================
  asignarIngeniero(): void {
    const id = this.iniciativaId;
    const username =
      this.ingenieroSeleccionado.trim();
    if (
      id === null ||
      this.guardandoIngeniero() ||
      this.cargandoIngenieros()
    ) {
      return;
    }
    const frente = this.frenteIniciativa();
    if (!frente) {
      this.errorIngenieros.set(
        'La iniciativa no tiene un frente identificado.'
      );
      return;
    }
    if (!username) {
      this.errorIngenieros.set(
        'Debes seleccionar un Ingeniero de Soluciones.'
      );
      return;
    }
    const disponible = this.ingenierosDisponibles()
      .some(ingeniero =>
        ingeniero.username.toLowerCase() ===
        username.toLowerCase()
      );
    if (!disponible) {
      this.errorIngenieros.set(
        'El ingeniero seleccionado no está habilitado ' +
        'para el frente de esta iniciativa.'
      );
      return;
    }
    const asignacionesIngeniero = this.asignaciones()
      .map(item =>
        item as unknown as AsignacionIngenieroVista
      )
      .filter(item => {
        const cargo = (
          item.cargoFuncional ??
          item.responsableFuncional ??
          ''
        ).trim().toLowerCase();
        return item.activo === true &&
          (
            cargo === 'ing. soluciones' ||
            cargo === 'ingeniero de soluciones'
          );
      });
    if (asignacionesIngeniero.length > 1) {
      this.errorIngenieros.set(
        'Existen asignaciones activas duplicadas ' +
        'para Ingeniero de Soluciones. ' +
        'Se requiere regularizar los registros.'
      );
      return;
    }
    this.guardandoIngeniero.set(true);
    this.errorIngenieros.set('');
    this.mensajeIngenieros.set('');
    this.demanda
      .asignarResponsable(
        id,
        {
          cargoFuncional: 'Ing. Soluciones',
          username
        }
      )
      .pipe(
        timeout(20000),
        takeUntil(this.destroy$),
        finalize(() =>
          this.guardandoIngeniero.set(false)
        )
      )
      .subscribe({
        next: () => {
          this.mensajeIngenieros.set(
            'Ingeniero de Soluciones asignado correctamente.'
          );
          this.mensajeExito.set(
            'Se actualizó el responsable de la iniciativa.'
          );
          // Actualiza actividades, responsables e historial.
          this.consultar(id);
        },
        error: (err: HttpErrorResponse) => {
          this.errorIngenieros.set(
            this.mensajeError(err)
          );
        }
      });
  }
  // =====================================================
  // CONFIGURACIÓN DEL MOTOR
  // =====================================================
  private cargarConfiguracion(): void {
    if (this.cargandoConfiguracion()) {
      return;
    }
    this.cargandoConfiguracion.set(true);
    this.errorConfiguracion.set('');
    this.demanda
      .consultarConfiguracion()
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$),
        finalize(() =>
          this.cargandoConfiguracion.set(false)
        )
      )
      .subscribe({
        next: configuracion => {
          this.configuracion.set(
            Array.isArray(configuracion)
              ? configuracion
              : []
          );
        },
        error: err => {
          console.error(
            '[DEMANDA] Configuración:',
            err
          );
          this.configuracion.set([]);
          this.errorConfiguracion.set(
            'No fue posible consultar la configuración del motor. ' +
            'Las acciones permanecen deshabilitadas.'
          );
        }
      });
  }
  // =====================================================
  // HISTORIAL Y ASIGNACIONES
  // =====================================================
  private consultarComplementos(id: number): void {
    if (this.cargandoComplementos()) {
      return;
    }
    this.cargandoComplementos.set(true);
    this.errorComplementos.set('');
    this.demanda
      .consultarHistorial(id)
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$)
      )
      .subscribe({
        next: datos => {
          this.historial.set(
            Array.isArray(datos) ? datos : []
          );
        },
        error: err => {
          console.error(
            '[DEMANDA] Historial:',
            err
          );
          this.historial.set([]);
          this.errorComplementos.set(
            'No fue posible cargar toda la información complementaria.'
          );
        }
      });
    this.demanda
      .consultarAsignaciones(id)
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$),
        finalize(() =>
          this.cargandoComplementos.set(false)
        )
      )
      .subscribe({
        next: datos => {
          this.asignaciones.set(
            Array.isArray(datos) ? datos : []
          );
          // Sincroniza la selección con el responsable actual.
          const actual = this.ingenieroActual;
          if (
            actual &&
            this.ingenierosDisponibles().some(
              ingeniero =>
                ingeniero.username.toLowerCase() ===
                actual.toLowerCase()
            )
          ) {
            this.ingenieroSeleccionado = actual;
          }
        },
        error: err => {
          console.error(
            '[DEMANDA] Asignaciones:',
            err
          );
          this.asignaciones.set([]);
          this.errorComplementos.set(
            'No fue posible cargar toda la información complementaria.'
          );
        }
      });
  }
  // =====================================================
  // ACTIVIDADES Y PERMISOS DE ACCIONES
  // =====================================================
  puedeCompletar(
    actividad: ActividadDetalleDemanda
  ): boolean {
    if (
      !this.esPendiente(actividad) ||
      actividad.codigo === '1.1' ||
      this.ejecutandoAccion() ||
      this.cargandoConfiguracion()
    ) {
      return false;
    }
    const config = this.obtenerConfiguracion(
      actividad.codigo
    );
    return config?.activo === true &&
      config.tipoRegistro === 'REGISTRO_AVANCE';
  }
  puedeAprobar(
    actividad: ActividadDetalleDemanda
  ): boolean {
    return this.puedeDecidir(actividad);
  }
  puedeDevolver(
    actividad: ActividadDetalleDemanda
  ): boolean {
    return this.puedeDecidir(actividad);
  }
  private puedeDecidir(
    actividad: ActividadDetalleDemanda
  ): boolean {
    if (
      !this.esPendiente(actividad) ||
      this.ejecutandoAccion() ||
      this.cargandoConfiguracion()
    ) {
      return false;
    }
    const codigo = actividad.codigo;
    const config = this.obtenerConfiguracion(codigo);
    if (
      config?.activo !== true ||
      config.tipoRegistro !== 'APROBACION'
    ) {
      return false;
    }
    return codigo === '1.2' ||
      codigo === '2.5' ||
      this.aprobacionesGenericas.has(codigo);
  }
  private obtenerConfiguracion(
    codigo: string
  ): ActividadConfiguracionDemanda | undefined {
    return this.configuracion().find(
      item => item.codigo === codigo
    );
  }
  // V4: metadatos obtenidos de la configuración real del motor.
  configuracionActividad(codigo: string): ActividadConfiguracionDemanda | undefined {
    return this.obtenerConfiguracion(codigo);
  }
  descripcionTipoRegistro(codigo: string): string {
    const tipo = this.obtenerConfiguracion(codigo)?.tipoRegistro;
    if (tipo === 'APROBACION') return 'Aprobación';
    if (tipo === 'REGISTRO_AVANCE') return 'Registro de avance';
    return 'Sin configurar';
  }
  private esPendiente(
    actividad: ActividadDetalleDemanda
  ): boolean {
    return actividad.estado
      ?.trim()
      .toUpperCase() === 'PENDIENTE';
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - CONFIGURACIÓN
  // =====================================================
  camposFormulario(
    codigo: string
  ): readonly CampoFormularioDemanda[] {
    return CAMPOS_FORMULARIO_DEMANDA[codigo] ?? [];
  }
  valorCampo(
    clave: string
  ): string | number {
    const valor = this.valoresFormulario[clave];
    return typeof valor === 'string' ||
      typeof valor === 'number'
        ? valor
        : '';
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - SOLO LECTURA
  // =====================================================
  formularioSoloLectura(): boolean {
    const actividad = this.actividadFormulario();
    return !actividad ||
      !this.esPendiente(actividad);
  }
  puedeGuardarFormulario(): boolean {
    const actividad = this.actividadFormulario();
    return !!actividad &&
      actividad.id !== null &&
      this.esPendiente(actividad) &&
      this.camposFormulario(
        actividad.codigo
      ).length > 0 &&
      !this.cargandoFormulario() &&
      !this.guardandoFormulario() &&
      !this.ejecutandoAccion();
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - ACTUALIZAR CAMPO
  // =====================================================
  actualizarCampo(
    clave: string,
    valor: string
  ): void {
    const actividad = this.actividadFormulario();
    if (
      !actividad ||
      this.formularioSoloLectura() ||
      this.cargandoFormulario() ||
      this.guardandoFormulario()
    ) {
      return;
    }
    const campo = this.camposFormulario(
      actividad.codigo
    ).find(
      item => item.clave === clave
    );
    let valorNormalizado:
      string | number | null = valor;
    if (campo?.tipo === 'numero') {
      const texto = valor.trim();
      valorNormalizado = texto === ''
        ? null
        : Number(texto);
    }
    this.valoresFormulario = {
      ...this.valoresFormulario,
      [clave]: valorNormalizado
    };
    this.errorFormulario.set('');
    this.mensajeFormulario.set('');
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - ABRIR
  // =====================================================
  abrirFormulario(
    actividad: ActividadDetalleDemanda
  ): void {
    if (
      actividad.id === null ||
      this.iniciativaId === null
    ) {
      this.errorFormulario.set(
        'No se encontró la ejecución de la actividad.'
      );
      return;
    }
    if (
      this.cargandoFormulario() ||
      this.guardandoFormulario()
    ) {
      return;
    }
    const requestId = ++this.formularioRequestId;
    this.actividadFormulario.set(actividad);
    this.valoresFormulario = {};
    this.errorFormulario.set('');
    this.mensajeFormulario.set('');
    this.cargandoFormulario.set(true);
    this.demanda
      .consultarFormularioActividad(
        this.iniciativaId,
        actividad.id
      )
      .pipe(
        timeout(15000),
        takeUntil(this.destroy$),
        finalize(() => {
          if (requestId === this.formularioRequestId) {
            this.cargandoFormulario.set(false);
          }
        })
      )
      .subscribe({
        next: response => {
          if (requestId !== this.formularioRequestId) {
            return;
          }
          this.valoresFormulario = {
            ...(response.valores ?? {})
          };
        },
        error: (err: HttpErrorResponse) => {
          if (requestId !== this.formularioRequestId) {
            return;
          }
          this.errorFormulario.set(
            this.mensajeError(err)
          );
          this.notificarError(this.mensajeError(err));
        }
      });
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - VALIDACIÓN
  // =====================================================
  private validarCamposObligatorios(
    actividad: ActividadDetalleDemanda
  ): string | null {
    const campos = this.camposFormulario(
      actividad.codigo
    );
    for (const campo of campos) {
      if (!campo.requerido) {
        continue;
      }
      const valor = this.valoresFormulario[
        campo.clave
      ];
      if (
        valor === null ||
        valor === undefined ||
        (
          typeof valor === 'string' &&
          !valor.trim()
        ) ||
        (
          typeof valor === 'number' &&
          !Number.isFinite(valor)
        )
      ) {
        return (
          'Debes completar el campo obligatorio: ' +
          campo.etiqueta + '.'
        );
      }
    }
    return null;
  }
  // Validación de formato de los valores que el usuario sí diligenció.
  // No exige campos obligatorios durante el guardado del borrador.
  private validarCamposIngresados(
    actividad: ActividadDetalleDemanda
  ): string | null {
    for (const campo of this.camposFormulario(actividad.codigo)) {
      const reglas = campo as CampoFormularioDemanda & {
        longitudMaxima?: number;
        minimo?: number;
        maximo?: number;
      };
      const valor = this.valoresFormulario[campo.clave];
      if (valor === null || valor === undefined || valor === '') continue;
      const texto = String(valor).trim();
      if (!texto) continue;

      if (reglas.longitudMaxima && texto.length > reglas.longitudMaxima) {
        return `El campo ${campo.etiqueta} supera los ${reglas.longitudMaxima} caracteres.`;
      }
      if (campo.tipo === 'seleccion' && campo.opciones?.length &&
          !campo.opciones.includes(texto)) {
        return `Selecciona una opción válida para ${campo.etiqueta}.`;
      }
      if (campo.tipo === 'numero') {
        const numero = Number(valor);
        if (!Number.isFinite(numero) ||
            (reglas.minimo !== undefined && numero < reglas.minimo) ||
            (reglas.maximo !== undefined && numero > reglas.maximo)) {
          return `El valor de ${campo.etiqueta} no es válido.`;
        }
      }
      if (campo.tipo === 'url') {
        try {
          const url = new URL(texto);
          if (url.protocol !== 'https:' && url.protocol !== 'http:') {
            return `Ingresa una URL HTTP o HTTPS válida en ${campo.etiqueta}.`;
          }
        } catch {
          return `Ingresa una URL válida en ${campo.etiqueta}.`;
        }
      }
    }
    return null;
  }

  // =====================================================
  // FORMULARIOS DINÁMICOS - GUARDAR
  // =====================================================
  guardarFormulario(): void {
    const actividad = this.actividadFormulario();
    const id = this.iniciativaId;
    if (
      !actividad ||
      actividad.id === null ||
      id === null ||
      this.guardandoFormulario() ||
      this.cargandoFormulario()
    ) {
      return;
    }
    if (!this.esPendiente(actividad)) {
      this.errorFormulario.set(
        'Solo puedes guardar formularios de actividades pendientes.'
      );
      return;
    }
    if (!this.puedeGuardarFormulario()) {
      this.errorFormulario.set(
        'El formulario no está disponible para guardar.'
      );
      return;
    }
    const campos = this.camposFormulario(
      actividad.codigo
    );
    if (!campos.length) {
      this.errorFormulario.set(
        'Esta actividad no tiene campos configurados.'
      );
      return;
    }
    // Guardar es una operación de borrador: los campos obligatorios
    // se validan al finalizar la actividad, no al guardar avances.
    const errorValidacion = this.validarCamposIngresados(actividad);
    if (errorValidacion) {
      this.errorFormulario.set(errorValidacion);
      this.mensajeFormulario.set('');
      return;
    }
    const requestId = this.formularioRequestId;
    this.guardandoFormulario.set(true);
    this.errorFormulario.set('');
    this.mensajeFormulario.set('');
    this.demanda
      .guardarFormularioActividad(
        id,
        actividad.id,
        {
          valores: {
            ...this.valoresFormulario
          }
        }
      )
      .pipe(
        timeout(20000),
        takeUntil(this.destroy$),
        finalize(() =>
          requestId === this.formularioRequestId &&
          this.guardandoFormulario.set(false)
        )
      )
      .subscribe({
        next: response => {
          if (requestId !== this.formularioRequestId) {
            return;
          }
          this.valoresFormulario = {
            ...(response.valores ?? {})
          };
          this.mensajeFormulario.set(
            'Borrador guardado correctamente.'
          );
          this.notificarExito('Borrador guardado correctamente.');
        },
        error: (err: HttpErrorResponse) => {
          if (requestId !== this.formularioRequestId) {
            return;
          }
          this.errorFormulario.set(
            this.mensajeError(err)
          );
        }
      });
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - CERRAR
  // =====================================================
  cerrarFormulario(): void {
    if (
      this.cargandoFormulario() ||
      this.guardandoFormulario()
    ) {
      return;
    }
    ++this.formularioRequestId;
    this.actividadFormulario.set(null);
    this.valoresFormulario = {};
    this.errorFormulario.set('');
    this.mensajeFormulario.set('');
  }
  // =====================================================
  // FORMULARIOS DINÁMICOS - ACTIVIDAD DESDE URL
  // =====================================================
  private seleccionarActividadDesdeUrl(): void {
    const actividadId =
      this.actividadSeleccionadaId();
    if (actividadId === null) {
      return;
    }
    const actividad = this.solicitud()
      ?.actividades.find(
        item => item.id === actividadId
      );
    if (!actividad) {
      this.errorFormulario.set(
        'La actividad seleccionada no está disponible en este expediente.'
      );
      return;
    }
    this.abrirFormulario(actividad);
  }
  // =====================================================
  // ACCIONES - ABRIR
  // =====================================================
  abrirAccion(
    actividad: ActividadDetalleDemanda,
    tipo: AccionDemanda
  ): void {
    const permitida =
      tipo === 'completar'
        ? this.puedeCompletar(actividad)
        : tipo === 'aprobar'
          ? this.puedeAprobar(actividad)
          : this.puedeDevolver(actividad);
    if (!permitida) {
      return;
    }
    this.observaciones = '';
    this.horasEjecutadas = null;
    this.errorAccion.set('');
    this.mensajeExito.set('');
    this.accionSeleccionada.set({
      codigo: actividad.codigo,
      nombre: actividad.nombre,
      tipo
    });
  }
  // =====================================================
  // ACCIONES - CANCELAR
  // =====================================================
  cancelarAccion(): void {
    if (this.ejecutandoAccion()) {
      return;
    }
    this.accionSeleccionada.set(null);
    this.observaciones = '';
    this.horasEjecutadas = null;
    this.errorAccion.set('');
  }
  // =====================================================
  // ACCIONES - CONFIRMAR
  // =====================================================
  async confirmarAccion(): Promise<void> {
    const accion = this.accionSeleccionada();
    const id = this.iniciativaId;
    if (
      !accion ||
      id === null ||
      this.ejecutandoAccion() ||
      this.guardandoFormulario()
    ) {
      return;
    }
    const observaciones =
      this.observaciones.trim();
    if (!observaciones) {
      this.errorAccion.set(
        accion.tipo === 'devolver'
          ? 'Debes indicar el motivo de la devolución.'
          : 'Debes registrar las observaciones.'
      );
      return;
    }
    if (
      accion.tipo === 'completar' &&
      this.horasEjecutadas !== null &&
      (
        !Number.isFinite(this.horasEjecutadas) ||
        this.horasEjecutadas < 0
      )
    ) {
      this.errorAccion.set(
        'Las horas ejecutadas deben ser un número mayor o igual a cero.'
      );
      return;
    }
    const actividadActual =
      this.solicitud()?.actividades.find(
        actividad =>
          actividad.codigo === accion.codigo &&
          this.esPendiente(actividad)
      );
    if (!actividadActual) {
      this.errorAccion.set(
        'La actividad ya no aparece como pendiente. Actualiza el expediente.'
      );
      return;
    }
    const permitida =
      accion.tipo === 'completar'
        ? this.puedeCompletar(actividadActual)
        : accion.tipo === 'aprobar'
          ? this.puedeAprobar(actividadActual)
          : this.puedeDevolver(actividadActual);
    if (!permitida) {
      this.errorAccion.set(
        'Esta acción no está habilitada para la actividad.'
      );
      return;
    }
    // Confirmación explícita antes de cambiar el estado del workflow.
    const etiquetas = {
      completar: { verbo: 'completar', sustantivo: 'finalización' },
      aprobar: { verbo: 'aprobar', sustantivo: 'aprobación' },
      devolver: { verbo: 'devolver', sustantivo: 'devolución' }
    } as const;
    const etiqueta = etiquetas[accion.tipo];
    const confirmacion = await Swal.fire({
      title: `¿Confirmar ${etiqueta.sustantivo}?`,
      text: `Actividad ${accion.codigo} · ${accion.nombre}. Esta operación actualizará el flujo de demanda.`,
      icon: accion.tipo === 'devolver' ? 'warning' : 'question',
      showCancelButton: true,
      confirmButtonText: `Sí, ${etiqueta.verbo}`,
      cancelButtonText: 'Cancelar',
      confirmButtonColor: accion.tipo === 'devolver' ? '#b45309' : '#116f3a',
      cancelButtonColor: '#64748b',
      reverseButtons: true,
      focusCancel: true,
      allowOutsideClick: true
    });
    if (!confirmacion.isConfirmed || this.accionSeleccionada() !== accion || this.ejecutandoAccion()) {
      return;
    }
    this.ejecutandoAccion.set(true);
    this.errorAccion.set('');
    this.mensajeExito.set('');
    let peticion;
    // ---------------------------------------------
    // REGISTRAR AVANCE
    // ---------------------------------------------
    if (accion.tipo === 'completar') {
      peticion = this.demanda.completarActividad(
        id,
        accion.codigo,
        {
          observaciones,
          horasEjecutadas: this.horasEjecutadas
        }
      );
    // ---------------------------------------------
    // FASE 1 - EVALUACIÓN
    // ---------------------------------------------
    } else if (accion.codigo === '1.2') {
      peticion = accion.tipo === 'aprobar'
        ? this.demanda.aprobarSolicitud(
            id,
            { observaciones }
          )
        : this.demanda.devolverSolicitud(
            id,
            { observaciones }
          );
    // ---------------------------------------------
    // FASE 2 - HISTORIA FUNCIONAL
    // ---------------------------------------------
    } else if (accion.codigo === '2.5') {
      peticion = accion.tipo === 'aprobar'
        ? this.demanda.aprobarHistoriaFuncional(
            id,
            { observaciones }
          )
        : this.demanda.devolverHistoriaFuncional(
            id,
            { observaciones }
          );
    // ---------------------------------------------
    // APROBACIONES GENÉRICAS
    // ---------------------------------------------
    } else {
      peticion = accion.tipo === 'aprobar'
        ? this.demanda.aprobarActividad(
            id,
            accion.codigo,
            { observaciones }
          )
        : this.demanda.devolverActividad(
            id,
            accion.codigo,
            { observaciones }
          );
    }
    peticion
      .pipe(
        timeout(20000),
        takeUntil(this.destroy$),
        finalize(() =>
          this.ejecutandoAccion.set(false)
        )
      )
      .subscribe({
        next: () => {
          const nombreAccion =
            accion.tipo === 'completar'
              ? 'completada'
              : accion.tipo === 'aprobar'
                ? 'aprobada'
                : 'devuelta';
          this.accionSeleccionada.set(null);
          this.observaciones = '';
          this.horasEjecutadas = null;
          this.mensajeExito.set(
            `Actividad ${accion.codigo} ${nombreAccion} correctamente.`
          );
          this.consultar(id);
          this.notificarExito(`Actividad ${accion.codigo} ${nombreAccion} correctamente.`);
        },
        error: (err: HttpErrorResponse) => {
          this.notificarError(this.mensajeError(err));
          console.error(
            '[DEMANDA] Error ejecutando acción:',
            err
          );
          this.errorAccion.set(
            this.mensajeError(err)
          );
        }
      });
  }
  // =====================================================
  // NOTIFICACIONES CORPORATIVAS
  // =====================================================
  private notificarExito(mensaje: string): void {
    void Swal.fire({
      toast: true,
      position: 'top-end',
      icon: 'success',
      title: mensaje,
      showConfirmButton: false,
      timer: 3500,
      timerProgressBar: true,
      customClass: { popup: 'rounded-xl' }
    });
  }

  private notificarError(mensaje: string): void {
    void Swal.fire({
      title: 'No fue posible completar la operación',
      text: mensaje,
      icon: 'error',
      confirmButtonText: 'Entendido',
      confirmButtonColor: '#116f3a'
    });
  }

  // =====================================================
  // ACTIVIDADES POR FASE
  // =====================================================
  actividadesDeFase(
    fase: number
  ): ActividadDetalleDemanda[] {
    return (
      this.solicitud()?.actividades ?? []
    ).filter(
      actividad =>
        actividad.codigo?.split('.')[0] ===
        String(fase)
    );
  }
  // =====================================================
  // INDICADORES
  // =====================================================
  actividadesCompletadas(): number {
    return (
      this.solicitud()?.actividades ?? []
    ).filter(actividad => {
      const estado = (
        actividad.estado ?? ''
      ).toUpperCase();
      return estado.includes('APROB') ||
        estado.includes('COMPLET') ||
        estado.includes('FINALIZ');
    }).length;
  }
  get totalAsignaciones(): number {
    return this.asignaciones().length;
  }
  get totalEventos(): number {
    return this.historial().length;
  }
  // =====================================================
  // ESTILOS POR ESTADO
  // =====================================================
  estadoClase(
    estado: string | null | undefined
  ): string {
    const valor = (
      estado ?? ''
    ).toUpperCase();
    if (
      valor.includes('APROB') ||
      valor.includes('COMPLET') ||
      valor.includes('FINALIZ')
    ) {
      return 'estado-ok';
    }
    if (
      valor.includes('DEVUEL') ||
      valor.includes('RECHAZ') ||
      valor.includes('BLOQUE')
    ) {
      return 'estado-alerta';
    }
    if (
      valor.includes('PEND') ||
      valor.includes('CURSO') ||
      valor.includes('PROCES')
    ) {
      return 'estado-pendiente';
    }
    return 'estado-neutral';
  }
  // =====================================================
  // MENSAJES DE ERROR HTTP
  // =====================================================
  private mensajeError(
    err: HttpErrorResponse
  ): string {
    const mensajeBackend =
      typeof err.error?.detail === 'string'
        ? err.error.detail
        : typeof err.error?.message === 'string'
          ? err.error.message
          : '';
    switch (err.status) {
      case 0:
        return 'No fue posible conectar con el backend.';
      case 400:
        return mensajeBackend ||
          'La información enviada no es válida.';
      case 401:
        return 'Tu sesión ha expirado. Inicia sesión nuevamente.';
      case 403:
        return 'No tienes permisos o no eres el responsable asignado.';
      case 404:
        return mensajeBackend ||
          'No se encontró el recurso solicitado.';
      case 409:
        return mensajeBackend ||
          'La operación no cumple las condiciones del motor. ' +
          'Actualiza el expediente.';
      case 500:
        return 'El servidor presentó un error.';
      default:
        return mensajeBackend ||
          'No fue posible completar la operación.';
    }
  }
}
