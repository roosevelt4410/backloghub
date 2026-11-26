export type TipoCampoDemanda = 'texto' | 'textarea' | 'numero' | 'fecha' | 'url' | 'seleccion';

export interface CampoFormularioDemanda {
  clave: string;
  etiqueta: string;
  tipo: TipoCampoDemanda;
  requerido?: boolean;
  opciones?: readonly string[];
  placeholder?: string;
}

// Configuración inicial sujeta a validación con el motor de demanda.
export const CAMPOS_FORMULARIO_DEMANDA: Record<string, readonly CampoFormularioDemanda[]> = {
  '1.1': [
    { clave: 'descripcionNecesidad', etiqueta: 'Descripción de la necesidad', tipo: 'textarea', requerido: true },
    { clave: 'objetivoNegocio', etiqueta: 'Objetivo de negocio', tipo: 'textarea' },
    { clave: 'impactoEsperado', etiqueta: 'Impacto esperado', tipo: 'textarea' }
  ],
  '1.2': [
    { clave: 'resultadoEvaluacion', etiqueta: 'Resultado de evaluación', tipo: 'seleccion', opciones: ['Aprobable', 'Requiere ajustes', 'No aprobable'], requerido: true },
    { clave: 'claridad', etiqueta: 'Claridad de la necesidad', tipo: 'textarea' },
    { clave: 'completitud', etiqueta: 'Completitud de la información', tipo: 'textarea' },
    { clave: 'observacionesEvaluacion', etiqueta: 'Observaciones de evaluación', tipo: 'textarea' }
  ],
  '1.3': [
    { clave: 'analisisInicial', etiqueta: 'Análisis inicial', tipo: 'textarea', requerido: true },
    { clave: 'dependencias', etiqueta: 'Dependencias identificadas', tipo: 'textarea' },
    { clave: 'riesgos', etiqueta: 'Riesgos identificados', tipo: 'textarea' }
  ],
  '1.4': [
    { clave: 'prioridad', etiqueta: 'Prioridad', tipo: 'seleccion', opciones: ['Alta', 'Media', 'Baja'], requerido: true },
    { clave: 'tamano', etiqueta: 'Tamaño', tipo: 'seleccion', opciones: ['S', 'M', 'L'] },
    { clave: 'proceso', etiqueta: 'Proceso', tipo: 'texto' },
    { clave: 'agrupador', etiqueta: 'Agrupador', tipo: 'texto' },
    { clave: 'responsables', etiqueta: 'Responsables', tipo: 'textarea' },
    { clave: 'proveedores', etiqueta: 'Proveedores', tipo: 'textarea' },
    { clave: 'ciclo', etiqueta: 'Ciclo', tipo: 'texto' },
    { clave: 'sharepoint', etiqueta: 'Enlace SharePoint', tipo: 'url' }
  ],
  '2.3': [
    { clave: 'alcanceFuncional', etiqueta: 'Alcance funcional', tipo: 'textarea', requerido: true },
    { clave: 'criteriosAceptacion', etiqueta: 'Criterios de aceptación', tipo: 'textarea' },
    { clave: 'prototipos', etiqueta: 'Enlace a prototipos', tipo: 'url' }
  ],
  '2.4': [
    { clave: 'impactoContable', etiqueta: 'Impacto contable', tipo: 'seleccion', opciones: ['Sí', 'No', 'Por definir'], requerido: true },
    { clave: 'observacionesContables', etiqueta: 'Observaciones contables', tipo: 'textarea' }
  ]
};
