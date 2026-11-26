import {

  Component,

  computed,

  inject,

  signal

} from '@angular/core';

import {

  ActivatedRoute,
  Router,

  RouterLink

} from '@angular/router';

import Swal from 'sweetalert2';
import { HttpErrorResponse } from '@angular/common/http';
import { DemandaService } from '../../services/demanda.service';

import {

  forkJoin

} from 'rxjs';

import {

  BacklogService

} from '../../services/backlog.service';

import {

  TrazabilidadService

} from '../../services/trazabilidad.service';

import {

  BacklogItem

} from '../../core/models/backlog-item.model';

import {

  EtapaIniciativa

} from '../../core/models/etapa-iniciativa.model';

import {

  Seguimiento

} from '../../core/models/seguimiento.model';

import {

  SeguimientoForm,

  SeguimientoData

} from '../../shared/seguimiento-form/seguimiento-form';

import {

  IniciativaForm

} from '../../shared/iniciativa-form/iniciativa-form';

@Component({

  selector: 'app-backlog-detail',

  imports: [

    RouterLink,

    SeguimientoForm,

    IniciativaForm

  ],

  templateUrl:

    './backlog-detail.html',

  styleUrl:

    './backlog-detail.css'

})

export class BacklogDetail {

  // =========================================================

  // SERVICIOS

  // =========================================================

  private readonly route =

    inject(ActivatedRoute);

  private readonly router = inject(Router);
  private readonly demandaService = inject(DemandaService);
  readonly consultandoExpedienteDemanda = signal(false);

  private readonly backlogService =

    inject(BacklogService);

  private readonly trazabilidadService =

    inject(TrazabilidadService);

  // =========================================================

  // IDENTIFICADOR

  // =========================================================

  readonly numero = Number(

    this.route

      .snapshot

      .paramMap

      .get('id')

  );

  // =========================================================

  // INICIATIVA REACTIVA

  // =========================================================

  readonly item = computed(() =>

    this.backlogService

      .items()

      .find(

        item =>

          item.numero ===

          this.numero

      )

  );

  // =========================================================

  // TRAZABILIDAD

  // =========================================================

  readonly etapas =

    signal<EtapaIniciativa[]>([]);

  readonly seguimientos =

    signal<Seguimiento[]>([]);

  readonly cargandoTrazabilidad =

    signal(false);

  readonly errorTrazabilidad =

    signal(false);

  // =========================================================

  // ETAPA ACTUAL

  // =========================================================

  readonly etapaActual =

    computed<EtapaIniciativa | null>(() => {

      return this.etapas()

        .find(

          etapa =>

            etapa.activa

        ) ?? null;

    });

  // =========================================================

  // HISTORIAL ORDENADO

  // =========================================================

  readonly etapasOrdenadas =

    computed(() => {

      return [

        ...this.etapas()

      ].sort(

        (a, b) =>

          new Date(

            b.fechaInicio

          ).getTime()

          -

          new Date(

            a.fechaInicio

          ).getTime()

      );

    });

  // =========================================================

  // CONSTRUCTOR

  // =========================================================

  constructor() {

    /*

     * El BacklogService ya mantiene la iniciativa

     * principal.

     *

     * Aquí cargamos exclusivamente la nueva

     * trazabilidad:

     *

     * - etapas

     * - seguimientos

     */

    this.cargarTrazabilidad();

  }

  // =========================================================

  // CARGAR TRAZABILIDAD

  // =========================================================

  cargarTrazabilidad(): void {

    const iniciativaId =

      this.obtenerIniciativaId();

    if (!iniciativaId) {

      console.warn(

        'La iniciativa todavía no está disponible para cargar trazabilidad.'

      );

      return;

    }

    this.cargandoTrazabilidad

      .set(true);

    this.errorTrazabilidad

      .set(false);

    forkJoin({

      etapas:

        this.trazabilidadService

          .obtenerEtapas(

            iniciativaId

          ),

      seguimientos:

        this.trazabilidadService

          .obtenerSeguimientos(

            iniciativaId

          )

    }).subscribe({

      next: ({

        etapas,

        seguimientos

      }) => {

        this.etapas

          .set(

            etapas ?? []

          );

        this.seguimientos

          .set(

            seguimientos ?? []

          );

        this.cargandoTrazabilidad

          .set(false);

        console.log(

          'Etapas cargadas:',

          etapas

        );

        console.log(

          'Seguimientos cargados:',

          seguimientos

        );

      },

      error: error => {

        console.error(

          'Error cargando trazabilidad:',

          error

        );

        this.cargandoTrazabilidad

          .set(false);

        this.errorTrazabilidad

          .set(true);

      }

    });

  }

