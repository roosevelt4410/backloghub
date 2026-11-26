import {

  Component,

  computed,

  inject,

  signal

} from '@angular/core';

import { CommonModule } from '@angular/common';

import { forkJoin } from 'rxjs';

import {

  GestionCapacidadService

} from '../../services/gestion-capacidad.service';

import {

  GestionCapacidad,

  ResumenCapacidadRol

} from '../../core/models/gestion-capacidad.model';

import {

  RouterLink

} from '@angular/router';

import {

  BacklogService

} from '../../services/backlog.service';

import {

  BacklogItem

} from '../../core/models/backlog-item.model';

interface IndicadorDashboard {

  titulo: string;

  valor: number;

  detalle: string;

  tipo: 'green' | 'red';

}

interface SegmentoTamanoDonut {

  tamano: 'S' | 'M' | 'L';

  nombre: string;

  cantidad: number;

  horas: number;

  porcentajeHoras: number;

  porcentajeIniciativas: number;

  offset: number;

  color: string;

}

interface AlertaGestion {

  item: BacklogItem;

  tipo:

    | 'bloqueada'

    | 'sin-responsable'

    | 'sin-prioridad'

    | 'sin-estimacion';

  titulo: string;

  descripcion: string;

  nivel:

    | 'critico'

    | 'atencion'

    | 'revision';

}

interface EsfuerzoTalento {

  nombre: string;

  iniciativas: number;

  esfuerzoEstimado: number;

  enDesarrollo: number;

  bloqueadas: number;

  sinEstimacion: number;

}

interface CargaIngenieroGrafico {

  nombre: string;

  horas: number;

  iniciativas: number;

  porcentaje: number;

}

interface ComparacionCapacidadGrafico {

  rol: string;

  capacidad: number;

  demanda: number;

  disponible: number;

  porcentajeDemanda: number;

  porcentajeCapacidad: number;

  estado: string;

}

@Component({

  selector: 'app-dashboard',

  imports: [

    RouterLink,CommonModule

  ],

  templateUrl:

    './dashboard.html',

  styleUrl:

    './dashboard.css'

})

export class Dashboard {

  // ============================================================

// GRÁFICO EJECUTIVO - DISTRIBUCIÓN POR TAMAÑO

// ============================================================

readonly segmentoDonutActivo =

  signal<'S' | 'M' | 'L' | null>(null);

// ------------------------------------------------------------

// PERIODO QUE ESTÁ VISUALIZANDO CAPACIDAD

// ------------------------------------------------------------

readonly periodoCapacidadSeleccionado =

  computed(() => this.periodoCapacidad());

// ------------------------------------------------------------

// DISTRIBUCIÓN S / M / L

// ------------------------------------------------------------

// ------------------------------------------------------------

// SEGMENTO SELECCIONADO

// ------------------------------------------------------------

// ------------------------------------------------------------

// TOTAL HORAS REPRESENTADAS EN EL DONUT

// ------------------------------------------------------------

// ------------------------------------------------------------

// DISTRIBUCIÓN S / M / L

// ------------------------------------------------------------

readonly donutTamano =

  computed<SegmentoTamanoDonut[]>(() => {

    const iniciativas =

      this.backlogPeriodoCapacidad();

    const configuracion = [

      {

        tamano: 'S' as const,

        nombre: 'Pequeño',

        color: '#10b981'

      },

      {

        tamano: 'M' as const,

        nombre: 'Mediano',

        color: '#f59e0b'

      },

      {

        tamano: 'L' as const,

        nombre: 'Grande',

        color: '#ef4444'

      }

    ];

    const totalIniciativas =

      iniciativas.length;

    const totalHoras =

      iniciativas.reduce(

        (

          total: number,

          item: BacklogItem

        ) =>

          total +

          Number(item.tiempoEstimado ?? 0),

        0

      );

    let offset = 0;

    return configuracion.map(config => {

      const iniciativasTamano =

        iniciativas.filter(

          (item: BacklogItem) =>

            this.normalizarTamano(

              item.tamano

            ) === config.tamano

        );

      const cantidad =

        iniciativasTamano.length;

      const horas =

        iniciativasTamano.reduce(

          (

            total: number,

            item: BacklogItem

          ) =>

            total +

            Number(

              item.tiempoEstimado ?? 0

            ),

          0

        );

      const porcentajeIniciativas =

        totalIniciativas > 0

          ? (

              cantidad /

              totalIniciativas

            ) * 100

          : 0;

      const porcentajeHoras =

        totalHoras > 0

          ? (

              horas /

              totalHoras

            ) * 100

          : 0;

      const dashArray =

        `${porcentajeHoras} ${100 - porcentajeHoras}`;

      const dashOffset =

        -offset;

      offset += porcentajeHoras;

      return {

        tamano: config.tamano,

        nombre: config.nombre,

        cantidad,

        horas,

        porcentajeHoras,

        porcentajeIniciativas,

        offset: dashOffset,

        color: config.color

      };

    });

  });

// ------------------------------------------------------------

// SEGMENTO SELECCIONADO

// ------------------------------------------------------------

readonly tamanoSeleccionado =

