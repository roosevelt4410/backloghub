export interface CriterioAceptacion {
  dado: string;
  cuando: string;
  entonces: string;
}

export interface CrearSolicitudDemandaRequest {
  equipoDestino: string;
  productOwner: string;
  clasificacion: string;
  areaSolicitante: string;
  centroCostos: string;
  aplicativo: string;
  titulo: string;
  objetivo: string;
  justificacion: string;
  descripcion: string;
  areasIntervienen: string[];
  criteriosAceptacion: CriterioAceptacion[];
  criteriosTecnicos: string;
  urlPrototipo: string;
}

export interface CorregirSolicitudDemandaRequest {
  frente?: string;
  equipoDestino?: string;
  productOwner?: string;
  clasificacion?: string;
  areaSolicitante?: string;
  centroCostos?: string;
  aplicativo?: string;
  titulo?: string;
  objetivo?: string;
  justificacion?: string;
  descripcion?: string;
  areasIntervienen?: string[];
  criteriosAceptacion?: CriterioAceptacion[];
  criteriosTecnicos?: string;
  urlPrototipo?: string;
}

export interface SolicitudDemandaResponse {
  id: number;
  iniciativaId?: number;
  codigo?: string;
  wo?: string;
  estado?: string;
  frente?: string;
  equipoDestino?: string;
  productOwner?: string;
  clasificacion?: string;
  areaSolicitante?: string;
  centroCostos?: string;
  aplicativo?: string;
  titulo?: string;
  objetivo?: string;
  justificacion?: string;
  descripcion?: string;
  areasIntervienen?: string[];
  criteriosAceptacion?: CriterioAceptacion[];
  criteriosTecnicos?: string;
  urlPrototipo?: string;
  fechaCreacion?: string;
  fechaActualizacion?: string;
  usuarioSolicitante?: string | null;
  faseActual?: number | null;
  actividadActual?: string | null;
  actividades?: Array<{ id: number | null; codigo: string; nombre: string; estado: string; responsable: string | null }>;
}

export interface DecisionDemandaRequest {
  observaciones: string;
}

export interface CompletarActividadDemandaRequest {
  observaciones: string;
  horasEjecutadas?: number | null;
}

export interface ActividadConfiguracionDemanda {
  codigo: string;
  nombre: string;
  fase: number;
  responsableFuncional: string;
  tipoRegistro: 'REGISTRO_AVANCE' | 'APROBACION';
  activo: boolean;
  obligatoria?: boolean;
  horasSugeridas?: number;
  ansDiasHabiles?: number;
}

export interface ActividadPendienteDemanda {
  id?: number;
  iniciativaId?: number;
  actividadCodigo?: string;
  codigo?: string;
  nombre?: string;
  responsable?: string;
  estado?: string;
  fase?: number;
  fechaAsignacion?: string;
  fechaVencimiento?: string;
}

export interface HistorialDemanda {
  id?: number;
  iniciativaId?: number;
  actividadCodigo?: string;
  accion?: string;
  estadoAnterior?: string;
  estadoNuevo?: string;
  usuario?: string;
  observacion?: string;
  fecha?: string;
}

export interface AsignacionDemanda {
  id?: number;
  iniciativaId?: number;
  responsableFuncional?: string;
  usuario?: string;
  activo?: boolean;
  fechaAsignacion?: string;
}

export interface FormularioActividadDemanda {
  actividadId: number;
  codigoActividad: string;
  estadoActividad: string;
  valores: Record<string, unknown>;
  actualizadoPor: string | null;
  fechaActualizacion: string | null;
}

export interface GuardarFormularioActividadRequest {
  valores: Record<string, unknown>;
}

// Contrato opcional para campos configurados por backend.
// El catálogo local de demanda-formularios.config.ts usa otro formato
// (tipos en minúscula) y no debe sustituirse por este contrato.
export interface CampoFormularioDemanda {
  clave: string;
  etiqueta: string;
  tipo: 'TEXTO' | 'TEXTAREA' | 'NUMERO' | 'FECHA' | 'SELECT' | 'URL' | 'CHECKBOX';
  obligatorio: boolean;
  editable?: boolean;
  orden?: number;
  opciones?: Array<{ valor: string; etiqueta: string }>;
}