  // =========================================================

  // OBTENER ID REAL DE LA INICIATIVA

  // =========================================================

  private obtenerIniciativaId():

    number | null {

    const iniciativa =

      this.item();

    if (

      !iniciativa?.id

    ) {

      return null;

    }

    return iniciativa.id;

  }

  // =========================================================

  // SEGUIMIENTOS POR ETAPA

  // =========================================================

  // =========================================================
  // NAVEGACIÓN AL EXPEDIENTE DE DEMANDA
  // =========================================================

  abrirExpedienteDemanda(): void {
    if (this.consultandoExpedienteDemanda()) return;

    const iniciativaId = this.obtenerIniciativaId();
    if (!iniciativaId) {
      void Swal.fire({
        icon: 'warning',
        title: 'Iniciativa no disponible',
        text: 'No fue posible identificar la iniciativa para consultar su expediente.',
        confirmButtonColor: '#116f3a'
      });
      return;
    }

    this.consultandoExpedienteDemanda.set(true);

    // El servicio existente consulta por ID real de iniciativa.
    // No confundirlo con el numero mostrado en /backlog/:id.
    this.demandaService.consultarSolicitud(iniciativaId).subscribe({
      next: solicitud => {
        this.consultandoExpedienteDemanda.set(false);
        if (!solicitud) {
          void Swal.fire({
            icon: 'info',
            title: 'Expediente no disponible',
            text: 'El servicio no devolvió un expediente asociado a esta iniciativa.',
            confirmButtonColor: '#116f3a'
          });
          return;
        }

        void this.router.navigate(['/demanda/solicitudes', iniciativaId]);
      },
      error: (error: HttpErrorResponse) => {
        this.consultandoExpedienteDemanda.set(false);
        const mensajes: Record<number, { titulo: string; texto: string }> = {
          0: {
            titulo: 'Servicio no disponible',
            texto: 'No se pudo establecer conexión con el servicio de demanda. Intenta nuevamente.'
          },
          401: {
            titulo: 'Sesión no autorizada',
            texto: 'Tu sesión no permite consultar este expediente. Vuelve a autenticarte.'
          },
          403: {
            titulo: 'Acceso restringido',
            texto: 'No tienes permisos para consultar el expediente de esta iniciativa.'
          },
          404: {
            titulo: 'Sin expediente de demanda',
            texto: 'Esta iniciativa no tiene un expediente de demanda registrado. Puedes continuar gestionándola desde Backlog.'
          }
        };
        const mensaje = mensajes[error.status] ?? {
          titulo: 'No se pudo consultar el expediente',
          texto: 'Ocurrió un error al consultar Gestión de la Demanda. Intenta nuevamente.'
        };
        void Swal.fire({
          icon: error.status === 404 ? 'info' : 'warning',
          title: mensaje.titulo,
          text: mensaje.texto,
          confirmButtonText: 'Entendido',
          confirmButtonColor: '#116f3a'
        });
      }
    });
  }

  seguimientosPorEtapa(

    etapaId: number

  ): Seguimiento[] {

    return this.seguimientos()

      .filter(

        seguimiento =>

          seguimiento

            .etapaIniciativaId ===

          etapaId

      )

      .sort(

        (a, b) =>

          new Date(

            b.createdAt

          ).getTime()

          -

          new Date(

            a.createdAt

          ).getTime()

      );

  }

  // =========================================================

  // CANTIDAD DE SEGUIMIENTOS POR ETAPA

  // =========================================================

  totalSeguimientosEtapa(

    etapaId: number

  ): number {

    return this.seguimientosPorEtapa(

      etapaId

    ).length;

  }

  // =========================================================

  // MODAL SEGUIMIENTO

  // =========================================================

  readonly mostrarSeguimiento =

    signal(false);

  abrirSeguimiento(): void {

    this.mostrarSeguimiento

      .set(true);

  }

