import {
  Component,
  computed,
  inject,
  signal
} from '@angular/core';

import { CommonModule } from '@angular/common';

import { BacklogService } from '../../services/backlog.service';

@Component({
  selector: 'app-executive-analysis',
  standalone: true,
  imports: [
    CommonModule
  ],
  templateUrl: './executive-analysis.html',
  styleUrl: './executive-analysis.css'
})
export class ExecutiveAnalysis {

  private readonly backlogService =
    inject(BacklogService);

  // =========================================================
  // FUENTE REAL
  // =========================================================

  readonly backlog =
    this.backlogService.items;

  // =========================================================
  // PREGUNTA ACTIVA
  // =========================================================

  readonly preguntaActiva =
    signal<string>('demanda');

  // =========================================================
  // KPI GENERALES
  // =========================================================

  readonly total =
    computed(() =>
      this.backlog().length
    );

  readonly horasEstimadas =
    computed(() =>
      this.backlog().reduce(
        (total, item) =>
          total + (item.tiempoEstimado ?? 0),
        0
      )
    );

  readonly bloqueadas =
    computed(() =>
      this.backlogService.getBloqueadas()
    );

  readonly prioridadUno =
    computed(() =>
      this.backlogService.getPrioridadUno()
    );

  // =========================================================
  // DEMANDA
  // =========================================================

  readonly areas =
    computed(() =>
      this.backlogService
        .getAreasSolicitantes()
        .slice(0, 8)
    );

  readonly epicas =
    computed(() =>
      this.backlogService
        .getEpicas()
        .slice(0, 8)
    );

  // =========================================================
  // CAPACIDAD
  // =========================================================

  readonly ingenieros =
    computed(() =>
      this.backlogService
        .getIngenierosSoluciones()
        .slice(0, 8)
    );

  // =========================================================
  // PRIORIDADES
  // =========================================================

  readonly prioridades =
    computed(() =>
      this.backlogService.getPrioridades()
    );

  // =========================================================
  // ESTADOS
  // =========================================================

  readonly estados =
    computed(() =>
      this.backlogService.getEstados()
    );

  // =========================================================
  // CALIDAD DE INFORMACIÓN
  // =========================================================

  readonly sinIngeniero =
    computed(() =>
      this.backlogService
        .getSinIngenieroSoluciones()
    );

  readonly sinPrioridad =
    computed(() =>
      this.backlogService
        .getSinPrioridad()
    );

  readonly sinEstimacion =
    computed(() =>
      this.backlogService
        .getSinEstimacion()
    );

  // =========================================================
  // ANÁLISIS EJECUTIVO - DEMANDA
  // =========================================================

  readonly areaPrincipal =
    computed(() =>
      this.areas()[0] ?? null
    );

  readonly areaSecundaria =
    computed(() =>
      this.areas()[1] ?? null
    );

  readonly concentracionTop2Areas =
    computed(() => {

      const primera =
        this.areaPrincipal()?.cantidad ?? 0;

      const segunda =
        this.areaSecundaria()?.cantidad ?? 0;

      return primera + segunda;
    });

  readonly porcentajeTop2Areas =
    computed(() =>
      this.porcentaje(
        this.concentracionTop2Areas()
      )
    );

  readonly epicaPrincipal =
    computed(() =>
      this.epicas()[0] ?? null
    );

  readonly epicaSecundaria =
    computed(() =>
      this.epicas()[1] ?? null
    );

  readonly concentracionTop2Epicas =
    computed(() => {

      const primera =
        this.epicaPrincipal()?.cantidad ?? 0;

      const segunda =
        this.epicaSecundaria()?.cantidad ?? 0;

      return primera + segunda;
    });

  readonly porcentajeTop2Epicas =
    computed(() =>
      this.porcentaje(
        this.concentracionTop2Epicas()
      )
    );

  // =========================================================
  // ANÁLISIS EJECUTIVO - CAPACIDAD POR HORAS
  // =========================================================

