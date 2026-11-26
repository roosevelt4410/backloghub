import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';

import * as echarts from 'echarts';

import { BacklogService } from '../../services/backlog.service';


@Component({
  selector: 'app-executive',
  standalone: true,
  imports: [
    CommonModule
  ],
  templateUrl: './executive.html',
  styleUrl: './executive.css'
})
export class Executive implements AfterViewInit, OnDestroy {

  // =========================================================
  // SERVICIOS
  // =========================================================

  private readonly backlogService =
    inject(BacklogService);


  // =========================================================
  // REFERENCIAS DE GRÁFICOS
  // =========================================================

  @ViewChild('statusChart')
  statusChart!: ElementRef<HTMLDivElement>;

  @ViewChild('epicChart')
  epicChart!: ElementRef<HTMLDivElement>;

  @ViewChild('areaChart')
  areaChart!: ElementRef<HTMLDivElement>;

  @ViewChild('engineerChart')
  engineerChart!: ElementRef<HTMLDivElement>;


  // =========================================================
  // INSTANCIAS ECHARTS
  // =========================================================

  private charts: echarts.ECharts[] = [];


  // =========================================================
  // CONTROL DE INICIALIZACIÓN
  // =========================================================

  private graficosInicializados = false;


  // =========================================================
  // KPIs
  // =========================================================

  get totalIniciativas(): number {
    return this.backlogService.getTotalIniciativas();
  }


  get prioridadUno(): number {
    return this.backlogService.getPrioridadUno();
  }


  get bloqueadas(): number {
    return this.backlogService.getBloqueadas();
  }


  get horasEstimadas(): number {
    return this.backlogService.getTotalTiempoEstimado();
  }


  get entregadas(): number {
    return this.backlogService.getEnEntrega();
  }


  get sinIniciar(): number {
    return this.backlogService.getSinIniciar();
  }


  // =========================================================
  // ESTADOS
  // =========================================================

  get estados(): {
    nombre: string;
    valor: number;
    codigo: string;
  }[] {

    return this.backlogService
      .getEstados()
      .map((estado, index) => ({
        nombre: estado.nombre,
        valor: estado.cantidad,
        codigo: String(index)
      }));
  }


  // =========================================================
  // ÉPICAS
  // =========================================================

  get epicas(): {
    name: string;
    value: number;
  }[] {

    return this.backlogService
      .getEpicas()
      .map(epica => ({
        name: epica.nombre,
        value: epica.cantidad
      }));
  }


  // =========================================================
  // ÁREAS SOLICITANTES
  // =========================================================

  get areas(): {
    nombre: string;
    valor: number;
  }[] {

    return this.backlogService
      .getAreasSolicitantes()
      .map(area => ({
        nombre: area.nombre,
        valor: area.cantidad
      }));
  }


  // =========================================================
  // INGENIERÍA DE SOLUCIONES
  // =========================================================

  get ingenieros(): {
    nombre: string;
    valor: number;
  }[] {

    return this.backlogService
      .getIngenierosSoluciones()
      .map(ingeniero => ({
        nombre: ingeniero.nombre,
        valor: ingeniero.cantidad
      }));
  }


  // =========================================================
  // SEÑALES EJECUTIVAS
  // =========================================================

  get senales(): {
    tipo: string;
    titulo: string;
    descripcion: string;
  }[] {

    const total =
      this.totalIniciativas;

    const porcentajePrioridadUno =
      total
        ? Math.round(
            (this.prioridadUno / total) * 100
          )
        : 0;


    return [

      {
        tipo: 'critical',

        titulo:
          `${this.bloqueadas} iniciativas bloqueadas`,

        descripcion:
          'Requieren seguimiento para identificar dependencias y acciones de desbloqueo.'
      },

      {
        tipo: 'warning',

        titulo:
          `${this.sinIniciar} iniciativas aún no han iniciado`,

        descripcion:
          'Representan una concentración relevante de demanda pendiente dentro del portafolio.'
      },

      {
        tipo: 'info',

        titulo:
          `${this.prioridadUno} iniciativas tienen prioridad 1`,

        descripcion:
          `${porcentajePrioridadUno}% del portafolio está clasificado en el nivel más alto de prioridad.`
      },

      {
        tipo: 'success',

        titulo:
          `${this.entregadas} iniciativas se encuentran en entrega`,

        descripcion:
          'Corresponden a iniciativas actualmente clasificadas en estado de entrega.'
      }

    ];
  }


  // =========================================================
  // CICLO DE VIDA
  // =========================================================

  ngAfterViewInit(): void {

    /*
     * BacklogService inicia la carga HTTP desde su constructor.
     *
     * Esperamos hasta tener información antes de crear ECharts,
     * porque los gráficos necesitan los datos reales del backend.
     */

    this.esperarDatos();
  }


  ngOnDestroy(): void {

    window.removeEventListener(
      'resize',
      this.redimensionarGraficos
    );

    this.charts.forEach(chart => {
      chart.dispose();
    });

    this.charts = [];
  }


  // =========================================================
  // ESPERAR INFORMACIÓN DEL BACKEND
  // =========================================================

