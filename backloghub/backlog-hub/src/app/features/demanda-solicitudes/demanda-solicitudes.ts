import { CommonModule } from '@angular/common';

import { HttpErrorResponse } from '@angular/common/http';

import { Component, OnInit, inject } from '@angular/core';

import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

import { Router } from '@angular/router';

import { catchError, forkJoin, map, of, switchMap } from 'rxjs';



import { DemandaService } from '../../services/demanda.service';

import { CatalogosService, Catalogo, CatalogoValor } from '../../services/catalogos.service';

import {

  OrganizacionService, Equipo, Integrante, UsuarioOrganizacion

} from '../../services/organizacion.service';

import {

  CrearSolicitudDemandaRequest, SolicitudDemandaResponse

} from '../../core/models/demanda.model';



interface Opcion { valor: string; nombre: string; }

type CampoCatalogo = 'clasificaciones' | 'areasSolicitantes' | 'aplicativos';



@Component({

  selector: 'app-demanda-solicitudes',

  standalone: true,

  imports: [CommonModule, ReactiveFormsModule],

  templateUrl: './demanda-solicitudes.html',

  styleUrl: './demanda-solicitudes.css'

})

export class DemandaSolicitudes implements OnInit {

  private readonly fb = inject(FormBuilder);

  private readonly demandaService = inject(DemandaService);

  private readonly catalogosService = inject(CatalogosService);

  private readonly organizacionService = inject(OrganizacionService);

  private readonly router = inject(Router);



  equiposDestino: Equipo[] = [];
  readonly frentesDisponibles = ['Arquitectura', 'Banca Comercial', 'Banca Personas', 'Desarrollo', 'TI Transversales'];

  integrantesPorEquipo = new Map<number, Integrante[]>();

  usuariosOrganizacion: UsuarioOrganizacion[] = [];

  equipoSeleccionadoId: number | null = null;

  clasificaciones: string[] = [];

  areasSolicitantes: string[] = [];

  aplicativos: string[] = [];

  productOwners: Opcion[] = [];



  cargandoDatos = true;

  advertenciasDatos: string[] = [];

  guardando = false;

  error = '';

  exito = '';

  solicitudCreada: SolicitudDemandaResponse | null = null;



  readonly formulario = this.fb.nonNullable.group({

    equipoDestino: ['', Validators.required],
    frente: ['', Validators.required],

    productOwner: ['', Validators.required],

    clasificacion: ['', Validators.required],

    areaSolicitante: ['', Validators.required],

    centroCostos: [''],

    aplicativo: ['', Validators.required],

    titulo: ['', [Validators.required, Validators.maxLength(200)]],

    objetivo: ['', Validators.required],

    justificacion: ['', Validators.required],

    descripcion: ['', Validators.required],

    areasIntervienenTexto: [''],

    criteriosTecnicos: [''],

    urlPrototipo: ['', Validators.pattern(/^https?:\/\/.+/i)]

  });



  readonly criteriosAceptacion = new FormArray<FormGroup>([]);



  constructor() { this.agregarCriterio(); }



  ngOnInit(): void { this.cargarDatos(); }