  computed<SegmentoTamanoDonut | null>(() => {

    const activo =

      this.segmentoDonutActivo();

    if (!activo) {

      return null;

    }

    return (

      this.donutTamano()

        .find(

          item =>

            item.tamano === activo

        ) ?? null

    );

  });

// ------------------------------------------------------------

// TOTAL HORAS REPRESENTADAS EN EL DONUT

// ------------------------------------------------------------

readonly totalHorasBacklogTamano =

  computed(() =>

    this.donutTamano()

      .reduce(

        (

          total: number,

          item: SegmentoTamanoDonut

        ) =>

          total + item.horas,

        0

      )

  );

// ------------------------------------------------------------

// TOTAL INICIATIVAS REPRESENTADAS

// ------------------------------------------------------------

readonly totalIniciativasTamano =

  computed(() =>

    this.donutTamano()

      .reduce(

        (

          total: number,

          item: SegmentoTamanoDonut

        ) =>

          total + item.cantidad,

        0

      )

  );

// ------------------------------------------------------------

// TAMAÑO QUE MÁS HORAS CONCENTRA

// ------------------------------------------------------------

readonly tamanoDominante =

  computed<SegmentoTamanoDonut | null>(() => {

    const segmentos =

      this.donutTamano();

    if (!segmentos.length) {

      return null;

    }

    return segmentos.reduce(

      (

        mayor: SegmentoTamanoDonut,

        actual: SegmentoTamanoDonut

      ) =>

        actual.horas > mayor.horas

          ? actual

          : mayor

    );

  });

cambiarPeriodoCapacidad(

  periodo: string

): void {

  this.periodoCapacidad.set(periodo);

}

// ------------------------------------------------------------

// TOTAL INICIATIVAS REPRESENTADAS

// ------------------------------------------------------------

// ------------------------------------------------------------

// TAMAÑO QUE MÁS HORAS CONCENTRA

// ------------------------------------------------------------

// ------------------------------------------------------------

// NORMALIZACIÓN DE LOS DATOS REALES

// ------------------------------------------------------------

  // =========================================================

  // SERVICIO

  // =========================================================

  private readonly backlogService =

    inject(BacklogService);

    private readonly gestionCapacidadService =

  inject(GestionCapacidadService);

  readonly backlog =

  this.backlogService.items;

  // =========================================================

  // BACKLOG REACTIVO

  // =========================================================

// =========================================================

// CAPACIDAD EJECUTIVA

// =========================================================

readonly periodoCapacidad =

  signal('SP5');

  readonly periodosCapacidad = computed(() => {

  const periodosBase = [

    'SP0',

    'SP1',

    'SP2',

    'SP3',

    'SP4',

    'SP5'

  ];

  const periodosBacklog = this.backlog()

    .map(item => item.sprint?.trim())

    .filter(

      (sprint): sprint is string =>

        !!sprint

    );

  return [

    ...new Set([

      ...periodosBase,

      ...periodosBacklog

    ])

  ].sort(

    (a, b) =>

      this.numeroSprint(a) -

      this.numeroSprint(b)

  );

});

readonly capacidadPersonas =

  signal<GestionCapacidad[]>([]);

readonly capacidadRoles =

  signal<ResumenCapacidadRol[]>([]);

readonly cargandoCapacidad =

  signal(false);

readonly errorCapacidad =