  cerrarSeguimiento(): void {

    this.mostrarSeguimiento

      .set(false);

  }

  // =========================================================

  // GUARDAR SEGUIMIENTO

  // =========================================================

  guardarSeguimiento(

    seguimiento: SeguimientoData

  ): void {

    const iniciativaId =

      this.obtenerIniciativaId();

    if (!iniciativaId) {

      Swal.fire({

        icon:

          'error',

        title:

          'No se pudo guardar',

        text:

          'No fue posible identificar la iniciativa en el backend.',

        confirmButtonText:

          'Entendido',

        confirmButtonColor:

          '#b91c1c',

        iconColor:

          '#b91c1c',

        background:

          '#ffffff',

        color:

          '#0f172a'

      });

      return;

    }

    // =======================================================

    // MOSTRAR CARGA

    // =======================================================

    Swal.fire({

      title:

        'Guardando seguimiento...',

      text:

        'Estamos registrando la gestión de la iniciativa.',

      allowOutsideClick:

        false,

      allowEscapeKey:

        false,

      showConfirmButton:

        false,

      background:

        '#ffffff',

      color:

        '#0f172a',

      didOpen: () => {

        Swal.showLoading();

      }

    });

    // =======================================================

    // REQUEST REAL AL BACKEND

    // =======================================================

    this.trazabilidadService

      .crearSeguimiento(

        iniciativaId,

        {

          comentario:

            seguimiento.observacion,

          estadoNuevo:

            seguimiento.estado,

          diasPlanificados:

            seguimiento.diasPlanificados,

          responsable:

            seguimiento.responsable

        }

      )

      .subscribe({

        next: creado => {

          console.log(

            'Seguimiento registrado:',

            creado

          );

          this.mostrarSeguimiento

            .set(false);

          // =================================================

          // REFRESCAR TRAZABILIDAD

          // =================================================

          this.recargarDespuesSeguimiento();

          Swal.fire({

            icon:

              'success',

            title:

              creado.estadoAnterior !==

              creado.estadoNuevo

                ? 'Etapa actualizada'

                : 'Seguimiento registrado',

            text:

              creado.estadoAnterior !==

              creado.estadoNuevo

                ? 'El seguimiento fue registrado y la iniciativa avanzó de etapa correctamente.'

                : 'El seguimiento fue guardado correctamente en la etapa actual.',

            confirmButtonText:

              'Aceptar',

            confirmButtonColor:

              '#15803d',

            iconColor:

              '#15803d',

            background:

              '#ffffff',

            color:

              '#0f172a',

            customClass: {

              popup:

                'rounded-3xl',

              confirmButton:

                'rounded-xl px-6 py-2.5 font-semibold'

            }

          });

        },

        error: error => {

          console.error(

            'Error registrando seguimiento:',

            error

          );

          let mensaje =

            'Ocurrió un error al registrar el seguimiento.';

          if (

            error?.status === 401

          ) {

            mensaje =

              'Tu sesión no está autorizada para realizar esta operación.';

          } else if (

            error?.status === 403

          ) {

            mensaje =

              'No tienes permisos para registrar seguimientos.';

          } else if (

            error?.status === 404

          ) {

            mensaje =

              'La iniciativa ya no existe en el backend.';

          } else if (

            error?.error?.message

          ) {

            mensaje =

              error.error.message;

          }

          Swal.fire({

            icon:

              'error',

            title:

              'No se pudo guardar',

            text:

              mensaje,

            confirmButtonText:

              'Entendido',

            confirmButtonColor:

              '#b91c1c',

            iconColor:

              '#b91c1c',

            background:

              '#ffffff',

            color:

              '#0f172a',

            customClass: {

              popup:

                'rounded-3xl',

              confirmButton:

                'rounded-xl px-6 py-2.5 font-semibold'

            }

          });

        }

      });

  }

  // =========================================================

  // RECARGAR DESPUÉS DEL SEGUIMIENTO

  // =========================================================

  private recargarDespuesSeguimiento():