  cargarDatos(): void {

    this.cargandoDatos = true;

    this.advertenciasDatos = [];



    // Se resuelven los catálogos registrados antes de consultar sus valores.

    const catalogos$ = this.catalogosService.listarCatalogos().pipe(

      switchMap(catalogos => {

        const definiciones: Array<{ campo: CampoCatalogo; alias: string[] }> = [

          { campo: 'clasificaciones', alias: ['CLASIFICACION', 'CLASIFICACIONES'] },

          { campo: 'areasSolicitantes', alias: ['AREA_SOLICITANTE', 'AREAS_SOLICITANTES'] },

          { campo: 'aplicativos', alias: ['APLICACION', 'APLICATIVO', 'APLICACIONES', 'APLICATIVOS'] }

        ];

        const consultas = definiciones.map(def => {

          const catalogo = this.encontrarCatalogo(catalogos, def.alias);

          if (!catalogo) {

            return of({ campo: def.campo, valores: [] as CatalogoValor[], error: 'Catálogo no configurado' });

          }

          return this.catalogosService.listarValores(catalogo.codigo).pipe(

            map(valores => ({ campo: def.campo, valores, error: '' })),

            catchError(() => of({ campo: def.campo, valores: [] as CatalogoValor[], error: 'No se pudo consultar' }))

          );

        });

        return forkJoin(consultas);

      }),

      catchError(() => {

        this.advertenciasDatos.push('No se pudo consultar el listado de catálogos.');

        return of([] as Array<{ campo: CampoCatalogo; valores: CatalogoValor[]; error: string }>);

      })

    );



    const equipos$ = this.organizacionService.equipos().pipe(

      catchError(() => {

        this.advertenciasDatos.push('No se pudieron consultar los equipos de Organización.');

        return of([] as Equipo[]);

      })

    );

    const usuarios$ = this.organizacionService.usuarios().pipe(

      catchError(() => {

        this.advertenciasDatos.push('No se pudieron consultar los usuarios de Organización.');

        return of([] as UsuarioOrganizacion[]);

      })

    );



    forkJoin({ catalogos: catalogos$, equipos: equipos$, usuarios: usuarios$ }).pipe(

      switchMap(({ catalogos, equipos, usuarios }) => {

        for (const resultado of catalogos) {

          const opciones = resultado.valores

            .filter(valor => valor.activo)

            .sort((a, b) => a.orden - b.orden || a.nombre.localeCompare(b.nombre, 'es'))

            .map(valor => valor.nombre);

          this[resultado.campo] = [...new Set(opciones)];

          if (resultado.error) this.advertenciasDatos.push(`${this.nombreCampo(resultado.campo)}: ${resultado.error}.`);

        }



        const equiposActivos = equipos.filter(e => e.activo);

        this.equiposDestino = [...equiposActivos].sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'));

        this.usuariosOrganizacion = usuarios;

        if (!this.equiposDestino.length) this.advertenciasDatos.push('No hay equipos activos disponibles.');



        if (!equiposActivos.length) {

          return of({ usuarios, grupos: [] as Integrante[][], equiposActivos });

        }

        return forkJoin(equiposActivos.map(e =>

          this.organizacionService.integrantes(e.id).pipe(

            catchError(() => {

              this.advertenciasDatos.push(`No se pudieron consultar los integrantes del equipo ${e.nombre}.`);

              return of([] as Integrante[]);

            })

          )

        )).pipe(map(grupos => ({ usuarios, grupos, equiposActivos })));

      })

    ).subscribe({

      next: ({ usuarios, grupos, equiposActivos }) => {

        this.usuariosOrganizacion = usuarios;

        this.integrantesPorEquipo = new Map(

          equiposActivos.map((equipo, index) => [equipo.id, grupos[index] ?? []])

        );

        this.actualizarProductOwners();

        this.cargandoDatos = false;

      },

      error: () => {

        this.advertenciasDatos.push('No se pudo completar la carga de los datos del formulario.');

        this.cargandoDatos = false;

      }

    });

  }





  seleccionarEquipo(): void {

    const nombre = this.formulario.controls.equipoDestino.value;

    this.equipoSeleccionadoId = this.equiposDestino.find(e => e.nombre === nombre)?.id ?? null;

    this.formulario.controls.productOwner.setValue('');

    this.actualizarProductOwners();

  }



  private actualizarProductOwners(): void {

    const integrantes = this.equipoSeleccionadoId == null

      ? [] : (this.integrantesPorEquipo.get(this.equipoSeleccionadoId) ?? []);

    const usuariosPorId = new Map(this.usuariosOrganizacion.map(u => [u.id, u]));

    const owners = integrantes

      .filter(i => i.activo && this.normalizar(i.rolFuncional) === 'PRODUCTOWNER')

      .map(i => usuariosPorId.get(i.usuarioId))

      .filter((u): u is UsuarioOrganizacion => !!u);

    this.productOwners = [...new Map(owners.map(u => [u.id, {

      valor: u.nombreCompleto,

      nombre: `${u.nombreCompleto} (${u.usuarioRed})`

    }])).values()].sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'));

  }