  signal<string | null>(null);

// =========================================================

// TOTALES DE CAPACIDAD

// =========================================================

readonly capacidadTotal =

  computed(() =>

    this.capacidadRoles()

      .reduce(

        (total, rol) =>

          total + Number(rol.capacidadInstalada || 0),

        0

      )

  );

readonly esfuerzoTotal =

  computed(() =>

    this.capacidadRoles()

      .reduce(

        (total, rol) =>

          total + Number(rol.esfuerzoAsignado || 0),

        0

      )

  );

readonly capacidadDisponibleTotal =

  computed(() =>

    this.capacidadRoles()

      .reduce(

        (total, rol) =>

          total + Number(rol.capacidadDisponible || 0),

        0

      )

  );

readonly porcentajeUtilizacionGlobal =

  computed(() => {

    const capacidad =

      this.capacidadTotal();

    if (capacidad <= 0) {

      return 0;

    }

    return Math.round(

      (

        this.esfuerzoTotal() /

        capacidad

      ) *

      1000

    ) / 10;

  });

// =========================================================

// INFORMACIÓN EJECUTIVA

// =========================================================

readonly totalPersonasCapacidad =

  computed(() =>

    this.capacidadRoles()

      .reduce(

        (total, rol) =>

          total + Number(rol.totalPersonas || 0),

        0

      )

  );

readonly totalIniciativasCapacidad =

  computed(() =>

    this.capacidadRoles()

      .reduce(

        (total, rol) =>

          total + Number(rol.totalIniciativas || 0),

        0

      )

  );

readonly rolesSobrecargados =

  computed(() =>

    this.capacidadRoles()

      .filter(

        rol =>

          rol.estadoCapacidad ===

          'SOBRECARGADO'

      )

  );

readonly personasSobrecargadas =

  computed(() =>

    this.capacidadPersonas()

      .filter(

        persona =>

          Number(

            persona.porcentajeUtilizacion

          ) > 100

      )

  );

// =========================================================

// RANKING DE CARGA

// =========================================================

readonly rankingCapacidadPersonas =

  computed(() =>

    [

      ...this.capacidadPersonas()

    ]

      .sort(

        (a, b) =>

          Number(

            b.porcentajeUtilizacion

          ) -

          Number(

            a.porcentajeUtilizacion

          )

      )

  );

// =========================================================

// PERSONA CON MAYOR CARGA

// =========================================================

readonly personaMayorCarga =

  computed(() => {

    const personas =

      this.rankingCapacidadPersonas();

    return personas.length

      ? personas[0]

      : null;

  });

// =========================================================

// ROL CON MAYOR CARGA

// =========================================================

readonly rolMayorCarga =

  computed(() => {

    const roles = [

      ...this.capacidadRoles()

    ].sort(

      (a, b) =>

        Number(

          b.porcentajeUtilizacion

        ) -

        Number(

          a.porcentajeUtilizacion

        )

    );

    return roles.length

      ? roles[0]

      : null;

  });

// =========================================================

// ESTADO GLOBAL

// =========================================================

readonly estadoCapacidadGlobal =

  computed(() => {

    const porcentaje =

      this.porcentajeUtilizacionGlobal();

    if (porcentaje > 100) {

      return 'SOBRECARGADO';

    }

    if (porcentaje >= 85) {

      return 'ALTA_UTILIZACION';

    }

    if (porcentaje >= 60) {

      return 'UTILIZACION_NORMAL';

    }

    return 'CAPACIDAD_DISPONIBLE';

  });

  // =========================================================

  // KPIs

  // =========================================================

  readonly total =

    computed(() =>

      this.backlog().length

    );

  readonly totalSinIniciar =

    computed(() =>

      this.contarEstado(

        'Sin iniciar'

      )

    );

  readonly totalEnDesarrollo =

    computed(() =>

      this.contarEstado(

        'Desarrollo'

      )

    );

  readonly totalDesplegadas =

    computed(() =>

      this.contarEstado(

        'Entrega'

      )

    );

  readonly totalBloqueadas =

    computed(() =>

      this.contarEstado(

        'Bloqueado'

      )

    );

  // =========================================================

  // DISTRIBUCIONES

  // =========================================================

  readonly estados =

    computed(() =>

      this.backlogService

        .getEstados()

    );

  readonly sprints =

