

import {

  Component,

  OnDestroy,

  OnInit,

  computed,

  inject,

  signal

} from '@angular/core';

import { FormsModule } from '@angular/forms';

import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import Swal from 'sweetalert2';
import { Subject, takeUntil } from 'rxjs';
import { Catalogo, CatalogoValor, CatalogoValorRequest, CatalogosService } from './../../services/catalogos.service';

const ALERTA_ESTILO = {
  popup: 'rounded-3xl border border-slate-200 bg-white shadow-2xl',
  title: 'text-xl font-bold text-slate-900',
  htmlContainer: 'text-sm leading-relaxed text-slate-600',
  confirmButton: 'rounded-xl bg-emerald-700 px-6 py-3 text-sm font-semibold text-white shadow-sm hover:bg-emerald-800 focus:outline-none focus:ring-4 focus:ring-emerald-200',
  cancelButton: 'rounded-xl border border-slate-200 bg-white px-6 py-3 text-sm font-semibold text-slate-700 hover:bg-slate-50 focus:outline-none focus:ring-4 focus:ring-slate-200',
  actions: 'gap-3'
};

const alerta = Swal.mixin({
  buttonsStyling: false,
  customClass: ALERTA_ESTILO,
  reverseButtons: true,
  confirmButtonText: 'Entendido',
  cancelButtonText: 'Cancelar',
  heightAuto: false
});

const notificacion = Swal.mixin({
  toast: true,
  position: 'top-end',
  showConfirmButton: false,
  timer: 2600,
  timerProgressBar: true,
  customClass: {
    popup: 'rounded-2xl border border-emerald-100 bg-white shadow-xl',
    title: 'text-sm font-semibold text-slate-900'
  }
});



@Component({

  selector: 'app-catalogos',

  standalone: true,

  imports: [FormsModule, DecimalPipe],

  templateUrl: './catalogos.html',

  styleUrl: './catalogos.css'

})

export class Catalogos implements OnInit, OnDestroy {

  private readonly service = inject(CatalogosService);

  private readonly destroy$ = new Subject<void>();

  private solicitudValores = 0;

  readonly catalogos = signal<Catalogo[]>([]);

  readonly valores = signal<CatalogoValor[]>([]);

  readonly catalogoSeleccionado = signal<Catalogo | null>(null);

  readonly cargandoCatalogos = signal(false);

  readonly cargandoValores = signal(false);

  readonly guardando = signal(false);

  readonly error = signal('');

  readonly mensaje = signal('');

  readonly busquedaCatalogos = signal('');

  readonly busquedaValores = signal('');

  readonly filtroEstado = signal<'TODOS' | 'ACTIVOS' | 'INACTIVOS'>('TODOS');

  readonly mostrarFormulario = signal(false);

  readonly editandoId = signal<number | null>(null);

  formulario: CatalogoValorRequest = this.formularioVacio();

  readonly totalAdministrables = computed(() =>

    this.catalogos().filter(c => c.administrable).length

  );

  readonly totalSistema = computed(() =>

    this.catalogos().filter(c => !c.administrable).length

  );

  readonly catalogosFiltrados = computed(() => {

    const termino = this.normalizar(this.busquedaCatalogos());

    return this.catalogos().filter(c =>

      !termino ||

      this.normalizar(c.nombre).includes(termino) ||

      this.normalizar(c.codigo).includes(termino)

    );

  });

  readonly valoresFiltrados = computed(() => {

    const termino = this.normalizar(this.busquedaValores());

    const estado = this.filtroEstado();

    return this.valores()

      .filter(v => {

        const coincideBusqueda =

          !termino ||

          this.normalizar(v.nombre).includes(termino) ||

          this.normalizar(v.codigo).includes(termino);

        const coincideEstado =

          estado === 'TODOS' ||

          (estado === 'ACTIVOS' && v.activo) ||

          (estado === 'INACTIVOS' && !v.activo);

        return coincideBusqueda && coincideEstado;

      })

      .sort((a, b) =>

        a.orden - b.orden ||

        a.nombre.localeCompare(b.nombre, 'es')

      );

  });

  readonly totalActivos = computed(() =>

    this.valores().filter(v => v.activo).length

  );

  readonly totalInactivos = computed(() =>

    this.valores().filter(v => !v.activo).length

  );

  ngOnInit(): void {

    this.cargarCatalogos();

  }

