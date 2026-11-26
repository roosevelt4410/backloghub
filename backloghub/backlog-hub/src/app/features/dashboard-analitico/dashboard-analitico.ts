import {

  Component,

  computed,

  inject,

  signal

} from '@angular/core';

import { CommonModule } from '@angular/common';

import {

  BacklogService

} from '../../services/backlog.service';

import {

  BacklogItem

} from '../../core/models/backlog-item.model';

interface Distribucion {

  nombre: string;

  cantidad: number;

  porcentaje: number;

}

interface DistribucionEstado {

  nombre: string;

  total: number;

  estados: {

    estado: string;

    cantidad: number;

    porcentaje: number;

  }[];

}

interface DistribucionIngeniero {

  nombre: string;

  total: number;

  estados: {

    estado: string;

    cantidad: number;

    porcentaje: number;

  }[];

}

/**

 * Información de capacidad de cada ingeniero.

 *

 * La capacidad base por sprint es de 136 horas.

 */

interface ClasificacionOrdenTrabajo {

  nombre: string;

  total: number;

  conOt: number;

  sinOt: number;

  porcentajeConOt: number;

  porcentajeSinOt: number;

}

interface HorasIngeniero {

  nombre: string;

  // Total de horas estimadas asignadas

  horas: number;

  // Capacidad máxima de un sprint

  capacidad: number;

  // Porcentaje utilizado respecto a las 136 h

  porcentajeCapacidad: number;

  // Horas que superan las 136 h

  horasExcedidas: number;

  // Horas que caben dentro de las 136 h

  horasDentroCapacidad: number;

  // Cantidad equivalente de sprints necesarios

  sprintsRequeridos: number;

}

@Component({

  selector: 'app-dashboard-analitico',

  standalone: true,

  imports: [

    CommonModule

  ],

  templateUrl: './dashboard-analitico.html',

  styleUrl: './dashboard-analitico.css'

})

export class DashboardAnalitico {

  // =========================================================

  // SERVICIO

  // =========================================================

// =========================================================

// CLASIFICACIÓN VS ÓRDENES DE TRABAJO

// =========================================================

readonly clasificacionOrdenesTrabajo =

  computed<ClasificacionOrdenTrabajo[]>(() => {

    const mapa =

      new Map<

        string,

        {

          conOt: number;

          sinOt: number;

        }

      >();

    this.backlogFiltrado()

      .forEach(item => {

        const clasificacion =

          item.clasificacion?.trim()

          || 'Sin clasificación';

        // -------------------------------------------------

        // DETERMINAR SI TIENE ORDEN DE TRABAJO

        // -------------------------------------------------

        const ordenTrabajo =

          item.ordenTrabajo?.trim();

        const wo =

          item.wo?.trim();

        /*

         * Consideramos que tiene OT si existe información

         * en ordenTrabajo o en WO.

         *

         * Esto permite soportar registros antiguos/nuevos

         * que puedan estar utilizando cualquiera de los

         * dos campos.

         */

        const tieneOt =

          !!ordenTrabajo ||

          !!wo;

        if (!mapa.has(clasificacion)) {

          mapa.set(

            clasificacion,

            {

              conOt: 0,

              sinOt: 0

            }

          );

        }

        const datos =

          mapa.get(clasificacion)!;

        if (tieneOt) {

          datos.conOt++;

        } else {

          datos.sinOt++;

        }

      });

    return Array.from(

      mapa.entries()

    )

      .map(

        ([nombre, datos]) => {

          const total =

            datos.conOt +

            datos.sinOt;

          return {

            nombre,

            total,

            conOt:

              datos.conOt,

            sinOt:

              datos.sinOt,

            porcentajeConOt:

              total

                ? (datos.conOt / total) * 100

                : 0,

            porcentajeSinOt:

              total

                ? (datos.sinOt / total) * 100

                : 0

          };

        }

      )

      // Mayor cantidad de iniciativas primero

      .sort(

        (a, b) =>

          b.total - a.total

      )

      .slice(0, 8);

  });

// =========================================================

// MÁXIMO CLASIFICACIÓN

// =========================================================

readonly maxClasificacionOt =

  computed(() =>

    Math.max(

      ...this.clasificacionOrdenesTrabajo()

        .map(item => item.total),

      1

    )

  );