    computed(() =>

      this.backlogService

        .getSprints()

    );

  readonly frentes =

    computed(() =>

      this.backlogService

        .getFrentes()

    );

  // =========================================================

  // ULTIMAS INICIATIVAS

  // =========================================================

  readonly iniciativasRecientes =

    computed(() =>

      this.backlog()

        .slice()

        .sort(

          (a, b) =>

            (b.id ?? b.numero ?? 0) - (a.id ?? a.numero ?? 0)

        )

        .slice(0, 6)

    );

  // =========================================================

  // ATENCION REQUERIDA

  // =========================================================

  /**

   * Se excluyen iniciativas que ya fueron

   * desplegadas o eliminadas para las alertas

   * operativas de datos incompletos.

   */

  readonly iniciativasActivas =

    computed(() =>

      this.backlog()

        .filter(item =>

          !this.esEstado(

            item,

            'Entrega'

          ) &&

          !this.esEstado(

            item,

            'Cancelado'

          )

        )

    );

  readonly bloqueadas =

    computed(() =>

      this.backlog()

        .filter(item =>

          this.esEstado(

            item,

            'Bloqueado'

          )

        )

    );

  readonly sinIngenieroSoluciones =

    computed(() =>

      this.iniciativasActivas()

        .filter(item =>

          !item.ingenieroSoluciones

            ?.trim()

        )

    );

  readonly sinPrioridad =

    computed(() =>

      this.iniciativasActivas()

        .filter(item =>

          item.prioridadNegocio ===

          null

        )

    );

  readonly sinEstimacion =

    computed(() =>

      this.iniciativasActivas()

        .filter(item =>

          item.tiempoEstimado ===

          null

        )

    );

  /**

   * Tabla priorizada para el Dashboard.

   *

   * Orden:

   * 1. Bloqueadas

   * 2. Sin responsable

   * 3. Sin prioridad

   * 4. Sin estimación

   *

   * Una iniciativa aparece una sola vez,

   * tomando la alerta más relevante.

   */

  readonly alertasGestion =

    computed<AlertaGestion[]>(() => {

      const alertas =

        new Map<

          BacklogItem,

          AlertaGestion

        >();

      // BLOQUEADAS

      for (

        const item of

        this.bloqueadas()

      ) {

        alertas.set(

          item,

          {

            item,

            tipo:

              'bloqueada',

            titulo:

              'Iniciativa bloqueada',

            descripcion:

              'Requiere revisión para continuar el flujo.',

            nivel:

              'critico'

          }

        );

      }

      // SIN INGENIERO DE SOLUCIONES

      for (

        const item of

        this.sinIngenieroSoluciones()

      ) {

        if (

          alertas.has(

            item

          )

        ) {

          continue;

        }

        alertas.set(

          item,

          {

            item,

            tipo:

              'sin-responsable',

            titulo:

              'Sin Ing. Soluciones',

            descripcion:

              'La iniciativa no tiene Ingeniero de Soluciones registrado.',

            nivel:

              'atencion'

          }

        );

      }

      // SIN PRIORIDAD

      for (

        const item of

        this.sinPrioridad()

      ) {

        if (

          alertas.has(

            item

          )

        ) {

          continue;

        }

        alertas.set(

          item,

          {

            item,

            tipo:

              'sin-prioridad',

            titulo:

              'Sin prioridad de negocio',

            descripcion:

              'No tiene prioridad de negocio registrada.',

            nivel:

              'revision'

          }

        );

      }

      // SIN ESTIMACION

      for (

        const item of

        this.sinEstimacion()

      ) {

        if (

          alertas.has(

            item

          )

        ) {

          continue;

        }

        alertas.set(

          item,

          {

            item,

            tipo:

              'sin-estimacion',

            titulo:

              'Sin estimación',

            descripcion:

              'No tiene tiempo estimado registrado.',

            nivel:

              'revision'

          }

        );

      }

      return [

        ...alertas.values()

      ].slice(

        0,

        8

      );

    });

  // =========================================================

  // ESFUERZO POR TALENTO

  // =========================================================

  /**

   * Sprint utilizado para analizar la distribución

   * del esfuerzo entre Ingenieros de Soluciones.

   *

   * Vacío = todos los sprint.

   */

  readonly sprintTalentoSeleccionado =

