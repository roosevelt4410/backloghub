export interface ClasificacionOrdenTrabajo {
  nombre: string;
  total: number;
  conOt: number;
  sinOt: number;
  porcentajeConOt: number;
  porcentajeSinOt: number;
}

export interface BacklogItem {
  id?: number;
  numero: number | null;
  createdAt?: string;
  updatedAt?: string;
  frente: string;
  clasificacion: string;
  tipo: string;
  epicaId: number | null;
  epicaPadre: string;
  aplicativo: string;
  proceso: string;
  tema: string;
  wo: string | null;
  nombreWo: string;
  descripcionWo: string;
  ordenTrabajo: string;
  estado: string;
  tamano: string;
  prioridadBacklog: number | null;
  prioridadNegocio: number | null;
  prioridadTecnica: string;
  sprint: string;
  tiempoEstimado: number | null;
  areaSolicitante: string;
  areaImpacto: string;
  usuarioSolicitante: string;
  fechaSolicitud: string | null;
  resumenNecesidad: string;
  projectLead: string;
  ingenieroSoluciones: string;
  ingenieroRequerimientos: string;
  ingenieroRqm: string;
  expertoFuncional: string;
  expertoTecnico: string;
  aliado: string;
  aliadoDesarrollo: string;
  aliadoCalidad: string;
  casaQa: string;
  costoDesarrollo: number | null;
  costoPruebas: number | null;
  observaciones: string;
}