  private readonly backlogService =

    inject(BacklogService);

// =========================================================

// DISTRIBUCIÓN POR ÉPICA

// =========================================================

readonly requerimientosPorEpica =

  computed<Distribucion[]>(() => {

    const mapa =

      new Map<string, number>();

    this.backlogFiltrado()

      .forEach(item => {

        const epica =

          item.epicaPadre?.trim()

          || 'Sin épica';

        mapa.set(

          epica,

          (mapa.get(epica) || 0) + 1

        );

      });

    const total =

      this.totalSolicitudes();

    return Array.from(

      mapa.entries()

    )

      .map(

        ([nombre, cantidad]) => ({

          nombre,

          cantidad,

          porcentaje:

            total

              ? (cantidad / total) * 100

              : 0

        })

      )

      // Mayor cantidad primero

      .sort(

        (a, b) =>

          b.cantidad - a.cantidad

      )

      // Evitamos una gráfica gigantesca

      .slice(0, 8);

  });

// =========================================================

// MÁXIMO ÉPICA

// =========================================================

readonly maxEpica =

  computed(() =>

    Math.max(

      ...this.requerimientosPorEpica()

        .map(

          item =>

            item.cantidad

        ),

      1

    )

  );

  // =========================================================

  // CATÁLOGO DE ESTADOS

  // =========================================================

  readonly catalogoEstados = [

  {

    codigo: 1,

    nombre: 'Sin iniciar',

    color: '#94A3B8' // Gris

  },

  {

    codigo: 2,

    nombre: 'Requerimiento',

    color: '#0057FF' // Azul real

  },

  {

    codigo: 3,

    nombre: 'Diseño técnico',

    color: '#00C2D7' // Cian brillante

  },

  {

    codigo: 4,

    nombre: 'Estimación',

    color: '#FACC15' // Amarillo

  },

  {

    codigo: 5,

    nombre: 'Desarrollo',

    color: '#16A34A' // Verde

  },

  {

    codigo: 6,

    nombre: 'Pruebas',

    color: '#7E22CE' // Morado intenso

  },

  {

    codigo: 7,

    nombre: 'Despliegue',

    color: '#172554' // Azul marino

  },

  {

    codigo: 8,

    nombre: 'Estabilización',

    color: '#FF6B00' // Naranja fuerte

  },

  {

    codigo: 9,

    nombre: 'Entrega',

    color: '#00A896' // Turquesa

  },

  {

    codigo: 10,

    nombre: 'Bloqueado',

    color: '#DC2626' // Rojo

  },

  {

    codigo: 11,

    nombre: 'Cancelado',

    color: '#FF2D95' // Rosa fuerte

  },

  {

    codigo: 12,

    nombre: 'Cerrado',

    color: '#18181B' // Grafito

  }

] as const;

  obtenerCodigoEstado(

    estado: string | null | undefined

  ): number {

    const valor =

      this.normalizar(estado);

    const match =

      valor.match(/^(\d+)/);

    if (match) {

      return Number(match[1]);

    }

    if (valor.includes('sin iniciar')) {

      return 1;

    }

    if (valor.includes('requerimiento')) {

      return 2;

    }

    if (

      valor.includes('diseño tecnico') ||

      valor.includes('diseño técnico') ||

      valor.includes('diseno tecnico')

    ) {

      return 3;

    }

    if (

      valor.includes('estimacion') ||

      valor.includes('estimación')

    ) {

      return 4;

    }

    if (

      valor.includes('desarrollo') ||

      valor.includes('ejecucion') ||

      valor.includes('ejecución')

    ) {

      return 5;

    }

    if (

      valor.includes('en pruebas') ||

      valor.includes('prueba') ||

      valor === 'qa'

    ) {

      return 6;

    }

    if (

      valor.includes('despliegue') ||

      valor.includes('desplegado')

    ) {

      return 7;

    }

    if (

      valor.includes('estabilizacion') ||

      valor.includes('estabilización')

    ) {

      return 8;

    }

    if (valor.includes('entrega')) {

      return 9;

    }

    if (valor.includes('bloqueado')) {

      return 10;

    }

    if (valor.includes('cancelado')) {

      return 11;

    }

    if (valor.includes('cerrado')) {

      return 12;

    }

    return 999;

  }