    void {

    /*

     * Spring Boot es la fuente de verdad.

     *

     * Después del POST volvemos a consultar:

     *

     * - etapas

     * - seguimientos

     *

     * De esta manera Angular no intenta reproducir

     * la lógica de transición del backend.

     */

    this.cargarTrazabilidad();

    /*

     * Si el seguimiento cambió de estado, Spring

     * también modificó la iniciativa.

     *

     * Recargamos el backlog para que:

     *

     * item()

     * Kanban

     * dashboard

     *

     * reciban el nuevo estado.

     */

      this.backlogService.cargar();

  }

  // =========================================================

  // MODAL EDITAR

  // =========================================================

  readonly mostrarEdicion =

    signal(false);

  abrirEdicion(): void {

    this.mostrarEdicion

      .set(true);

  }

  cerrarEdicion(): void {

    this.mostrarEdicion

      .set(false);

  }

  // =========================================================

  // GUARDAR EDICIÓN

  // =========================================================

  guardarEdicion(

    cambios: BacklogItem

  ): void {

    console.log(

      'Cambios recibidos desde formulario:',

      cambios

    );

    const peticion =

      this.backlogService

        .actualizar(

          this.numero,

          cambios

        );

    // =======================================================

    // VALIDACIÓN

    // =======================================================

    if (!peticion) {

      console.error(

        'No fue posible actualizar la iniciativa:',

        this.numero

      );

      Swal.fire({

        icon:

          'error',

        title:

          'No se pudo actualizar',

        text:

          'No fue posible identificar la iniciativa en el backend.',

        confirmButtonText:

          'Entendido',

        confirmButtonColor:

          '#b91c1c',

        iconColor:

          '#b91c1c',

        background:

          '#ffffff',

        color:

          '#0f172a'

      });

      return;

    }

    // =======================================================

    // MOSTRAR CARGA

    // =======================================================

    Swal.fire({

      title:

        'Guardando cambios...',

      text:

        'Estamos actualizando la iniciativa.',

      allowOutsideClick:

        false,

      allowEscapeKey:

        false,

      showConfirmButton:

        false,

      background:

        '#ffffff',

      color:

        '#0f172a',

      didOpen: () => {

        Swal.showLoading();

      }

    });

    // =======================================================

    // EJECUTAR PUT

    // =======================================================

    peticion.subscribe({

      next: actualizado => {

        console.log(

          'Iniciativa actualizada:',

          actualizado

        );

        /*

         * El BacklogService ya actualizó el signal.

         * Por lo tanto item() se refresca automáticamente.

         */

        this.mostrarEdicion

          .set(false);

        Swal.fire({

          icon:

            'success',

          title:

            'Iniciativa actualizada',

          text:

            'Los cambios fueron guardados correctamente.',

          confirmButtonText:

            'Aceptar',

          confirmButtonColor:

            '#15803d',

          iconColor:

            '#15803d',

          background:

            '#ffffff',

          color:

            '#0f172a',

          customClass: {

            popup:

              'rounded-3xl',

            confirmButton:

              'rounded-xl px-6 py-2.5 font-semibold'

          }

        });

      },

      error: error => {

        console.error(

          'Error actualizando iniciativa:',

          error

        );

        let mensaje =

          'Ocurrió un error al actualizar la iniciativa.';

        if (

          error?.status === 401

        ) {

          mensaje =

            'Tu sesión no está autorizada para realizar esta operación.';

        } else if (

          error?.status === 403

        ) {

          mensaje =

            'No tienes permisos para actualizar iniciativas.';

        } else if (

          error?.status === 404

        ) {

          mensaje =

            'La iniciativa ya no existe en el backend.';

        } else if (

          error?.error?.message

        ) {

          mensaje =

            error.error.message;

        }

        Swal.fire({

          icon:

            'error',

          title:

            'No se pudo actualizar',

          text:

            mensaje,

          confirmButtonText:

            'Entendido',

          confirmButtonColor:

            '#b91c1c',

          iconColor:

            '#b91c1c',

          background:

            '#ffffff',

          color:

            '#0f172a',

          customClass: {

            popup:

              'rounded-3xl',

            confirmButton:

              'rounded-xl px-6 py-2.5 font-semibold'

          }

        });

      }

    });

  }

  // =========================================================

  // INFORMACIÓN CALCULADA

  // =========================================================

  readonly tieneCostos =

    computed(() => {

      const item =

        this.item();

      return !!(

        item?.costoDesarrollo ||

        item?.costoPruebas

      );

    });