  readonly cargaIngenieros =
    computed(() => {

      const mapa = new Map<
        string,
        {
          nombre: string;
          cantidad: number;
          horas: number;
        }
      >();

      for (const item of this.backlog()) {

        const nombre =
          item.ingenieroSoluciones?.trim();

        if (!nombre) {
          continue;
        }

        const actual =
          mapa.get(nombre) ?? {
            nombre,
            cantidad: 0,
            horas: 0
          };

        actual.cantidad += 1;

        actual.horas +=
          item.tiempoEstimado ?? 0;

        mapa.set(
          nombre,
          actual
        );
      }

      const totalHoras =
        Array.from(
          mapa.values()
        ).reduce(
          (total, item) =>
            total + item.horas,
          0
        );

      return Array.from(
        mapa.values()
      )
        .map(item => ({
          ...item,

          porcentajeHoras:
            totalHoras > 0
              ? Math.round(
                  (item.horas / totalHoras) *
                  100
                )
              : 0
        }))
        .sort(
          (a, b) =>
            b.horas - a.horas
        );
    });

  // =========================================================
  // MAYOR ESFUERZO
  // =========================================================

  readonly ingenieroMayorEsfuerzo =
    computed(() =>
      this.cargaIngenieros()[0] ?? null
    );

  // =========================================================
  // MAYOR VOLUMEN
  // =========================================================

  readonly ingenieroMayorVolumen =
    computed(() => {

      const ingenieros =
        [...this.cargaIngenieros()];

      ingenieros.sort(
        (a, b) =>
          b.cantidad - a.cantidad
      );

      return ingenieros[0] ?? null;
    });

  // =========================================================
  // PROMEDIO DE HORAS POR INICIATIVA
  // =========================================================

  readonly promedioHoras =
    computed(() => {

      const cantidad =
        this.backlog().filter(
          item =>
            item.tiempoEstimado !== null &&
            item.tiempoEstimado !== undefined
        ).length;

      if (!cantidad) {
        return 0;
      }

      return Math.round(
        this.horasEstimadas() /
        cantidad
      );
    });

  // =========================================================
  // ANÁLISIS EJECUTIVO - PRIORIDAD
  // =========================================================

  readonly prioridadPrincipal =
    computed(() => {

      const prioridades =
        [...this.prioridades()];

      prioridades.sort(
        (a, b) =>
          b.cantidad - a.cantidad
      );

      return prioridades[0] ?? null;
    });

  readonly porcentajePrioridadUno =
    computed(() =>
      this.porcentaje(
        this.prioridadUno()
      )
    );

  // =========================================================
  // ANÁLISIS EJECUTIVO - ESTADOS
  // =========================================================

  readonly estadoPrincipal =
    computed(() => {

      const estados =
        [...this.estados()];

      estados.sort(
        (a, b) =>
          b.cantidad - a.cantidad
      );

      return estados[0] ?? null;
    });

  readonly estadoSecundario =
    computed(() => {

      const estados =
        [...this.estados()];

      estados.sort(
        (a, b) =>
          b.cantidad - a.cantidad
      );

      return estados[1] ?? null;
    });

  // =========================================================
  // ANÁLISIS EJECUTIVO - RIESGO
  // =========================================================

  readonly totalSenalesAtencion =
    computed(() =>
      this.bloqueadas() +
      this.sinIngeniero() +
      this.sinPrioridad() +
      this.sinEstimacion()
    );

  readonly porcentajeBloqueadas =
    computed(() =>
      this.porcentaje(
        this.bloqueadas()
      )
    );

  readonly porcentajeSinIngeniero =
    computed(() =>
      this.porcentaje(
        this.sinIngeniero()
      )
    );

  readonly porcentajeSinPrioridad =
    computed(() =>
      this.porcentaje(
        this.sinPrioridad()
      )
    );

  // =========================================================
  // HALLAZGO EJECUTIVO
  // =========================================================