  nombreEstado(

    estado: string | null | undefined

  ): string {

    const codigo =

      this.obtenerCodigoEstado(estado);

    return (

      this.catalogoEstados.find(

        item =>

          item.codigo === codigo

      )?.nombre

      ??

      estado?.trim()

      ??

      'Sin estado'

    );

  }

  colorEstado(

    estado: string | null | undefined

  ): string {

    const codigo =

      this.obtenerCodigoEstado(estado);

    return (

      this.catalogoEstados.find(

        item =>

          item.codigo === codigo

      )?.color

      ??

      '#CBD5E1'

    );

  }

  // =========================================================

  // BACKLOG

  // =========================================================

  readonly backlog =

    this.backlogService.items;

  // =========================================================

  // FILTROS

  // =========================================================

  readonly frenteSeleccionado =

    signal('');

  readonly ingenieroSeleccionado =

    signal('');

  readonly sprintSeleccionado =

    signal('');

  // =========================================================

  // OPCIONES DE FILTROS

  // =========================================================

  readonly frentes =

    computed(() =>

      this.valoresUnicos(

        this.backlog()

          .map(

            item =>

              item.frente

          )

      )

    );

  readonly ingenieros =

    computed(() =>

      this.valoresUnicos(

        this.backlog()

          .map(

            item =>

              item.ingenieroSoluciones

          )

      )

    );

  readonly sprints =

    computed(() =>

      this.valoresUnicos(

        this.backlog()

          .map(

            item =>

              item.sprint

          )

      )

    );

  // =========================================================

  // BACKLOG FILTRADO

  // =========================================================

  readonly backlogFiltrado =

    computed(() => {

      const frente =

        this.normalizar(

          this.frenteSeleccionado()

        );

      const ingeniero =

        this.normalizar(

          this.ingenieroSeleccionado()

        );

      const sprint =

        this.normalizar(

          this.sprintSeleccionado()

        );

      return this.backlog()

        .filter(item => {

          const coincideFrente =

            !frente ||

            this.normalizar(

              item.frente

            ) === frente;

          const coincideIngeniero =

            !ingeniero ||

            this.normalizar(

              item.ingenieroSoluciones

            ) === ingeniero;

          const coincideSprint =

            !sprint ||

            this.normalizar(

              item.sprint

            ) === sprint;

          return (

            coincideFrente &&

            coincideIngeniero &&

            coincideSprint

          );

        });

    });

  // =========================================================

  // KPIs

  // =========================================================

  /**

   * Total de solicitudes después

   * de aplicar los filtros.

   */

  readonly totalSolicitudes =

    computed(() =>

      this.backlogFiltrado().length

    );

  /**

   * Solicitudes en Requerimiento.

   */

  readonly totalRequerimientos =

    computed(() =>

      this.contarPorCodigoEstado(2)

    );

  /**

   * Solicitudes en Diseño Técnico.

   */

  readonly totalDisenoTecnico =

    computed(() =>

      this.contarPorCodigoEstado(3)

    );

  /**

   * Solicitudes en Desarrollo.

   */

  readonly totalDesarrollo =

    computed(() =>

      this.contarPorCodigoEstado(5)

    );

  /**

   * Solicitudes en Pruebas.

   */

  readonly totalPruebas =

    computed(() =>

      this.contarPorCodigoEstado(6)

    );

  /**

   * Horas estimadas correspondientes

   * únicamente a los registros filtrados.

   */

  readonly horasEstimadas =

    computed(() =>

      this.backlogFiltrado()

        .reduce(

          (total, item) =>

            total +

            Number(

              item.tiempoEstimado || 0

            ),

          0

        )

    );

  readonly diasEstimadoss = computed(() =>

  this.backlogFiltrado().reduce(

    (total, item) =>Math.ceil( total + Number(item.tiempoEstimado || 0) /27.2),

    0

  )

);

readonly sprintssss = computed(() =>

  this.backlogFiltrado().reduce(

    (total, item) =>Math.floor(this.diasEstimadoss() /20),

    0

  )

);

  // =========================================================

  // PORCENTAJES KPI

  // =========================================================