  private esperarDatos(): void {

    const revisar = (): void => {

      if (
        this.backlogService.getTotalIniciativas() > 0
      ) {

        if (!this.graficosInicializados) {

          this.graficosInicializados = true;

          setTimeout(() => {

            this.crearGraficos();

            window.addEventListener(
              'resize',
              this.redimensionarGraficos
            );

            this.imprimirValidacion();

          }, 0);
        }

        return;
      }


      /*
       * Si todavía está realizando el GET,
       * esperamos un instante y volvemos a revisar.
       */

      if (this.backlogService.cargando()) {

        setTimeout(
          revisar,
          100
        );

        return;
      }


      /*
       * Puede ocurrir que el servicio haya sido creado
       * antes de entrar a Executive.
       *
       * Si todavía no hay datos y no existe error,
       * esperamos un ciclo adicional.
       */

      if (!this.backlogService.error()) {

        setTimeout(
          revisar,
          100
        );
      }
    };


    revisar();
  }


  // =========================================================
  // CREAR TODOS LOS GRÁFICOS
  // =========================================================

  private crearGraficos(): void {

    this.crearGraficoEstados();

    this.crearGraficoEpicas();

    this.crearGraficoAreas();

    this.crearGraficoIngenieros();
  }


  // =========================================================
  // VALIDACIÓN TEMPORAL
  // =========================================================

  private imprimirValidacion(): void {

    console.group(
      'BACKLOG HUB - VALIDACIÓN EXECUTIVE'
    );

    console.log(
      'Total iniciativas:',
      this.totalIniciativas
    );

    console.log(
      'Prioridad 1:',
      this.prioridadUno
    );

    console.log(
      'Bloqueadas:',
      this.bloqueadas
    );

    console.log(
      'Horas estimadas:',
      this.horasEstimadas
    );

    console.log(
      'Entrega:',
      this.entregadas
    );

    console.log(
      'Sin iniciar:',
      this.sinIniciar
    );

    console.table(
      this.estados
    );

    console.table(
      this.epicas
    );

    console.table(
      this.areas
    );

    console.table(
      this.ingenieros
    );

    console.groupEnd();
  }


  // =========================================================
  // RESPONSIVE
  // =========================================================

  private redimensionarGraficos = (): void => {

    this.charts.forEach(chart => {
      chart.resize();
    });
  };


  // =========================================================
  // ESTADOS
  // =========================================================

  private crearGraficoEstados(): void {

    const chart = echarts.init(
      this.statusChart.nativeElement
    );


    chart.setOption({

      animationDuration: 900,

      animationEasing: 'cubicOut',


      grid: {

        top: 12,

        right: 45,

        bottom: 8,

        left: 115,

        containLabel: false
      },


      tooltip: {

        trigger: 'axis',

        axisPointer: {
          type: 'shadow'
        },

        backgroundColor: '#07140d',

        borderColor:
          'rgba(255,255,255,.10)',

        textStyle: {
          color: '#ffffff',
          fontSize: 12
        },

        formatter: (params: any) => {

          const item =
            params[0];

          return `
            <div style="padding:4px 3px">

              <div
                style="
                  font-size:11px;
                  color:#9ca3af;
                  margin-bottom:5px
                "
              >
                Estado
              </div>

              <strong
                style="
                  font-size:13px;
                  color:#ffffff
                "
              >
                ${item.name}
              </strong>

              <div
                style="
                  margin-top:6px;
                  color:#6ee7a0
                "
              >
                ${item.value} iniciativas
              </div>

            </div>
          `;
        }
      },


      xAxis: {

        type: 'value',

        show: false
      },


      yAxis: {

        type: 'category',

        inverse: true,

        data:
          this.estados.map(
            estado =>
              estado.nombre
          ),

        axisTick: {
          show: false
        },

        axisLine: {
          show: false
        },

        axisLabel: {

          color: '#66756c',

          fontSize: 11,

          margin: 14
        }
      },


      series: [

        {

          type: 'bar',

          data:
            this.estados.map(
              estado =>
                estado.valor
            ),

          barWidth: 10,

          showBackground: true,

          backgroundStyle: {

            color: '#f0f4f1',

            borderRadius: 20
          },

          itemStyle: {

            borderRadius: 20,

            color: (params: any) => {

              const nombre =
                this.estados[
                  params.dataIndex
                ].nombre;


              const normalizado =
                nombre
                  .trim()
                  .toLowerCase()
                  .normalize('NFD')
                  .replace(
                    /[\u0300-\u036f]/g,
                    ''
                  );


              if (
                normalizado.includes(
                  'bloque'
                )
              ) {

                return '#c62828';
              }


              if (
                normalizado.includes(
                  'cancel'
                )
              ) {

                return '#8b9690';
              }


              if (
                normalizado.includes(
                  'entrega'
                )
              ) {

                return '#0f7a3d';
              }


              return '#27a85d';
            }
          },

          label: {

            show: true,

            position: 'right',

            distance: 10,

            color: '#26352c',

            fontSize: 11,

            fontWeight: 700
          }

        }

      ]

    });


    this.charts.push(chart);
  }


