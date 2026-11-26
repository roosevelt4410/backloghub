import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
  inject,
  ChangeDetectorRef
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  CommonModule
} from '@angular/common';

import {
  BacklogItem
} from '../../core/models/backlog-item.model';

import {
  Epica
} from '../../core/models/epica.model';

import {
  EpicaService
} from '../../services/epica.service';


@Component({
  selector: 'app-iniciativa-form',

  standalone: true,

  imports: [
    CommonModule,
    ReactiveFormsModule
  ],

  templateUrl: './iniciativa-form.html',

  styleUrl: './iniciativa-form.css'
})
export class IniciativaForm
  implements OnInit, OnChanges {

  // =========================================================
  // DEPENDENCIAS
  // =========================================================

  private readonly fb =
    inject(FormBuilder);

  private readonly epicaService =
    inject(EpicaService);

    private readonly cdr = inject(ChangeDetectorRef);


  // =========================================================
  // INPUTS
  // =========================================================

  @Input()
  titulo =
    'Nueva iniciativa';

  @Input()
  subtitulo =
    'Registra la información de la iniciativa y su planificación dentro del backlog.';

  /**
   * null  -> creación
   * valor -> edición
   */
  @Input()
  iniciativa:
    BacklogItem | null = null;


  // =========================================================
  // OUTPUTS
  // =========================================================

  @Output()
  cerrar =
    new EventEmitter<void>();

  @Output()
  guardar =
    new EventEmitter<BacklogItem>();


  // =========================================================
  // ESTADO DEL COMPONENTE
  // =========================================================

  epicas: Epica[] = [];

  cargandoEpicas = false;

  errorEpicas = '';


  // =========================================================
  // CATÁLOGOS
  // =========================================================

  readonly estados = [
  '0.Sin iniciar',
  '1.Diagnóstico',
  '2.Requerimiento',
  '3.Diseño técnico',
  '4.Estimación',
  '5.Desarrollo',
  '6.En pruebas',
  '7.Despliegue',
  '8.Estabilización',
  '9.Entrega',
  '10.Bloqueado',
  '11.Cancelado'
];

  readonly tamanos = [
  'XS',
  'S',
  'M',
  'L',
  'XL'
];

  readonly sprints = [
    'SP0',
    'SP1',
    'SP2'
  ];

  readonly areasSolicitantes = [
    'Comercial',
    'Operaciones',
    'Tecnologia',
    'Corporativo Coomeva',
    'Riesgo Operativo',
    'Seguridad de Infomación',
    'OPTI'
  ];

  readonly frentes = [
  'Banca Comercial',
  'Banca Personas',
  'TI Transversales'
];

  readonly ingenierosSoluciones = [
    'Deyvi Yarley Minota',
    'Jessica Fernanda Olave',
    'Roosevelt Andres Riobo',
    'Yan Carlos Cerquera'
  ];

  readonly prioridades = [
    1,
    2,
    3
  ];

  readonly clasificaciones = [
  'Evolutivo',
  'Proyecto',
  'Reclamación',
  'Regulatorio',
  'Mandato',
  'Administrativo',
  'Técnica'
];


  // =========================================================
  // FORMULARIO
  // =========================================================

  readonly form =
    this.fb.group({

      // -------------------------------------------------------
      // IDENTIFICACIÓN
      // -------------------------------------------------------

      epicaId: [
        null as number | null,
        Validators.required
      ],

      tema: [
        '',
        Validators.required
      ],

      aplicativo: [
        ''
      ],

      proceso: [
        ''
      ],

      frente: [
        ''
      ],

      clasificacion: [
        ''
      ],

      tipo: [
        ''
      ],

      wo: [
        ''
      ],

      nombreWo: [
        ''
      ],

      descripcionWo: [
        ''
      ],

      ordenTrabajo: [
        ''
      ],


      // -------------------------------------------------------
      // PLANIFICACIÓN
      // -------------------------------------------------------

      estado: [
        '0.Sin iniciar',
        Validators.required
      ],

      tamano: [
        ''
      ],

      prioridadBacklog: [
        null as number | null
      ],

      prioridadNegocio: [
        null as number | null
      ],

      prioridadTecnica: [
        ''
      ],

      sprint: [
        ''
      ],

      tiempoEstimado: [
        null as number | null
      ],


      // -------------------------------------------------------
      // SOLICITUD
      // -------------------------------------------------------

      areaSolicitante: [
        ''
      ],

      areaImpacto: [
        ''
      ],

      usuarioSolicitante: [
        ''
      ],

      fechaSolicitud: [
        ''
      ],

      resumenNecesidad: [
        ''
      ],


      // -------------------------------------------------------
      // RESPONSABLES
      // -------------------------------------------------------

      projectLead: [
        ''
      ],

      ingenieroSoluciones: [
        ''
      ],

      ingenieroRequerimientos: [
        ''
      ],

      ingenieroRqm: [
        ''
      ],

      expertoFuncional: [
        ''
      ],

      expertoTecnico: [
        ''
      ],


      // -------------------------------------------------------
      // PROVEEDORES / EJECUCIÓN
      // -------------------------------------------------------

      aliado: [
        ''
      ],

      aliadoDesarrollo: [
        ''
      ],

      aliadoCalidad: [
        ''
      ],

      casaQa: [
        ''
      ],


      // -------------------------------------------------------
      // COSTOS
      // -------------------------------------------------------

      costoDesarrollo: [
        null as number | null
      ],

      costoPruebas: [
        null as number | null
      ]

    });


  // =========================================================
  // INICIALIZACIÓN
  // =========================================================

  ngOnInit(): void {

    this.cargarEpicas();

  }


  // =========================================================
  // CAMBIOS DE INPUT
  // =========================================================

  ngOnChanges(
    changes: SimpleChanges
  ): void {

    if (
      !changes['iniciativa']
    ) {
      return;
    }

    if (
      this.iniciativa
    ) {

      this.cargarIniciativa(
        this.iniciativa
      );

      return;
    }

    this.limpiarFormulario();
  }


  // =========================================================
  // CARGAR ÉPICAS DESDE BACKEND
  // =========================================================

 cargarEpicas(): void {

  this.cargandoEpicas = true;
  this.errorEpicas = '';

  this.epicaService.listarActivas().subscribe({

    next: (epicas: Epica[]) => {

      this.epicas = epicas ?? [];
      this.cargandoEpicas = false;

      if (this.epicas.length === 0) {
        this.errorEpicas =
          'No hay épicas activas disponibles.';
      }

      this.sincronizarEpicaSeleccionada();

      this.cdr.markForCheck();
    },

    error: (error) => {

      console.error(
        '[ÉPICAS] Error de consulta:',
        error
      );

      this.cargandoEpicas = false;
      this.errorEpicas =
        'No fue posible cargar las épicas.';

      this.cdr.markForCheck();
    }
  });
}


private sincronizarEpicaSeleccionada(): void {

  if (!this.iniciativa || !this.epicas.length) {
    return;
  }

  const epicaId = this.iniciativa.epicaId;

  // Prioridad: relación por ID
  if (epicaId != null) {

    const encontrada = this.epicas.find(
      epica => Number(epica.id) === Number(epicaId)
    );

    if (encontrada) {
      this.form.controls.epicaId.setValue(
        Number(encontrada.id),
        { emitEvent: false }
      );
      return;
    }
  }

  // Compatibilidad con iniciativas anteriores
  const nombre = this.iniciativa.epicaPadre
    ?.trim()
    .toLowerCase();

  if (!nombre) {
    return;
  }

  const encontrada = this.epicas.find(
    epica =>
      epica.nombre.trim().toLowerCase() === nombre
  );

  if (encontrada) {
    this.form.controls.epicaId.setValue(
      Number(encontrada.id),
      { emitEvent: false }
    );
  }
}


  // =========================================================
  // PRECARGAR INICIATIVA
  // =========================================================

  private cargarIniciativa(
    item: BacklogItem
  ): void {

    console.log(
  '[EDITAR INICIATIVA] Clasificación recibida:',
  item.clasificacion
);

    this.form.patchValue({

      // IDENTIFICACIÓN

      epicaId:
  item.epicaId != null
    ? Number(item.epicaId)
    : null,

      tema:
        item.tema ?? '',

      aplicativo:
        item.aplicativo ?? '',

      proceso:
        item.proceso ?? '',

      frente:
        item.frente ?? '',

      clasificacion:
  this.resolverClasificacion(item.clasificacion),

      tipo:
        item.tipo ?? '',

      wo:
        item.wo ?? '',

      nombreWo:
        item.nombreWo ?? '',

      descripcionWo:
        item.descripcionWo ?? '',

      ordenTrabajo:
        item.ordenTrabajo ?? '',


      // PLANIFICACIÓN

 estado:
  this.resolverEstado(item.estado),

      tamano:
        item.tamano ?? '',

      prioridadBacklog:
        item.prioridadBacklog,

      prioridadNegocio:
        item.prioridadNegocio,

      prioridadTecnica:
        item.prioridadTecnica ?? '',

      sprint:
        item.sprint ?? '',

      tiempoEstimado:
        item.tiempoEstimado,


      // SOLICITUD

      areaSolicitante:
        item.areaSolicitante ?? '',

      areaImpacto:
        item.areaImpacto ?? '',

      usuarioSolicitante:
        item.usuarioSolicitante ?? '',

      fechaSolicitud:
        item.fechaSolicitud ?? '',

      resumenNecesidad:
        item.resumenNecesidad ?? '',


      // RESPONSABLES

      projectLead:
        item.projectLead ?? '',

      ingenieroSoluciones:
        item.ingenieroSoluciones ?? '',

      ingenieroRequerimientos:
        item.ingenieroRequerimientos ?? '',

      ingenieroRqm:
        item.ingenieroRqm ?? '',

      expertoFuncional:
        item.expertoFuncional ?? '',

      expertoTecnico:
        item.expertoTecnico ?? '',


      // PROVEEDORES

      aliado:
        item.aliado ?? '',

      aliadoDesarrollo:
        item.aliadoDesarrollo ?? '',

      aliadoCalidad:
        item.aliadoCalidad ?? '',

      casaQa:
        item.casaQa ?? '',


      // COSTOS

      costoDesarrollo:
        item.costoDesarrollo,

      costoPruebas:
        item.costoPruebas

    });

    /**
     * Si por alguna razón el JSON todavía no trae epicaId
     * pero sí trae epicaPadre, resolvemos la relación
     * utilizando el catálogo cargado.
     */
    if (
      !item.epicaId &&
      item.epicaPadre &&
      this.epicas.length
    ) {

      this.seleccionarEpicaLegada(
        item.epicaPadre
      );
    }
  }


  // =========================================================
  // RESOLVER ÉPICA LEGADA
  // =========================================================

  private seleccionarEpicaLegada(
    nombreEpica: string
  ): void {

    if (
      !nombreEpica
    ) {
      return;
    }

    const epica =
      this.epicas.find(
        item =>
          item.nombre
            .trim()
            .toLowerCase() ===
          nombreEpica
            .trim()
            .toLowerCase()
      );

    if (
      epica
    ) {

      this.form.controls
        .epicaId
        .setValue(
          epica.id
        );
    }
  }


  // =========================================================
  // LIMPIAR FORMULARIO
  // =========================================================

  private limpiarFormulario(): void {

    this.form.reset({

      epicaId:
        null,

      tema:
        '',

      aplicativo:
        '',

      proceso:
        '',

      frente:
        '',

      clasificacion:
        '',

      tipo:
        '',

      wo:
        '',

      nombreWo:
        '',

      descripcionWo:
        '',

      ordenTrabajo:
        '',

      estado:
        '0.Sin iniciar',

      tamano:
        '',

      prioridadBacklog:
        null,

      prioridadNegocio:
        null,

      prioridadTecnica:
        '',

      sprint:
        '',

      tiempoEstimado:
        null,

      areaSolicitante:
        '',

      areaImpacto:
        '',

      usuarioSolicitante:
        '',

      fechaSolicitud:
        '',

      resumenNecesidad:
        '',

      projectLead:
        '',

      ingenieroSoluciones:
        '',

      ingenieroRequerimientos:
        '',

      ingenieroRqm:
        '',

      expertoFuncional:
        '',

      expertoTecnico:
        '',

      aliado:
        '',

      aliadoDesarrollo:
        '',

      aliadoCalidad:
        '',

      casaQa:
        '',

      costoDesarrollo:
        null,

      costoPruebas:
        null

    });

  }


  // =========================================================
  // GUARDAR
  // =========================================================

  enviar(): void {

    if (
      this.form.invalid
    ) {

      this.form
        .markAllAsTouched();

      return;
    }

    const value =
      this.form.getRawValue();


    // ---------------------------------------------------------
    // OBTENER ÉPICA SELECCIONADA
    // ---------------------------------------------------------

    const epicaSeleccionada =
      this.epicas.find(
        epica =>
          epica.id ===
          value.epicaId
      );


    if (
      !epicaSeleccionada
    ) {

      this.form.controls
        .epicaId
        .setErrors({
          epicaInvalida: true
        });

      return;
    }


    // =========================================================
    // CONSTRUIR OBJETO
    // =========================================================

    const item: BacklogItem = {

      // -------------------------------------------------------
      // SISTEMA
      // -------------------------------------------------------

      ...(this.iniciativa?.id
        ? {
            id:
              this.iniciativa.id
          }
        : {}),

      numero:
        this.iniciativa?.numero ??
        0,


      // -------------------------------------------------------
      // IDENTIFICACIÓN
      // -------------------------------------------------------

      frente:
        value.frente ?? '',

      clasificacion:
        value.clasificacion ?? '',

      tipo:
        value.tipo ?? '',


      /**
       * IMPORTANTE:
       *
       * Durante la migración mantenemos sincronizados:
       *
       * epicaId    -> relación nueva
       * epicaPadre -> compatibilidad con módulos existentes
       */

      epicaId:
        epicaSeleccionada.id,

      epicaPadre:
        epicaSeleccionada.nombre,


      aplicativo:
        value.aplicativo ?? '',

      proceso:
        value.proceso ?? '',

      tema:
        value.tema ?? '',

  wo: this.iniciativa?.wo ?? '',

// El nombre WO será el nombre de la iniciativa.
nombreWo: value.tema?.trim() ?? '',

      descripcionWo:
        value.descripcionWo ?? '',

      ordenTrabajo:
        value.ordenTrabajo ?? '',


      // -------------------------------------------------------
      // PLANIFICACIÓN
      // -------------------------------------------------------

      estado:
        value.estado ??
        '0.Sin iniciar',

      tamano:
        value.tamano ?? '',

      prioridadBacklog:
        value.prioridadBacklog,

      prioridadNegocio:
        value.prioridadNegocio,

      prioridadTecnica:
        value.prioridadTecnica ?? '',

      sprint:
        value.sprint ?? '',

      tiempoEstimado:
        value.tiempoEstimado,


      // -------------------------------------------------------
      // SOLICITUD
      // -------------------------------------------------------

      areaSolicitante:
        value.areaSolicitante ?? '',

      areaImpacto:
        value.areaImpacto ?? '',

      usuarioSolicitante:
        value.usuarioSolicitante ?? '',

      fechaSolicitud:
        value.fechaSolicitud ||
        null,

      resumenNecesidad:
        value.resumenNecesidad ?? '',


      // -------------------------------------------------------
      // RESPONSABLES
      // -------------------------------------------------------

      projectLead:
        value.projectLead ?? '',

      ingenieroSoluciones:
        value.ingenieroSoluciones ?? '',

      ingenieroRequerimientos:
        value.ingenieroRequerimientos ?? '',

      ingenieroRqm:
        value.ingenieroRqm ?? '',

      expertoFuncional:
        value.expertoFuncional ?? '',

      expertoTecnico:
        value.expertoTecnico ?? '',


      // -------------------------------------------------------
      // PROVEEDORES
      // -------------------------------------------------------

      aliado:
        value.aliado ?? '',

      aliadoDesarrollo:
        value.aliadoDesarrollo ?? '',

      aliadoCalidad:
        value.aliadoCalidad ?? '',

      casaQa:
        value.casaQa ?? '',


      // -------------------------------------------------------
      // COSTOS
      // -------------------------------------------------------

      costoDesarrollo:
        value.costoDesarrollo,

      costoPruebas:
        value.costoPruebas,


      // -------------------------------------------------------
      // SEGUIMIENTO
      // -------------------------------------------------------

      /**
       * Seguimos sin modificar las observaciones desde
       * este formulario para no destruir seguimiento existente.
       */
      observaciones:
        this.iniciativa
          ?.observaciones ??
        ''

    };


    // =========================================================
    // EMITIR
    // =========================================================

    this.guardar.emit(
      item
    );

  }


  // =========================================================
  // CERRAR
  // =========================================================

  cancelar(): void {

    this.cerrar.emit();

  }


  private resolverClasificacion(
  valor: string | null | undefined
): string {

  if (!valor) {
    return '';
  }

  const normalizar = (texto: string): string =>
    texto
      .trim()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();

  const valorNormalizado = normalizar(valor);

  const coincidencia = this.clasificaciones.find(
    clasificacion =>
      normalizar(clasificacion) === valorNormalizado
  );

  return coincidencia ?? '';
}



private resolverEstado(
  valor: string | null | undefined
): string {

  if (!valor?.trim()) {
    return '0.Sin iniciar';
  }

  const normalizar = (texto: string): string =>
    texto
      .trim()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase()
      .replace(/\s+/g, ' ');

  const valorNormalizado = normalizar(valor);

  // 1. Buscar coincidencia exacta
  const exacto = this.estados.find(
    estado => normalizar(estado) === valorNormalizado
  );

  if (exacto) {
    return exacto;
  }

  // 2. Buscar por número de estado
  const numero = valorNormalizado.match(/^(\d+)\s*\.?\s*/);

  if (numero) {
    const encontrado = this.estados.find(
      estado => estado.startsWith(`${Number(numero[1])}.`)
    );

    if (encontrado) {
      return encontrado;
    }
  }

  // 3. Buscar por nombre sin prefijo numérico
  const nombre = valorNormalizado.replace(/^\d+\s*\.?\s*/, '');

  const encontrado = this.estados.find(
    estado => {
      const nombreCatalogo = normalizar(estado)
        .replace(/^\d+\s*\.?\s*/, '');

      return nombreCatalogo === nombre;
    }
  );

  // No convertir silenciosamente un estado desconocido
  // en "Sin iniciar".
  return encontrado ?? valor;
}
}