  readonly hallazgoEjecutivo =
    computed(() => {

      const pregunta =
        this.preguntaActiva();

      // -----------------------------------------------------
      // DEMANDA / ÁREAS
      // -----------------------------------------------------

      if (
        pregunta === 'demanda' ||
        pregunta === 'areas'
      ) {

        const principal =
          this.areaPrincipal();

        const secundaria =
          this.areaSecundaria();

        if (!principal) {
          return {
            titulo:
              'Sin información de demanda',
            descripcion:
              'No existen datos suficientes para analizar la concentración de la demanda.'
          };
        }

        if (!secundaria) {
          return {
            titulo:
              'Demanda concentrada en un área',
            descripcion:
              `${principal.nombre} concentra ` +
              `${principal.cantidad} iniciativas, equivalentes al ` +
              `${principal.porcentaje}% del portafolio.`
          };
        }

        return {
          titulo:
            'Concentración de la demanda',

          descripcion:
            `${principal.nombre} y ${secundaria.nombre} ` +
            `concentran conjuntamente ` +
            `${this.concentracionTop2Areas()} iniciativas, ` +
            `equivalentes aproximadamente al ` +
            `${this.porcentajeTop2Areas()}% del portafolio.`
        };
      }

      // -----------------------------------------------------
      // CAPACIDAD
      // -----------------------------------------------------

      if (pregunta === 'capacidad') {

        const esfuerzo =
          this.ingenieroMayorEsfuerzo();

        const volumen =
          this.ingenieroMayorVolumen();

        if (!esfuerzo || !volumen) {
          return {
            titulo:
              'Sin información de capacidad',
            descripcion:
              'No existen datos suficientes para analizar la distribución de carga.'
          };
        }

        if (
          esfuerzo.nombre ===
          volumen.nombre
        ) {

          return {
            titulo:
              'Concentración de carga',

            descripcion:
              `${esfuerzo.nombre} presenta actualmente ` +
              `el mayor volumen y el mayor esfuerzo estimado, ` +
              `con ${esfuerzo.cantidad} iniciativas y ` +
              `${this.formatearNumero(esfuerzo.horas)} horas estimadas.`
          };
        }

        return {
          titulo:
            'Volumen y esfuerzo no recaen en la misma persona',

          descripcion:
            `${volumen.nombre} concentra el mayor número de iniciativas ` +
            `(${volumen.cantidad}), mientras que ` +
            `${esfuerzo.nombre} concentra el mayor esfuerzo estimado ` +
            `(${this.formatearNumero(esfuerzo.horas)} horas).`
        };
      }

      // -----------------------------------------------------
      // PRIORIDAD
      // -----------------------------------------------------

      if (pregunta === 'prioridad') {

        return {
          titulo:
            'Composición por prioridad',

          descripcion:
            `Las iniciativas clasificadas como prioridad 1 representan ` +
            `${this.porcentajePrioridadUno()}% del portafolio, ` +
            `con ${this.prioridadUno()} de ${this.total()} iniciativas.`
        };
      }

      // -----------------------------------------------------
      // RIESGO
      // -----------------------------------------------------

      if (pregunta === 'riesgo') {

        if (
          this.totalSenalesAtencion() === 0
        ) {

          return {
            titulo:
              'Sin señales de calidad pendientes',

            descripcion:
              'No se identifican iniciativas bloqueadas ni registros pendientes de responsable, prioridad o estimación.'
          };
        }

        return {
          titulo:
            'Señales que requieren seguimiento',

          descripcion:
            `Actualmente se identifican ` +
            `${this.bloqueadas()} iniciativas bloqueadas, ` +
            `${this.sinIngeniero()} sin Ingeniero de Soluciones, ` +
            `${this.sinPrioridad()} sin prioridad y ` +
            `${this.sinEstimacion()} sin estimación registrada.`
        };
      }

      // -----------------------------------------------------
      // ESTADOS
      // -----------------------------------------------------

      if (pregunta === 'estados') {

        const principal =
          this.estadoPrincipal();

        if (!principal) {
          return {
            titulo:
              'Sin información de flujo',
            descripcion:
              'No existen estados disponibles para analizar el flujo actual del portafolio.'
          };
        }

        return {
          titulo:
            'Estado predominante del portafolio',

          descripcion:
            `${principal.nombre} es actualmente el estado con mayor ` +
            `cantidad de iniciativas, con ${principal.cantidad} registros ` +
            `(${principal.porcentaje}% del portafolio).`
        };
      }

      // -----------------------------------------------------
      // DEFAULT
      // -----------------------------------------------------

      return {
        titulo:
          'Análisis ejecutivo',

        descripcion:
          'Seleccione una pregunta para consultar el comportamiento actual del portafolio.'
      };
    });

  // =========================================================
  // ACCIONES
  // =========================================================

  seleccionarPregunta(
    pregunta: string
  ): void {

    this.preguntaActiva.set(
      pregunta
    );
  }

  // =========================================================
  // UTILIDADES
  // =========================================================

  porcentaje(
    cantidad: number
  ): number {

    const total =
      this.total();

    if (!total) {
      return 0;
    }

    return Math.round(
      (cantidad / total) * 100
    );
  }

  formatearNumero(
    valor: number
  ): string {

    return new Intl.NumberFormat(
      'es-CO',
      {
        maximumFractionDigits: 0
      }
    ).format(valor);
  }
}