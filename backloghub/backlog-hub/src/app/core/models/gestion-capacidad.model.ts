// =========================================================
// DETALLE DE CAPACIDAD POR PERSONA
// =========================================================

export interface GestionCapacidad {

  talentoId: number;
  talento: string;
  rol: string;
  periodo: string;

  capacidadInstalada: number;
  esfuerzoAsignado: number;
  capacidadDisponible: number;
  porcentajeUtilizacion: number;

  totalIniciativas: number;
}


// =========================================================
// RESUMEN EJECUTIVO POR ROL
// =========================================================

export interface ResumenCapacidadRol {

  rol: string;

  // Campo actual enviado por backend
  cantidadTalentos: number;

  capacidadInstalada: number;
  esfuerzoAsignado: number;
  capacidadDisponible: number;
  porcentajeUtilizacion: number;

  // =======================================================
  // CAMPOS AUXILIARES UTILIZADOS POR DASHBOARD
  // =======================================================

  totalPersonas?: number;

  totalIniciativas?: number;

  estadoCapacidad?: string;
}


// =========================================================
// MODELO AUXILIAR PARA EL DASHBOARD
// =========================================================

export interface IndicadorCapacidad {

  titulo: string;
  valor: number;
  unidad: string;
  descripcion: string;
}


// =========================================================
// ESTADO VISUAL
// =========================================================

export type EstadoVisualCapacidad =
  | 'critico'
  | 'alto'
  | 'normal'
  | 'disponible';