  // =========================================================
  // TREEMAP ÉPICAS
  // =========================================================

  private crearGraficoEpicas(): void {

    const chart = echarts.init(
      this.epicChart.nativeElement
    );


    chart.setOption({

      animationDuration: 1000,

      animationEasing: 'cubicOut',


      tooltip: {

        backgroundColor: '#07140d',

        borderColor:
          'rgba(255,255,255,.10)',

        textStyle: {

          color: '#ffffff',

          fontSize: 12
        },

        formatter: (params: any) => {

          return `
            <div style="padding:4px 3px">

              <div
                style="
                  font-size:11px;
                  color:#9ca3af
                "
              >
                Épica
              </div>

              <strong
                style="
                  display:block;
                  margin-top:4px
                "
              >
                ${params.name}
              </strong>

              <span
                style="
                  display:block;
                  margin-top:6px;
                  color:#6ee7a0
                "
              >
                ${params.value} iniciativas
              </span>

            </div>
          `;
        }
      },


      series: [

        {

          type: 'treemap',

          roam: false,

          nodeClick: false,

          breadcrumb: {
            show: false
          },

          data:
            this.epicas,

          label: {

            show: true,

            formatter:
              '{b}\n{c}',

            color: '#ffffff',

            fontSize: 11,

            fontWeight: 700,

            lineHeight: 17
          },

          upperLabel: {
            show: false
          },

          itemStyle: {

            borderColor: '#ffffff',

            borderWidth: 3,

            gapWidth: 2,

            borderRadius: 8
          },

          levels: [

            {

              itemStyle: {

                borderColor: '#ffffff',

                borderWidth: 3,

                gapWidth: 3
              },

              color: [

                '#075329',

                '#116f3a',

                '#198447',

                '#249854',

                '#32a961',

                '#43795a',

                '#315e46',

                '#6f7f75'

              ]

            }

          ]

        }

      ]

    });


    this.charts.push(chart);
  }


  // =========================================================
  // DEMANDA POR ÁREA
  // =========================================================

  private crearGraficoAreas(): void {

    const chart = echarts.init(
      this.areaChart.nativeElement
    );


    chart.setOption({

      animationDuration: 900,


      grid: {

        top: 8,

        right: 40,

        bottom: 10,

        left: 125
      },


      tooltip: {

        trigger: 'axis',

        axisPointer: {
          type: 'shadow'
        },

        backgroundColor: '#07140d',

        borderColor:
          'rgba(255,255,255,.10)',

        textStyle: {
          color: '#ffffff'
        }
      },


      xAxis: {

        type: 'value',

        show: false
      },


      yAxis: {

        type: 'category',

        inverse: true,

        data:
          this.areas.map(
            area =>
              area.nombre
          ),

        axisLine: {
          show: false
        },

        axisTick: {
          show: false
        },

        axisLabel: {

          color: '#69786f',

          fontSize: 10
        }
      },


      series: [

        {

          type: 'bar',

          data:
            this.areas.map(
              area =>
                area.valor
            ),

          barWidth: 8,

          showBackground: true,

          backgroundStyle: {

            color: '#f1f4f2',

            borderRadius: 20
          },

          itemStyle: {

            borderRadius: 20,

            color: '#116f3a'
          },

          label: {

            show: true,

            position: 'right',

            color: '#25372c',

            fontWeight: 700,

            fontSize: 10
          }

        }

      ]

    });


    this.charts.push(chart);
  }


  // =========================================================
  // INGENIEROS
  // =========================================================

  private crearGraficoIngenieros(): void {

    const chart = echarts.init(
      this.engineerChart.nativeElement
    );


    const colores = [

      '#075329',

      '#148344',

      '#38a866',

      '#91c7a8',

      '#5b8f70',

      '#315e46',

      '#7aa68b',

      '#9db9a7'

    ];


    const data =
      this.ingenieros.map(
        (ingeniero, index) => ({

          value:
            ingeniero.valor,

          name:
            ingeniero.nombre,

          itemStyle: {

            color:
              colores[
                index %
                colores.length
              ]

          }

        })
      );


    chart.setOption({

      animationDuration: 1000,


      tooltip: {

        trigger: 'item',

        backgroundColor: '#07140d',

        borderColor:
          'rgba(255,255,255,.10)',

        textStyle: {
          color: '#ffffff'
        },

        formatter: (params: any) => `

          <div style="padding:4px">

            <strong>
              ${params.name}
            </strong>

            <div
              style="
                margin-top:5px;
                color:#6ee7a0
              "
            >
              ${params.value} iniciativas
            </div>

          </div>

        `
      },


      series: [

        {

          type: 'pie',

          radius: [
            '57%',
            '78%'
          ],

          center: [
            '50%',
            '47%'
          ],

          avoidLabelOverlap: true,

          itemStyle: {

            borderColor: '#ffffff',

            borderWidth: 4,

            borderRadius: 7
          },

          label: {
            show: false
          },

          emphasis: {

            scale: true,

            scaleSize: 5
          },

          data

        }

      ]

    });


    this.charts.push(chart);
  }

}