  get avisoProductOwner(): string {

    if (this.cargandoDatos || this.equipoSeleccionadoId == null || this.productOwners.length) return '';

    return 'Este equipo no tiene un integrante activo con rol Product Owner. Configúralo en Organización.';

  }



  private encontrarCatalogo(catalogos: Catalogo[], alias: string[]): Catalogo | undefined {

    return catalogos.find(c => c.activo && alias.some(a => this.normalizar(a) === this.normalizar(c.codigo)));

  }



  private normalizar(valor: string): string {

    return valor.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^a-zA-Z0-9]/g, '').toUpperCase();

  }



  private nombreCampo(campo: CampoCatalogo): string {

    return { clasificaciones: 'Clasificación', areasSolicitantes: 'Área solicitante', aplicativos: 'Aplicativo' }[campo];

  }



  agregarCriterio(): void {

    this.criteriosAceptacion.push(this.fb.nonNullable.group({

      dado: ['', Validators.required],

      cuando: ['', Validators.required],

      entonces: ['', Validators.required]

    }));

  }



  eliminarCriterio(index: number): void {

    if (this.criteriosAceptacion.length > 1) this.criteriosAceptacion.removeAt(index);

  }



  campoInvalido(nombre: string): boolean {

    const control = this.formulario.get(nombre);

    return !!control && control.invalid && (control.touched || control.dirty);

  }



  criterioInvalido(index: number, campo: string): boolean {

    const control = this.criteriosAceptacion.at(index).get(campo);

    return !!control && control.invalid && (control.touched || control.dirty);

  }



  guardar(): void {

    if (this.guardando || this.cargandoDatos) return;

    this.error = '';

    this.exito = '';

    this.solicitudCreada = null;

    this.formulario.markAllAsTouched();

    this.criteriosAceptacion.markAllAsTouched();



    if (this.formulario.invalid || this.criteriosAceptacion.invalid) {

      this.error = 'Revisa los campos obligatorios y completa los criterios de aceptación.';

      return;

    }



    const v = this.formulario.getRawValue();

    const request: CrearSolicitudDemandaRequest = {

      equipoDestino: v.equipoDestino.trim(),
   /*    frente: v.frente.trim(), */

      productOwner: v.productOwner.trim(),

      clasificacion: v.clasificacion.trim(),

      areaSolicitante: v.areaSolicitante.trim(),

      centroCostos: v.centroCostos.trim(),

      aplicativo: v.aplicativo.trim(),

      titulo: v.titulo.trim(),

      objetivo: v.objetivo.trim(),

      justificacion: v.justificacion.trim(),

      descripcion: v.descripcion.trim(),

      areasIntervienen: v.areasIntervienenTexto.split(',').map(a => a.trim()).filter(Boolean),

      criteriosAceptacion: this.criteriosAceptacion.controls.map(c => {

        const x = c.getRawValue();

        return { dado: x.dado.trim(), cuando: x.cuando.trim(), entonces: x.entonces.trim() };

      }),

      criteriosTecnicos: v.criteriosTecnicos.trim(),

      urlPrototipo: v.urlPrototipo.trim()

    };



    this.guardando = true;

    this.demandaService.crearSolicitud(request).subscribe({

      next: response => {

        this.guardando = false;

        this.solicitudCreada = response;

        const id = response.iniciativaId ?? response.id;

        if (id !== null && id !== undefined && String(id).trim() !== '') {

          void this.router.navigate(['/demanda/solicitudes', id]);

          return;

        }

        this.exito = 'La solicitud fue registrada correctamente.';

        this.formulario.reset();

        this.criteriosAceptacion.clear();

        this.agregarCriterio();

      },

      error: (err: HttpErrorResponse) => {

        this.guardando = false;

        this.error = typeof err.error === 'string' && err.error.trim()

          ? err.error

          : err.error?.message || 'No fue posible registrar la solicitud.';

        console.error('Error creando solicitud:', err);

      }

    });

  }



  limpiar(): void {

    if (this.guardando) return;

    this.formulario.reset();

    this.equipoSeleccionadoId = null;

    this.productOwners = [];

    this.criteriosAceptacion.clear();

    this.agregarCriterio();

    this.error = '';

    this.exito = '';

    this.solicitudCreada = null;

  }

}
