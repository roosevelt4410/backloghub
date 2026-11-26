import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  Output,
  SimpleChanges,
  inject
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';


export interface SeguimientoData {

  estado: string;

  observacion: string;

  diasPlanificados: number | null;

  responsable: string | null;
}


@Component({
  selector: 'app-seguimiento-form',

  imports: [
    ReactiveFormsModule
  ],

  templateUrl:
    './seguimiento-form.html',

  styleUrl:
    './seguimiento-form.css'
})
export class SeguimientoForm
  implements OnChanges {

  // =========================================================
  // FORM BUILDER
  // =========================================================

  private readonly fb =
    inject(FormBuilder);


  // =========================================================
  // INPUTS
  // =========================================================

  @Input()
  numeroIniciativa = 0;


  @Input()
  estadoActual = '';


  @Input()
  responsableActual:
    string | null = null;


  @Input()
  diasPlanificadosActual:
    number | null = null;


  // =========================================================
  // OUTPUTS
  // =========================================================

  @Output()
  cerrar =
    new EventEmitter<void>();


  @Output()
  guardar =
    new EventEmitter<SeguimientoData>();


  // =========================================================
  // ESTADOS OFICIALES
  // =========================================================

  readonly estados = [

    '0.Sin iniciar',

    '1.Requerimiento',

    '2.Análisis',

    '3.Diseño técnico',

    '4.Estimación',

    '5.Aprobación estimación',

    '6.Desarrollo',

    '7.Pruebas',

    '8.Certificación',

    '9.Despliegue',

    '10.Bloqueado'

  ];


  // =========================================================
  // FORMULARIO
  // =========================================================

  readonly form =
    this.fb.group({

      estado: [
        '',
        Validators.required
      ],

      observacion: [
        '',
        [
          Validators.required,
          Validators.minLength(5)
        ]
      ],

      diasPlanificados: [
        null as number | null
      ],

      responsable: [
        ''
      ]

    });


  // =========================================================
  // CAMBIOS DE INPUT
  // =========================================================

  ngOnChanges(
    changes: SimpleChanges
  ): void {

    if (
      changes['estadoActual'] ||
      changes['responsableActual'] ||
      changes['diasPlanificadosActual']
    ) {

      this.form.patchValue({

        estado:
          this.estadoActual ?? '',

        responsable:
          this.responsableActual ?? '',

        diasPlanificados:
          this.diasPlanificadosActual ?? null

      });

    }

  }


  // =========================================================
  // CANCELAR
  // =========================================================

  cancelar(): void {

    this.cerrar.emit();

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


    this.guardar.emit({

      estado:
        value.estado ?? '',

      observacion:
        value.observacion
          ?.trim() ?? '',

      diasPlanificados:
        value.diasPlanificados ?? null,

      responsable:
        value.responsable
          ?.trim() || null

    });

  }

}