  ngOnDestroy(): void {

    this.destroy$.next();

    this.destroy$.complete();

  }

  cargarCatalogos(): void {

    this.cargandoCatalogos.set(true);

    this.error.set('');

    this.service.listarCatalogos()

      .pipe(takeUntil(this.destroy$))

      .subscribe({

        next: catalogos => {

          const ordenados = [...catalogos].sort(

            (a, b) => a.orden - b.orden

          );

          this.catalogos.set(ordenados);

          this.cargandoCatalogos.set(false);

          const actual = this.catalogoSeleccionado();

          const seleccionado =

            ordenados.find(c => c.id === actual?.id) ??

            ordenados[0] ??

            null;

          if (seleccionado) {

            this.seleccionarCatalogo(seleccionado);

          } else {

            this.solicitudValores++;

            this.catalogoSeleccionado.set(null);

            this.valores.set([]);

          }

        },

        error: (err: HttpErrorResponse) => {

          console.error('[Catálogos] Error consultando listarCatalogos()', { status: err.status, url: err.url, message: err.message, detail: err.error });
          this.cargandoCatalogos.set(false);

          this.error.set(

            'No fue posible consultar los catálogos. Verifica la conexión con el servidor.'

          );

        }

      });

  }

  seleccionarCatalogo(catalogo: Catalogo): void {

    if (this.guardando()) {

      return;

    }

    this.catalogoSeleccionado.set(catalogo);

    this.valores.set([]);

    this.busquedaValores.set('');

    this.filtroEstado.set('TODOS');

    this.cancelarFormulario();

    this.error.set('');

    this.mensaje.set('');

    this.cargarValores(catalogo.codigo);

  }

  cargarValores(codigo?: string): void {

    const codigoActual =

      codigo ?? this.catalogoSeleccionado()?.codigo;

    if (!codigoActual) {

      return;

    }

    const solicitud = ++this.solicitudValores;

    this.cargandoValores.set(true);

    this.error.set('');

    this.service.listarValores(codigoActual)

      .pipe(takeUntil(this.destroy$))

      .subscribe({

        next: valores => {

          if (solicitud !== this.solicitudValores) {

            return;

          }

          this.valores.set(valores);

          this.cargandoValores.set(false);

        },

        error: (err: HttpErrorResponse) => {

          console.error('[Catálogos] Error consultando listarValores()', { status: err.status, url: err.url, message: err.message, detail: err.error });
          if (solicitud !== this.solicitudValores) {

            return;

          }

          this.cargandoValores.set(false);

          this.error.set(

            'No fue posible cargar los valores del catálogo.'

          );

        }

      });

  }

  nuevoValor(): void {

    if (!this.puedeEditar()) {

      return;

    }

    this.formulario = this.formularioVacio();

    this.editandoId.set(null);

    this.mostrarFormulario.set(true);

    this.error.set('');

    this.mensaje.set('');

  }

  editarValor(valor: CatalogoValor): void {

    if (!this.puedeEditar()) {

      return;

    }

    this.formulario = {

      codigo: valor.codigo,

      nombre: valor.nombre,

      orden: valor.orden,

      activo: valor.activo

    };

    this.editandoId.set(valor.id);

    this.mostrarFormulario.set(true);

    this.error.set('');

    this.mensaje.set('');

  }

  cancelarFormulario(): void {

    this.mostrarFormulario.set(false);

    this.editandoId.set(null);

    this.formulario = this.formularioVacio();

  }