    signal('');

  /**

   * Opciones de sprint tomadas directamente

   * del backlog.

   */

  readonly sprintsTalento =

    computed(() => {

      return [

        ...new Set(

          this.backlog()

            .map(

              item =>

                item.sprint?.trim()

            )

            .filter(

              (sprint): sprint is string =>

                !!sprint

            )

        )

      ].sort(

        (a, b) =>

          this.numeroSprint(a) -

          this.numeroSprint(b)

      );

    });

  /**

   * Para esta vista no mostramos iniciativas

   * desplegadas ni eliminadas.

   *

   * El objetivo es analizar el esfuerzo que todavía

   * forma parte del trabajo activo del backlog.

   */

  readonly backlogTalento =

    computed(() => {

      const sprint =

        this.sprintTalentoSeleccionado();

      return this.iniciativasActivas()

        .filter(item =>

          !sprint ||

          item.sprint?.trim() ===

          sprint

        );

    });

  /**

   * Agrupa las iniciativas por Ingeniero de Soluciones.

   *

   * IMPORTANTE:

   *

   * tiempoEstimado se interpreta únicamente como

   * esfuerzo estimado registrado en el backlog.

   *

   * No representa capacidad, disponibilidad ni

   * utilización real del talento.

   */

  readonly esfuerzoPorTalento =

    computed<EsfuerzoTalento[]>((

    ) => {

      const talentos =

        new Map<

          string,

          EsfuerzoTalento

        >();

      for (

        const item of

        this.backlogTalento()

      ) {

        const nombre =

          item.ingenieroSoluciones

            ?.trim();

        if (!nombre) {

          continue;

        }

        if (

          !talentos.has(nombre)

        ) {

          talentos.set(

            nombre,

            {

              nombre,

              iniciativas: 0,

              esfuerzoEstimado: 0,

              enDesarrollo: 0,

              bloqueadas: 0,

              sinEstimacion: 0

            }

          );

        }

        const talento =

          talentos.get(nombre)!;

        talento.iniciativas++;

        if (

          item.tiempoEstimado !==

          null

        ) {

          talento.esfuerzoEstimado +=

            item.tiempoEstimado;

        } else {

          talento.sinEstimacion++;

        }

        if (

          this.esEstado(

            item,

            'Desarrollo'

          )

        ) {

          talento.enDesarrollo++;

        }

        if (

          this.esEstado(

            item,

            'Bloqueado'

          )

        ) {

          talento.bloqueadas++;

        }

      }

      return [

        ...talentos.values()

      ].sort(

        (a, b) =>

          b.esfuerzoEstimado -

          a.esfuerzoEstimado

      );

    });

  readonly totalTalentos =

    computed(() =>

      this.esfuerzoPorTalento()

        .length

    );

  readonly totalEsfuerzoTalento =

    computed(() =>

      this.esfuerzoPorTalento()

        .reduce(

          (

            total,

            talento

          ) =>

            total +

            talento.esfuerzoEstimado,

          0

        )

    );

  readonly iniciativasSinTalento =

    computed(() =>

      this.backlogTalento()

        .filter(

          item =>

            !item

              .ingenieroSoluciones

              ?.trim()

        )

        .length

    );

  readonly iniciativasTalento =

    computed(() =>

      this.esfuerzoPorTalento()

        .reduce(

          (

            total,

            talento

          ) =>

            total +

            talento.iniciativas,

          0

        )

    );

  readonly maxEsfuerzoTalento =

    computed(() =>

      Math.max(

        ...this.esfuerzoPorTalento()

          .map(

            talento =>

              talento.esfuerzoEstimado

          ),

        1

      )

    );

  actualizarSprintTalento(

    event: Event

  ): void {

    const select =

      event.target as

        HTMLSelectElement;

    this.sprintTalentoSeleccionado

      .set(

        select.value

      );

  }

  limpiarSprintTalento(): void {

    this.sprintTalentoSeleccionado

      .set('');

  }

  porcentajeEsfuerzoTalento(

    esfuerzo: number

  ): number {

    return (

      esfuerzo /

      this.maxEsfuerzoTalento()

    ) * 100;

  }

  // =========================================================

  // INDICADORES

  // =========================================================

  readonly indicadores =