  // =========================================================

  // UTILIDADES DE ETAPA

  // =========================================================

  claseCumplimiento(

    estado?: string | null

  ): string {

    switch (

      estado

        ?.trim()

        .toUpperCase()

    ) {

      case 'CUMPLIDA':

        return `

          bg-emerald-50

          text-emerald-700

          border-emerald-200

        `;

      case 'EN_TIEMPO':

        return `

          bg-green-50

          text-green-700

          border-green-200

        `;

      case 'POR_VENCER':

        return `

          bg-amber-50

          text-amber-700

          border-amber-200

        `;

      case 'VENCIDA':

        return `

          bg-red-50

          text-red-700

          border-red-200

        `;

      default:

        return `

          bg-slate-50

          text-slate-600

          border-slate-200

        `;

    }

  }

  textoCumplimiento(

    estado?: string | null

  ): string {

    switch (

      estado

        ?.trim()

        .toUpperCase()

    ) {

      case 'CUMPLIDA':

        return 'Cumplida';

      case 'EN_TIEMPO':

        return 'En tiempo';

      case 'POR_VENCER':

        return 'Por vencer';

      case 'VENCIDA':

        return 'Vencida';

      case 'SIN_PLANIFICACION':

        return 'Sin planificación';

      default:

        return estado || 'Sin información';

    }

  }

  // =========================================================

  // FECHAS

  // =========================================================

  formatearFecha(

    fecha?: string | null

  ): string {

    if (!fecha) {

      return 'No definida';

    }

    const valor =

      new Date(fecha);

    if (

      Number.isNaN(

        valor.getTime()

      )

    ) {

      return 'No definida';

    }

    return new Intl.DateTimeFormat(

      'es-CO',

      {

        day:

          '2-digit',

        month:

          'short',

        year:

          'numeric'

      }

    ).format(

      valor

    );

  }

  formatearFechaHora(

    fecha?: string | null

  ): string {

    if (!fecha) {

      return 'No registrada';

    }

    const valor =

      new Date(fecha);

    if (

      Number.isNaN(

        valor.getTime()

      )

    ) {

      return 'No registrada';

    }

    return new Intl.DateTimeFormat(

      'es-CO',

      {

        day:

          '2-digit',

        month:

          'short',

        year:

          'numeric',

        hour:

          '2-digit',

        minute:

          '2-digit'

      }

    ).format(

      valor

    );

  }

  // =========================================================

  // UTILIDADES EXISTENTES

  // =========================================================

  limpiarEstado(estado: string | null | undefined): string {

  if (!estado?.trim()) {

    return 'Sin estado';

  }

  return estado

    .replace(/^\d+\.\s*/, '')

    .trim();

}

  claseEstado(

    estado?: string

  ): string {

    const valor =

      estado

        ?.toLowerCase() ??

      '';

    if (

      valor.includes(

        'desplegado'

      )

    ) {

      return `

        bg-brand-green-soft

        text-brand-green

      `;

    }

    if (

      valor.includes(

        'bloqueado'

      )

    ) {

      return `

        bg-brand-red-soft

        text-brand-red

      `;

    }

    if (

      valor.includes(

        'desarrollo'

      )

    ) {

      return `

        bg-amber-50

        text-amber-700

      `;

    }

    if (

      valor.includes('pruebas') ||

      valor.includes('certificación')

    ) {

      return `

        bg-blue-50

        text-blue-700

      `;

    }

    if (

      valor.includes(

        'requerimiento'

      )

    ) {

      return `

        bg-violet-50

        text-violet-700

      `;

    }

    if (

      valor.includes(

        'diseño'

      )

    ) {

      return `

        bg-cyan-50

        text-cyan-700

      `;

    }

    return `

      bg-slate-100

      text-slate-600

    `;

  }

  iniciales(

    nombre?: string | null

  ): string {

    if (

      !nombre?.trim()

    ) {

      return '--';

    }

    return nombre

      .trim()

      .split(/\s+/)

      .slice(0, 2)

      .map(

        palabra =>

          palabra.charAt(0)

      )

      .join('')

      .toUpperCase();

  }

  valorTexto(

    valor?: string | null

  ): string {

    return (

      valor?.trim() ||

      'No registrado'

    );

  }

}