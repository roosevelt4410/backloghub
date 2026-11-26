// =========================================================
// SEGUIMIENTO DEVUELTO POR SPRING BOOT
// =========================================================

export interface Seguimiento {

  id: number;

  iniciativaId: number;

  etapaIniciativaId: number | null;

  estadoAnterior: string | null;

  estadoNuevo: string;

  comentario: string;

  usuario: string;

  createdAt: string;
}


// =========================================================
// REQUEST PARA CREAR SEGUIMIENTO
// =========================================================

export interface SeguimientoRequest {

  comentario: string;

  estadoNuevo: string;

  diasPlanificados?: number | null;

  responsable?: string | null;
}