    computed<IndicadorDashboard[]>(

      () => [

        {

          titulo:

            'Total iniciativas',

          valor:

            this.total(),

          detalle:

            'Registros actuales del backlog',

          tipo:

            'green'

        },

        {

          titulo:

            'Sin iniciar',

          valor:

            this.totalSinIniciar(),

          detalle:

            'Pendientes por iniciar',

          tipo:

            'red'

        },

        {

          titulo:

            'En desarrollo',

          valor:

            this.totalEnDesarrollo(),

          detalle:

            'Actualmente en desarrollo',

          tipo:

            'green'

        },

        {

          titulo:

            'Desplegadas',

          valor:

            this.totalDesplegadas(),

          detalle:

            'Iniciativas desplegadas',

          tipo:

            'red'

        }

      ]

    );

  // =========================================================

  // MAXIMOS GRAFICAS

  // =========================================================

  get maxSprint(): number {

    return Math.max(

      ...this.sprints()

        .map(

          sprint =>

            sprint.cantidad

        ),

      1

    );

  }

  get maxFrente(): number {

    return Math.max(

      ...this.frentes()

        .map(

          frente =>

            frente.cantidad

        ),

      1

    );

  }

  // =========================================================

  // PORCENTAJES

  // =========================================================

  porcentajeSprint(

    cantidad: number

  ): number {

    return (

      cantidad /

      this.maxSprint

    ) * 100;

  }

  porcentajeFrente(

    cantidad: number

  ): number {

    return (

      cantidad /

      this.maxFrente

    ) * 100;

  }

  // =========================================================

  // UTILIDADES

  // =========================================================

