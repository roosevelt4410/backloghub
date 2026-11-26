export interface EtapaIniciativa {

  // =========================================================
  // IDENTIFICACIÓN
  // =========================================================

  id: number;

  iniciativaId: number;


  // =========================================================
  // ETAPA
  // =========================================================

  estado: string;

  responsable: string | null;


  // =========================================================
  // PLANIFICACIÓN
  // =========================================================

  fechaInicio: string;

  fechaObjetivo: string | null;

  fechaCierre: string | null;

  diasPlanificados: number | null;


  // =========================================================
  // CONTROL TEMPORAL
  // =========================================================

  diasRestantes: number | null;

  diasRetraso: number;

  estadoCumplimiento:
    | 'EN_TIEMPO'
    | 'POR_VENCER'
    | 'VENCIDA'
    | 'CUMPLIDA'
    | 'SIN_PLANIFICACION'
    | string;


  // =========================================================
  // ESTADO
  // =========================================================

  activa: boolean;
}