  async guardarValor(): Promise<void> {

    const catalogo = this.catalogoSeleccionado();

    if (!catalogo || !this.puedeEditar() || this.guardando()) {

      return;

    }

    const request: CatalogoValorRequest = {

      codigo: this.formulario.codigo.trim().toUpperCase(),

      nombre: this.formulario.nombre.trim(),

      orden: Number(this.formulario.orden),

      activo: this.formulario.activo

    };

    if (!request.codigo || !request.nombre) {

      this.error.set('El código y el nombre son obligatorios.');
      await alerta.fire({ icon: 'warning', title: 'Datos incompletos', text: this.error() });

      return;

    }

    if (

      request.codigo.length > 150 ||

      request.nombre.length > 255

    ) {

      this.error.set(

        'El código admite hasta 150 caracteres y el nombre hasta 255.'

      );

      return;

    }

    if (

      !Number.isInteger(request.orden) ||

      request.orden < 0

    ) {

      this.error.set(

        'El orden debe ser un número entero mayor o igual a cero.'

      );

      return;

    }

    const id = this.editandoId();
    const confirmacion = await alerta.fire({
      icon: 'question',
      title: id === null ? '¿Crear valor?' : '¿Guardar cambios?',
      text: `${request.nombre} · ${catalogo.nombre}`,
      showCancelButton: true,
      confirmButtonText: id === null ? 'Crear valor' : 'Guardar cambios'
    });
    if (!confirmacion.isConfirmed || this.guardando() ||
        this.catalogoSeleccionado()?.id !== catalogo.id) return;


    const operacion = id === null

      ? this.service.crearValor(catalogo.codigo, request)

      : this.service.actualizarValor(catalogo.codigo, id, request);

    this.guardando.set(true);

    this.error.set('');

    this.mensaje.set('');

    operacion

      .pipe(takeUntil(this.destroy$))

      .subscribe({

        next: () => {

          this.guardando.set(false);

          this.cancelarFormulario();

          this.mensaje.set(

            id === null

              ? 'Valor creado correctamente.'

              : 'Valor actualizado correctamente.'

          );

          this.cargarValores(catalogo.codigo);
          void notificacion.fire({ icon: 'success', title: id === null ? 'Valor creado' : 'Valor actualizado' });

        },

        error: err => {

          this.guardando.set(false);

          if (err.status === 409) {

            this.error.set(

              'Ya existe un valor con ese código en el catálogo.'

            );

          } else if (err.status === 403) {

            this.error.set(

              'No tienes permisos para modificar este catálogo.'

            );

          } else if (err.status === 400) {

            this.error.set(

              'Los datos enviados no son válidos. Revisa el formulario.'

            );

          } else {

            this.error.set(

              'No fue posible guardar el valor. Intenta nuevamente.'

            );

          }
          void alerta.fire({ icon: 'error', title: 'No se pudo guardar', text: this.error() });

        }

      });

  }

  async cambiarEstado(valor: CatalogoValor): Promise<void> {

    const catalogo = this.catalogoSeleccionado();

    if (!catalogo || !this.puedeEditar() || this.guardando()) {

      return;

    }

    const activar = !valor.activo;
    const confirmacion = await alerta.fire({
      icon: activar ? 'question' : 'warning',
      title: activar ? '¿Activar valor?' : '¿Desactivar valor?',
      text: activar ? `«${valor.nombre}» volverá a estar disponible.` : `«${valor.nombre}» dejará de aparecer en los formularios que consulten valores activos. No se eliminará.`,
      showCancelButton: true,
      confirmButtonText: activar ? 'Sí, activar' : 'Sí, desactivar'
    });
    if (!confirmacion.isConfirmed || this.guardando() || this.catalogoSeleccionado()?.id !== catalogo.id) return;

    this.guardando.set(true);

    this.error.set('');

    this.mensaje.set('');

    this.service.cambiarEstado(

      catalogo.codigo,

      valor.id,

      !valor.activo

    )

      .pipe(takeUntil(this.destroy$))

      .subscribe({

        next: actualizado => {

          this.valores.update(actuales =>

            actuales.map(v =>

              v.id === actualizado.id ? actualizado : v

            )

          );

          this.guardando.set(false);

          this.mensaje.set(

            actualizado.activo

              ? 'Valor activado correctamente.'

              : 'Valor desactivado correctamente.'

          );
          void notificacion.fire({ icon: 'success', title: actualizado.activo ? 'Valor activado' : 'Valor desactivado' });

        },

        error: () => {

          this.guardando.set(false);

          this.error.set(

            'No fue posible cambiar el estado del valor.'

          );
          void alerta.fire({ icon: 'error', title: 'No se pudo cambiar el estado', text: this.error() });

        }

      });

  }

  puedeEditar(): boolean {

    const catalogo = this.catalogoSeleccionado();

    return !!catalogo?.administrable &&

      !!catalogo.activo;

  }

  limpiarMensajes(): void {

    this.error.set('');

    this.mensaje.set('');

  }

  private formularioVacio(): CatalogoValorRequest {

    return {

      codigo: '',

      nombre: '',

      orden: 0,

      activo: true

    };

  }

  private normalizar(valor: string): string {

    return valor

      .normalize('NFD')

      .replace(/[\u0300-\u036f]/g, '')

      .toLowerCase()

      .trim();

  }

}