  iniciales(

    nombre: string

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

limpiarEstado(estado: string): string {

  if (!estado) {

    return 'Sin estado';

  }

  return estado

    .replace(/^\d+\\.\s*/, '')

    .trim();

}

private normalizarEstado(

  estado?: string | null

): string {

  return (estado ?? '')

    .trim()

    .replace(/^\d+\s*[.\-:]\s*/, '')

    .trim()

    .toLowerCase();

}

  claseNivelAlerta(

    nivel:

      | 'critico'

      | 'atencion'

      | 'revision'

  ): string {

    if (

      nivel === 'critico'

    ) {

      return `

        bg-brand-red-soft

        text-brand-red

      `;

    }

    if (

      nivel === 'atencion'

    ) {

      return `

        bg-amber-50

        text-amber-700

      `;

    }

    return `

      bg-slate-100

      text-slate-600

    `;

  }

  textoNivelAlerta(

    nivel:

      | 'critico'

      | 'atencion'

      | 'revision'

  ): string {

    if (

      nivel === 'critico'

    ) {

      return 'Crítico';

    }

    if (

      nivel === 'atencion'

    ) {

      return 'Atención';

    }

    return 'Revisión';

  }

  private numeroSprint(

    sprint: string

  ): number {

    const match =

      sprint.match(

        /\d+/

      );

    return match

      ? Number(match[0])

      : 999;

  }

  private contarEstado(

  estado: string

): number {

  const estadoBuscado =

    this.normalizarEstado(estado);

  return this.backlog()

    .filter(

      item =>

        this.normalizarEstado(item.estado) ===

        estadoBuscado

    )

    .length;

}

  private esEstado(

  item: BacklogItem,

  estado: string

): boolean {

  return (

    this.normalizarEstado(item.estado) ===

    this.normalizarEstado(estado)

  );

}

  // =========================================================

// CARGAR CAPACIDAD REAL DESDE BACKEND

// =========================================================

cargarCapacidad(): void {

  const periodo = this.periodoCapacidad();

  this.cargandoCapacidad.set(true);

  this.errorCapacidad.set(null);

  forkJoin({

    personas:

      this.gestionCapacidadService

        .obtenerPorPeriodo(periodo),

    roles:

      this.gestionCapacidadService

        .obtenerResumenRoles(periodo)

  })

  .subscribe({

    next: ({ personas, roles }) => {

      this.capacidadPersonas.set(

        personas ?? []

      );

      this.capacidadRoles.set(

        roles ?? []

      );

      this.cargandoCapacidad.set(false);

      console.log(

        'Capacidad personas:',

        personas

      );

      console.log(

        'Capacidad roles:',

        roles

      );

    },

    error: error => {

      console.error(

        'Error cargando capacidad:',

        error

      );

      this.errorCapacidad.set(

        'No fue posible cargar la información de capacidad.'

      );

      this.cargandoCapacidad.set(false);

    }

  });

}

// =========================================================

// UTILIDADES VISUALES DE CAPACIDAD

// =========================================================

porcentajeBarraCapacidad(

  porcentaje: number

): number {

  return Math.min(

    Math.max(

      Number(porcentaje || 0),

      0

    ),

    100

  );

}

nombreRol(

  rol: string

): string {

  const nombres:

    Record<string, string> = {

      INGENIERO_SOLUCIONES:

        'Ingeniería de Soluciones',

      EXPERTO_TECNICO:

        'Expertos Técnicos',

      EXPERTO_FUNCIONAL:

        'Expertos Funcionales',

      INGENIERO_RQM:

        'Ingeniería de Requerimientos'

    };

  return nombres[rol] ??

    rol

      .replaceAll('_', ' ')

      .toLowerCase()

      .replace(

        /\b\w/g,

        letra =>

          letra.toUpperCase()

      );

}

formatearHoras(

  horas: number

): string {

  return new Intl.NumberFormat(

    'es-CO',

    {

      maximumFractionDigits: 0

    }

  ).format(

    Number(horas ?? 0)

  );

}

textoEstadoCapacidad(

  estado: string

): string {

  switch (estado) {

    case 'SOBRECARGADO':

      return 'Sobrecargado';

    case 'ALTA_UTILIZACION':

      return 'Alta utilización';

    case 'UTILIZACION_NORMAL':

      return 'Utilización normal';

    case 'CAPACIDAD_DISPONIBLE':

      return 'Capacidad disponible';

    default:

      return estado || 'Sin información';

  }

}

claseEstadoCapacidad(

  estado: string

): string {

  switch (estado) {

    case 'SOBRECARGADO':

      return 'bg-red-50 text-red-700 border-red-200';

    case 'ALTA_UTILIZACION':

      return 'bg-amber-50 text-amber-700 border-amber-200';

    case 'UTILIZACION_NORMAL':

      return 'bg-emerald-50 text-emerald-700 border-emerald-200';

    case 'CAPACIDAD_DISPONIBLE':

      return 'bg-sky-50 text-sky-700 border-sky-200';

    default:

      return 'bg-slate-50 text-slate-700 border-slate-200';

  }

}

constructor() {

  this.cargarCapacidad();

}

actualizarPeriodoCapacidad(

  event: Event

): void {

  const select =

    event.target as HTMLSelectElement;

  const periodo =

    select.value;

  if (!periodo) {

    return;

  }

  this.periodoCapacidad.set(periodo);

  this.cargarCapacidad();

}

estadoCapacidadPersona(

  porcentajeUtilizacion: number

): string {

  if (porcentajeUtilizacion > 100) {

    return 'SOBRECARGA';

  }

  if (porcentajeUtilizacion >= 85) {

    return 'ALTA_UTILIZACION';

  }

  if (porcentajeUtilizacion >= 60) {

    return 'UTILIZACION_ADECUADA';

  }

  return 'CAPACIDAD_DISPONIBLE';

}

// =========================================================

// DATOS EJECUTIVOS DEL PERIODO

// =========================================================

readonly backlogPeriodoCapacidad = computed(() => {

  const periodo =

    this.periodoCapacidad()

      .trim()

      .toUpperCase();

  return this.backlog().filter(item =>

    (item.sprint ?? '')

      .trim()

      .toUpperCase() === periodo

  );

});

readonly demandaHorasPeriodo = computed(() => {

  return this.backlogPeriodoCapacidad()

    .reduce(

      (total, item) =>

        total +

        Number(item.tiempoEstimado ?? 0),

      0

    );

});

readonly totalIniciativasPeriodo = computed(() =>

  this.backlogPeriodoCapacidad().length

);

// =========================================================

// GRÁFICO: CARGA POR INGENIERO

// =========================================================

readonly cargaIngenierosGrafico = computed<

  CargaIngenieroGrafico[]

>(() => {

  const mapa = new Map<

    string,

    {

      horas: number;

      iniciativas: number;

    }

  >();

  for (

    const item of

    this.backlogPeriodoCapacidad()

  ) {

    const nombre =

      item.ingenieroSoluciones?.trim();

    if (!nombre) {

      continue;

    }

    const actual =

      mapa.get(nombre) ?? {

        horas: 0,

        iniciativas: 0

      };

    actual.horas +=

      Number(item.tiempoEstimado ?? 0);

    actual.iniciativas += 1;

    mapa.set(

      nombre,

      actual

    );

  }

  const resultado =

    Array.from(mapa.entries())

      .map(([nombre, datos]) => ({

        nombre,

        horas: datos.horas,

        iniciativas:

          datos.iniciativas,

        porcentaje: 0

      }))

      .sort(

        (a, b) =>

          b.horas - a.horas

      );

  const maximo =

    Math.max(

      ...resultado.map(

        item => item.horas

      ),

      1

    );

  return resultado.map(item => ({

    ...item,

    porcentaje:

      Math.round(

        (

          item.horas /

          maximo

        ) *

        1000

      ) / 10

  }));

});

// =========================================================

// GRÁFICO: DEMANDA VS CAPACIDAD POR ROL

// =========================================================

readonly comparacionCapacidadRoles = computed<

  ComparacionCapacidadGrafico[]

>(() => {

  const roles =

    this.capacidadRoles();

  if (!roles.length) {

    return [];

  }

  const maximo = Math.max(

    ...roles.flatMap(rol => [

      Number(

        rol.capacidadInstalada ?? 0

      ),

      Number(

        rol.esfuerzoAsignado ?? 0

      )

    ]),

    1

  );

  return roles.map(rol => {

    const capacidad =

      Number(

        rol.capacidadInstalada ?? 0

      );

    const demanda =

      Number(

        rol.esfuerzoAsignado ?? 0

      );

    return {

      rol: rol.rol,

      capacidad,

      demanda,

      disponible:

        Number(

          rol.capacidadDisponible ?? 0

        ),

      porcentajeDemanda:

        Math.min(

          (

            demanda /

            maximo

          ) * 100,

          100

        ),

      porcentajeCapacidad:

        Math.min(

          (

            capacidad /

            maximo

          ) * 100,

          100

        ),

      estado: rol.estadoCapacidad ?? 'DISPONIBLE'

    };

  });

});

normalizarTamano(

  valor?: string | null

): 'S' | 'M' | 'L' | null {

  const texto = (valor ?? '')

    .trim()

    .toUpperCase();

  if (

    texto === 'S' ||

    texto === 'PEQUEÑO' ||

    texto === 'PEQUENO'

  ) {

    return 'S';

  }

  if (

    texto === 'M' ||

    texto === 'MEDIANO'

  ) {

    return 'M';

  }

  if (

    texto === 'L' ||

    texto === 'GRANDE'

  ) {

    return 'L';

  }

  return null;

}

readonly distribucionEstados = computed(() => {

  const mapa = new Map<string, number>();

  // La fuente real de información del Dashboard

  // es el signal backlog del BacklogService.

  for (const item of this.backlog()) {

    const estado =

      this.normalizarEstado(item.estado);

    if (!estado) {

      continue;

    }

    mapa.set(

      estado,

      (mapa.get(estado) ?? 0) + 1

    );

  }

  const nombres: Record<string, string> = {

    'sin iniciar': 'Sin iniciar',

    'requerimiento': 'Requerimiento',

    'diseño técnico': 'Diseño técnico',

    'estimación': 'Estimación',

    'desarrollo': 'Desarrollo',

    'en pruebas': 'En pruebas',

    'entrega': 'Entrega',

    'bloqueado': 'Bloqueado',

    'cancelado': 'Cancelado'

  };

  const orden = [

    'sin iniciar',

    'requerimiento',

    'diseño técnico',

    'estimación',

    'desarrollo',

    'en pruebas',

    'entrega',

    'bloqueado',

    'cancelado'

  ];

  const total = this.total();

  return orden

    .map(estado => {

      const cantidad =

        mapa.get(estado) ?? 0;

      return {

        estado:

          nombres[estado] ?? estado,

        cantidad,

        porcentaje:

          total > 0

            ? (cantidad / total) * 100

            : 0

      };

    })

    .filter(item => item.cantidad > 0);

});

}