  porcentaje(

    valor: number

  ): number {

    const total =

      this.totalSolicitudes();

    if (!total) {

      return 0;

    }

    return Math.round(

      (valor / total) * 100

    );

  }

  // =========================================================

  // DISTRIBUCIÓN POR ESTADO

  // =========================================================

  readonly requerimientosPorEstado =

    computed<Distribucion[]>(() => {

      const mapa =

        new Map<string, number>();

      this.backlogFiltrado()

        .forEach(item => {

          const estado =

            this.nombreEstado(

              item.estado

            );

          mapa.set(

            estado,

            (mapa.get(estado) || 0) + 1

          );

        });

      const total =

        this.totalSolicitudes();

      return Array.from(

        mapa.entries()

      )

        .map(

          ([nombre, cantidad]) => ({

            nombre,

            cantidad,

            porcentaje:

              total

                ? Math.round(

                    (cantidad / total) * 100

                  )

                : 0

          })

        )

        .sort(

          (a, b) =>

            this.obtenerCodigoEstado(

              a.nombre

            ) -

            this.obtenerCodigoEstado(

              b.nombre

            )

        );

    });

  // =========================================================

  // DISTRIBUCIÓN POR PROCESO

  // =========================================================

  readonly requerimientosPorProceso =

    computed<DistribucionEstado[]>(() =>

      this.agruparPorCampo(

        item =>

          item.proceso

      )

    );

  // =========================================================

  // DISTRIBUCIÓN POR ÁREA SOLICITANTE

  // =========================================================

  readonly requerimientosPorArea =

    computed<DistribucionEstado[]>(() =>

      this.agruparPorCampo(

        item =>

          item.areaSolicitante

      )

    );

  // =========================================================

  // DISTRIBUCIÓN POR INGENIERO

  // =========================================================

  readonly requerimientosPorIngeniero =

    computed<DistribucionIngeniero[]>(() =>

      this.agruparPorCampo(

        item =>

          item.ingenieroSoluciones

      )

        .slice(0, 8)

    );

  // =========================================================

  // HORAS POR INGENIERO / CAPACIDAD POR SPRINT

  // =========================================================

  /**

   * Capacidad disponible para un ingeniero

   * durante un sprint.

   */

  readonly CAPACIDAD_HORAS_SPRINT =

    136;

/**

 * Cantidad de sprints que actualmente

 * forman parte del análisis.

 *

 * Si se selecciona un sprint específico:

 *   SP2 -> 1

 *

 * Si se selecciona "Todos":

 *   cuenta los sprints diferentes presentes

 *   después de aplicar Frente e Ingeniero.

 */

readonly cantidadSprintsAnalizados = computed(() => {

  // Si seleccionó un sprint concreto,

  // solamente estamos analizando uno.

  if (this.sprintSeleccionado()) {

    return 1;

  }

  /*

   * Cuando Sprint = Todos no usamos backlogFiltrado()

   * directamente para evitar cualquier dependencia

   * circular futura.

   *

   * Aplicamos Frente e Ingeniero, pero NO Sprint.

   */

  const frente =

    this.normalizar(

      this.frenteSeleccionado()

    );

  const ingeniero =

    this.normalizar(

      this.ingenieroSeleccionado()

    );

  const sprintsEncontrados =

    new Set<string>();

  this.backlog()

    .filter(item => {

      const coincideFrente =

        !frente ||

        this.normalizar(item.frente) === frente;

      const coincideIngeniero =

        !ingeniero ||

        this.normalizar(

          item.ingenieroSoluciones

        ) === ingeniero;

      return (

        coincideFrente &&

        coincideIngeniero

      );

    })

    .forEach(item => {

      const sprint =

        item.sprint?.trim();

      if (sprint) {

        sprintsEncontrados.add(

          this.normalizar(sprint)

        );

      }

    });

  return Math.max(

    sprintsEncontrados.size,

    1

  );

});

/**

 * Capacidad total disponible para cada

 * ingeniero dentro del período analizado.

 *

 * Ejemplo:

 *

 * SP2:

 * 1 × 136 = 136 h

 *

 * Todos (5 sprints):

 * 5 × 136 = 680 h

 */

readonly capacidadHorasPeriodo = computed(() =>

  this.CAPACIDAD_HORAS_SPRINT *

  this.cantidadSprintsAnalizados()

);

