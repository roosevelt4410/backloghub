import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { GestionCapacidadService } from '../../services/gestion-capacidad.service';

import {
  GestionCapacidad,
  ResumenCapacidadRol
} from '../../core/models/gestion-capacidad.model';

@Component({
  selector: 'app-gestion-capacidad',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './gestion-capacidad.html',
  styleUrl: './gestion-capacidad.css'
})
export class GestionCapacidadComponent implements OnInit {

  // =========================================================
  // PERIODO
  // =========================================================

  periodoSeleccionado = 'SP0';

  periodos: string[] = [
    'SP0',
    'SP1',
    'SP2',
    'SP3',
    'SP4',
    'SP5'
  ];


  // =========================================================
  // DATOS BACKEND
  // =========================================================

  capacidades: GestionCapacidad[] = [];

  resumenRoles: ResumenCapacidadRol[] = [];


  // =========================================================
  // ESTADO
  // =========================================================

  cargando = false;

  error = '';


  // =========================================================
  // FILTROS
  // =========================================================

  busqueda = '';

  rolSeleccionado = 'TODOS';


  constructor(
    private readonly gestionCapacidadService: GestionCapacidadService
  ) {}


  // =========================================================
  // INIT
  // =========================================================

  ngOnInit(): void {

    this.cargarInformacion();

  }


  // =========================================================
  // CARGAR INFORMACIÓN
  // =========================================================

  cargarInformacion(): void {

    this.cargando = true;
    this.error = '';

    this.cargarCapacidades();
    /* this.cargarResumenRoles(); */

  }


  // =========================================================
  // CAPACIDAD POR PERSONA
  // =========================================================

 private cargarCapacidades(): void {

  console.time('TOTAL_GESTION_CAPACIDAD');

  console.log(
    '🚀 INICIO petición:',
    new Date().toISOString(),
    this.periodoSeleccionado
  );

  this.gestionCapacidadService
    .obtenerPorPeriodo(
      this.periodoSeleccionado
    )
    .subscribe({

      next: (data) => {

        console.timeLog(
          'TOTAL_GESTION_CAPACIDAD',
          '✅ BACKEND RESPONDIÓ'
        );

        console.log(
          '📦 Registros recibidos:',
          data?.length
        );

        this.capacidades = data ?? [];

        console.timeLog(
          'TOTAL_GESTION_CAPACIDAD',
          '✅ ARRAY ASIGNADO'
        );

        this.cargando = false;

        console.timeEnd(
          'TOTAL_GESTION_CAPACIDAD'
        );
      },

      error: (error) => {

        console.error(
          '❌ Error consultando capacidades',
          error
        );

        this.capacidades = [];

        this.error =
          'No fue posible consultar la capacidad del periodo.';

        this.cargando = false;

        console.timeEnd(
          'TOTAL_GESTION_CAPACIDAD'
        );
      }

    });
}


  // =========================================================
  // RESUMEN POR ROL
  // =========================================================

  private cargarResumenRoles(): void {

    this.gestionCapacidadService
      .obtenerResumenRoles(
        this.periodoSeleccionado
      )
      .subscribe({

        next: (data) => {

          this.resumenRoles = data ?? [];

        },

        error: (error) => {

          console.error(
            'Error consultando resumen de roles',
            error
          );

          this.resumenRoles = [];

        }

      });

  }


  // =========================================================
  // CAMBIO DE PERIODO
  // =========================================================

  cambiarPeriodo(): void {

    this.rolSeleccionado = 'TODOS';
    this.busqueda = '';

    this.cargarInformacion();

  }


  // =========================================================
  // ROLES DISPONIBLES
  // =========================================================

  get roles(): string[] {

    return [
      ...new Set(
        this.capacidades
          .map(item => item.rol)
          .filter(Boolean)
      )
    ];

  }


  // =========================================================
  // CAPACIDADES FILTRADAS
  // =========================================================

  get capacidadesFiltradas(): GestionCapacidad[] {

    const texto =
      this.busqueda
        .trim()
        .toLowerCase();

    return this.capacidades.filter(item => {

      const cumpleRol =
        this.rolSeleccionado === 'TODOS' ||
        item.rol === this.rolSeleccionado;

      const cumpleBusqueda =
        !texto ||
        item.talento
          ?.toLowerCase()
          .includes(texto) ||
        item.rol
          ?.toLowerCase()
          .includes(texto);

      return cumpleRol && cumpleBusqueda;

    });

  }


  // =========================================================
  // KPI - CAPACIDAD INSTALADA
  // =========================================================

  get capacidadInstaladaTotal(): number {

    return this.capacidades.reduce(
      (total, item) =>
        total + Number(item.capacidadInstalada ?? 0),
      0
    );

  }


  // =========================================================
  // KPI - ESFUERZO ASIGNADO
  // =========================================================

  get esfuerzoAsignadoTotal(): number {

    return this.capacidades.reduce(
      (total, item) =>
        total + Number(item.esfuerzoAsignado ?? 0),
      0
    );

  }


  // =========================================================
  // KPI - CAPACIDAD DISPONIBLE
  // =========================================================

  get capacidadDisponibleTotal(): number {

    return this.capacidades.reduce(
      (total, item) =>
        total + Number(item.capacidadDisponible ?? 0),
      0
    );

  }


  // =========================================================
  // KPI - UTILIZACIÓN GLOBAL
  // =========================================================

  get porcentajeUtilizacionGlobal(): number {

    if (this.capacidadInstaladaTotal <= 0) {
      return 0;
    }

    return (
      this.esfuerzoAsignadoTotal /
      this.capacidadInstaladaTotal
    ) * 100;

  }


  // =========================================================
  // KPI - TOTAL PERSONAS
  // =========================================================

  get totalTalentos(): number {

    return this.capacidades.length;

  }


  // =========================================================
  // UTILIZACIÓN VISUAL
  // =========================================================

  porcentajeVisual(
    porcentaje: number | null | undefined
  ): number {

    const valor = Number(porcentaje ?? 0);

    if (valor < 0) {
      return 0;
    }

    if (valor > 100) {
      return 100;
    }

    return valor;

  }


  // =========================================================
  // ESTADO DE CAPACIDAD
  // =========================================================

  estadoCapacidad(
    item: GestionCapacidad
  ): string {

    const porcentaje =
      Number(item.porcentajeUtilizacion ?? 0);

    if (porcentaje >= 100) {
      return 'SATURADO';
    }

    if (porcentaje >= 80) {
      return 'ALTO';
    }

    if (porcentaje >= 50) {
      return 'MEDIO';
    }

    return 'DISPONIBLE';

  }


  // =========================================================
  // CLASE ESTADO
  // =========================================================

  claseEstado(
    item: GestionCapacidad
  ): string {

    const estado =
      this.estadoCapacidad(item);

    switch (estado) {

      case 'SATURADO':
        return 'bg-red-50 text-red-700 border-red-200';

      case 'ALTO':
        return 'bg-amber-50 text-amber-700 border-amber-200';

      case 'MEDIO':
        return 'bg-blue-50 text-blue-700 border-blue-200';

      default:
        return 'bg-emerald-50 text-emerald-700 border-emerald-200';

    }

  }


  // =========================================================
  // FORMATEAR ROL
  // =========================================================

  formatearRol(
    rol: string | null | undefined
  ): string {

    if (!rol) {
      return 'Sin rol';
    }

    return rol
      .replaceAll('_', ' ')
      .toLowerCase()
      .replace(/\b\w/g, letra =>
        letra.toUpperCase()
      );

  }

}