  /**

   * Indica si el usuario seleccionó

   * un sprint específico.

   *

   * La comparación contra 136 horas

   * tiene sentido principalmente cuando

   * estamos observando un sprint.

   */

  readonly haySprintSeleccionado =

    computed(() =>

      !!this.sprintSeleccionado()

    );

  /**

   * Calcula las horas estimadas por ingeniero

   * respetando todos los filtros activos.

   */

  readonly horasPorIngeniero =

    computed<HorasIngeniero[]>(() => {

      const mapa =

        new Map<string, number>();

      // -----------------------------------------------------

      // AGRUPAR HORAS POR INGENIERO

      // -----------------------------------------------------

      this.backlogFiltrado()

        .forEach(item => {

          const nombre =

            item.ingenieroSoluciones?.trim()

            ||

            'Sin responsable';

          const horas =

            Number(

              item.tiempoEstimado || 0

            );

          mapa.set(

            nombre,

            (mapa.get(nombre) || 0) +

            horas

          );

        });

      // -----------------------------------------------------

      // CALCULAR CAPACIDAD

      // -----------------------------------------------------

      return Array.from(

        mapa.entries()

      )

        .map(

          ([nombre, horas]) => {

            const capacidad =

  this.capacidadHorasPeriodo();

            /**

             * Parte de las horas que se encuentra

             * dentro de la capacidad disponible.

             *

             * Nunca será mayor a 136.

             */

            const horasDentroCapacidad =

              Math.min(

                horas,

                capacidad

              );

            /**

             * Todo lo que se encuentre por encima

             * de 136 horas.

             */

            const horasExcedidas =

              Math.max(

                horas - capacidad,

                0

              );

            /**

             * Porcentaje de ocupación.

             *

             * Ejemplos:

             *

             * 68 h  -> 50 %

             * 136 h -> 100 %

             * 170 h -> 125 %

             */

            const porcentajeCapacidad =

              capacidad

                ? (

                    horas /

                    capacidad

                  ) * 100

                : 0;

            /**

             * Cantidad equivalente de sprints

             * necesarios para atender esa carga.

             *

             * Ejemplos:

             *

             * 136 h -> 1 sprint

             * 272 h -> 2 sprints

             * 408 h -> 3 sprints

             */

            const sprintsRequeridos =

              capacidad

                ? horas / capacidad

                : 0;

            return {

              nombre,

              horas,

              capacidad,

              porcentajeCapacidad,

              horasExcedidas,

              horasDentroCapacidad,

              sprintsRequeridos

            };

          }

        )

        /**

         * Primero mostramos los ingenieros

         * con mayor carga.

         */

        .sort(

          (a, b) =>

            b.horas - a.horas

        )

        /**

         * Conservamos el comportamiento

         * actual del dashboard.

         */

        .slice(0, 8);

    });

  /**

   * Horas disponibles que todavía le quedan

   * al ingeniero dentro del sprint.

   */

 horasDisponiblesSprint(

  horas: number

): number {

  const capacidad =

    this.capacidadHorasPeriodo();

  return Math.max(

    capacidad - horas,

    0

  );

}

porcentajeDentroCapacidad(

  horas: number

): number {

  const capacidad =

    this.capacidadHorasPeriodo();

  if (capacidad <= 0) {

    return 0;

  }

  return Math.min(

    (horas / capacidad) * 100,

    100

  );

}

porcentajeExcesoVisual(

  horasExcedidas: number

): number {

  const capacidad =

    this.capacidadHorasPeriodo();

  if (capacidad <= 0) {

    return 0;

  }

  return Math.min(

    (horasExcedidas / capacidad) * 100,

    100

  );

}

tieneSobrecarga(

  horas: number

): boolean {

  return (

    horas >

    this.capacidadHorasPeriodo()

  );

}

  // =========================================================

  // MÁXIMO PARA GRÁFICOS

  // =========================================================

  readonly maxProceso =

    computed(() =>

      Math.max(

        ...this.requerimientosPorProceso()

          .map(

            item =>

              item.total

          ),

        1

      )

    );

  readonly maxArea =

    computed(() =>

      Math.max(

        ...this.requerimientosPorArea()

          .map(

            item =>

              item.total

          ),

        1

      )

    );

  readonly maxIngeniero =

    computed(() =>

      Math.max(

        ...this.requerimientosPorIngeniero()

          .map(

            item =>

              item.total

          ),

        1

      )

    );

  // =========================================================

  // EVENTOS FILTROS

  // =========================================================

  cambiarFrente(

    event: Event

  ): void {

    const select =

      event.target as HTMLSelectElement;

    this.frenteSeleccionado.set(

      select.value

    );

  }

  cambiarIngeniero(

    event: Event

  ): void {

    const select =

      event.target as HTMLSelectElement;

    this.ingenieroSeleccionado.set(

      select.value

    );

  }

  cambiarSprint(

    event: Event

  ): void {

    const select =

      event.target as HTMLSelectElement;

    this.sprintSeleccionado.set(

      select.value

    );

  }

  limpiarFiltros(): void {

    this.frenteSeleccionado.set('');

    this.ingenieroSeleccionado.set('');

    this.sprintSeleccionado.set('');

  }

  // =========================================================

  // HELPERS

  // =========================================================

  anchoBarra(

    valor: number,

    maximo: number

  ): number {

    if (!maximo) {

      return 0;

    }

    return Math.max(

      (valor / maximo) * 100,

      valor > 0

        ? 2

        : 0

    );

  }

  private agruparPorCampo(

    selector:

      (

        item: BacklogItem

      ) =>

        string |

        null |

        undefined

  ): DistribucionEstado[] {

    const grupos =

      new Map<

        string,

        Map<string, number>

      >();

    this.backlogFiltrado()

      .forEach(item => {

        const grupo =

          selector(item)?.trim()

          ||

          'Sin definir';

        const estado =

          this.nombreEstado(

            item.estado

          );

        if (

          !grupos.has(grupo)

        ) {

          grupos.set(

            grupo,

            new Map<string, number>()

          );

        }

        const estados =

          grupos.get(grupo)!;

        estados.set(

          estado,

          (estados.get(estado) || 0) + 1

        );

      });

    return Array.from(

      grupos.entries()

    )

      .map(

        ([nombre, estados]) => {

          const total =

            Array.from(

              estados.values()

            )

              .reduce(

                (

                  suma,

                  cantidad

                ) =>

                  suma + cantidad,

                0

              );

          return {

            nombre,

            total,

            estados:

              Array.from(

                estados.entries()

              )

                .map(

                  (

                    [

                      estado,

                      cantidad

                    ]

                  ) => ({

                    estado,

                    cantidad,

                    porcentaje:

                      total

                        ? (

                            cantidad /

                            total

                          ) * 100

                        : 0

                  })

                )

                .sort(

                  (a, b) =>

                    this.obtenerCodigoEstado(

                      a.estado

                    )

                    -

                    this.obtenerCodigoEstado(

                      b.estado

                    )

                )

          };

        }

      )

      .sort(

        (a, b) =>

          b.total -

          a.total

      );

  }

  private contarEstadosPorTexto(

    textos: string[]

  ): number {

    return this.backlogFiltrado()

      .filter(item => {

        const estado =

          this.normalizar(

            item.estado

          );

        return textos.some(

          texto =>

            estado.includes(

              this.normalizar(

                texto

              )

            )

        );

      })

      .length;

  }

  private contarPorCodigoEstado(

    codigo: number

  ): number {

    return this.backlogFiltrado()

      .filter(

        item =>

          this.obtenerCodigoEstado(

            item.estado

          ) === codigo

      )

      .length;

  }

  private valoresUnicos(

    valores:

      (

        string |

        null |

        undefined

      )[]

  ): string[] {

    return [

      ...new Set(

        valores

          .map(

            valor =>

              valor?.trim()

          )

          .filter(

            (valor):

              valor is string =>

                !!valor

          )

      )

    ]

      .sort(

        (a, b) =>

          a.localeCompare(

            b,

            'es',

            {

              sensitivity: 'base'

            }

          )

      );

  }

  private normalizar(

    valor:

      string |

      null |

      undefined

  ): string {

    return (

      valor

        ?.trim()

        .toLocaleLowerCase('es')

      ??

      ''

    );

  }

}
