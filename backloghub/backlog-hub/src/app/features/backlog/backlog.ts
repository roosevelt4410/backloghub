

import {

  Component,

  computed,

  inject,

  signal

} from '@angular/core';



import {

  ActivatedRoute,

  Router,

  RouterLink

} from '@angular/router';



import Swal from 'sweetalert2';



import {

  BacklogService

} from '../../services/backlog.service';



import {

  IniciativaForm

} from '../../shared/iniciativa-form/iniciativa-form';



import {

  BacklogItem

} from '../../core/models/backlog-item.model';





@Component({

  selector: 'app-backlog',



  imports: [

    RouterLink,

    IniciativaForm

  ],



  templateUrl: './backlog.html',



  styleUrl: './backlog.css'

})

export class Backlog {



  // =========================================================

  // SERVICIOS

  // =========================================================



  private readonly backlogService =

    inject(BacklogService);



  private readonly route =

    inject(ActivatedRoute);

  private readonly router = inject(Router);





  // =========================================================

  // DATOS DEL BACKLOG

  // =========================================================



  readonly items =

    this.backlogService.items;





  // =========================================================

  // MODAL NUEVA INICIATIVA

  // =========================================================



  readonly mostrarFormulario =

    signal(false);





  abrirFormulario(): void {



    this.mostrarFormulario.set(true);



  }





  cerrarFormulario(): void {



    this.mostrarFormulario.set(false);



  }





  // =========================================================

  // CREAR INICIATIVA

  // =========================================================



  guardarIniciativa(

    item: BacklogItem

  ): void {



    this.backlogService

      .crear(item)

      .subscribe({



        next: (creada) => {



          console.log(

            'Iniciativa creada y guardada en backend:',

            creada

          );



          this.mostrarFormulario.set(false);



          Swal.fire({

            icon: 'success',



            title: 'Iniciativa creada',



            text:

              'La iniciativa fue registrada correctamente en el backlog.',



            confirmButtonText: 'Aceptar',



            confirmButtonColor: '#15803d',



            iconColor: '#15803d',



            background: '#ffffff',



            color: '#0f172a',



            customClass: {

              popup: 'rounded-3xl',

              confirmButton:

                'rounded-xl px-6 py-2.5 font-semibold'

            }

          });



        },





        error: (error) => {



          console.error(

            'Error guardando iniciativa:',

            error

          );



          Swal.fire({

            icon: 'error',



            title: 'No se pudo crear',



            text:

              'Ocurrió un error al registrar la iniciativa. Verifica la información e intenta nuevamente.',



            confirmButtonText: 'Entendido',



            confirmButtonColor: '#b91c1c',



            iconColor: '#b91c1c',



            background: '#ffffff',



            color: '#0f172a',



            customClass: {

              popup: 'rounded-3xl',

              confirmButton:

                'rounded-xl px-6 py-2.5 font-semibold'

            }

          });



        }



      });



  }





  // =========================================================

  // ELIMINAR INICIATIVA

  // =========================================================



  eliminarIniciativa(

    item: BacklogItem

  ): void {



    const identificador =

      item.wo?.trim() ||

      item.tema?.trim() ||

      `SOL-${item.id ?? "SIN-ID"}`;





    Swal.fire({



      icon: 'warning',



      iconColor: '#b91c1c',



      title: '¿Eliminar iniciativa?',



      html: `

        <div style="

          text-align:center;

          color:#64748b;

          font-size:14px;

          line-height:1.6;

        ">

          Estás a punto de eliminar

          <strong style="color:#0f172a;">

            ${this.escaparHtml(identificador)}

          </strong>.

          <br>

          Esta acción no se puede deshacer.

        </div>

      `,



      showCancelButton: true,



      confirmButtonText: 'Sí, eliminar',



      cancelButtonText: 'Cancelar',



      confirmButtonColor: '#b91c1c',



      cancelButtonColor: '#64748b',



      reverseButtons: true,



      focusCancel: true,



      background: '#ffffff',



      color: '#0f172a',



      customClass: {

        popup: 'rounded-3xl',



        confirmButton:

          'rounded-xl px-6 py-2.5 font-semibold',



        cancelButton:

          'rounded-xl px-6 py-2.5 font-semibold'

      }



    }).then((resultado) => {



      if (!resultado.isConfirmed) {

        return;

      }





      const eliminacion =

        this.backlogService

          .eliminarPorId(item.id ?? -1);





      // -------------------------------------------------------

      // PROTECCIÓN

      // El servicio devuelve undefined si no encuentra

      // la iniciativa o si no tiene ID de backend.

      // -------------------------------------------------------



      if (!eliminacion) {



        Swal.fire({



          icon: 'error',



          title: 'No se pudo eliminar',



          text:

            'La iniciativa no tiene un identificador válido en el backend.',



          confirmButtonText: 'Entendido',



          confirmButtonColor: '#b91c1c',



          iconColor: '#b91c1c',



          background: '#ffffff',



          color: '#0f172a',



          customClass: {

            popup: 'rounded-3xl',

            confirmButton:

              'rounded-xl px-6 py-2.5 font-semibold'

          }



        });



        return;



      }





      // -------------------------------------------------------

      // MOSTRAR CARGA

      // -------------------------------------------------------



      Swal.fire({



        title: 'Eliminando iniciativa...',



        text:

          'Estamos actualizando el backlog.',



        allowOutsideClick: false,



        allowEscapeKey: false,



        showConfirmButton: false,



        background: '#ffffff',



        color: '#0f172a',



        didOpen: () => {

          Swal.showLoading();

        }



      });





      // -------------------------------------------------------

      // DELETE REAL

      // -------------------------------------------------------



      eliminacion.subscribe({



        next: () => {



          Swal.fire({



            icon: 'success',



            title: 'Iniciativa eliminada',



            text:

              'La iniciativa fue eliminada correctamente del backlog.',



            confirmButtonText: 'Aceptar',



            confirmButtonColor: '#15803d',



            iconColor: '#15803d',



            background: '#ffffff',



            color: '#0f172a',



            customClass: {

              popup: 'rounded-3xl',

              confirmButton:

                'rounded-xl px-6 py-2.5 font-semibold'

            }



          });



        },





        error: (error) => {



          console.error(

            'Error eliminando iniciativa:',

            error

          );





          let mensaje =

            'Ocurrió un error al eliminar la iniciativa. Intenta nuevamente.';





          if (error?.status === 401) {



            mensaje =

              'Tu sesión no está autorizada para realizar esta operación.';



          } else if (error?.status === 403) {



            mensaje =

              'No tienes permisos para eliminar iniciativas.';



          } else if (error?.status === 404) {



            mensaje =

              'La iniciativa ya no existe en el backend.';



          } else if (

            error?.error?.message

          ) {



            mensaje =

              error.error.message;



          }





          Swal.fire({



            icon: 'error',



            title: 'No se pudo eliminar',



            text: mensaje,



            confirmButtonText: 'Entendido',



            confirmButtonColor: '#b91c1c',



            iconColor: '#b91c1c',



            background: '#ffffff',



            color: '#0f172a',



            customClass: {

              popup: 'rounded-3xl',

              confirmButton:

                'rounded-xl px-6 py-2.5 font-semibold'

            }



          });



        }



      });



    });



  }





  // Navegación al expediente: se usa el ID persistido en BD, nunca el consecutivo funcional.
  // Las iniciativas históricas podrían no tener un expediente de demanda.
  abrirExpediente(item: BacklogItem): void {
    if (item.id == null || item.id <= 0) {
      void Swal.fire({
        icon: 'info',
        title: 'Expediente no disponible',
        text: 'Esta iniciativa no tiene un identificador de backend válido.',
        confirmButtonColor: '#116f3a'
      });
      return;
    }
    void this.router.navigate(['/demanda/solicitudes', item.id], {
      queryParams: { origen: 'backlog' }
    });
  }

  // =========================================================

  // SEGURIDAD PARA TEXTO DEL SWEETALERT

  // =========================================================



  private escaparHtml(

    valor: string

  ): string {



    return valor

      .replaceAll('&', '&amp;')

      .replaceAll('<', '&lt;')

      .replaceAll('>', '&gt;')

      .replaceAll('"', '&quot;')

      .replaceAll("'", '&#039;');



  }





  // =========================================================

  // FILTROS

  // =========================================================



  readonly busqueda =

    signal('');





  readonly estadoSeleccionado =

    signal('');





  readonly sprintSeleccionado =

    signal('');





  readonly temaSeleccionado =

    signal('');





    readonly frenteSeleccionado = signal('');



  readonly ingenieroSeleccionado =

    signal(

      this.route.snapshot.queryParamMap

        .get('ingeniero')

        ?.trim() ?? ''

    );





  // =========================================================

  // OPCIONES DE FILTRO

  // =========================================================



  readonly estados =

    computed(() =>

      this.backlogService

        .getEstados()

        .map(

          item =>

            item.nombre

        )

    );





  readonly sprints =

    computed(() =>

      this.backlogService

        .getSprints()

        .map(

          item =>

            item.nombre

        )

    );



    readonly frentes = computed(() => {

  const valores = this.items()

    .map(item => item.frente?.trim())

    .filter((frente): frente is string => !!frente);



  return [...new Set(valores)].sort((a, b) =>

    a.localeCompare(b, 'es', { sensitivity: 'base' })

  );

});





  readonly temas =

    computed(() => {



      const valores =

        this.items()

          .map(

            item =>

              item.tema?.trim()

          )

          .filter(

            (tema): tema is string =>

              !!tema

          );





      return [

        ...new Set(valores)

      ].sort(

        (a, b) =>

          a.localeCompare(

            b,

            'es',

            {

              sensitivity: 'base'

            }

          )

      );



    });





  readonly ingenierosSoluciones =

    computed(() => {



      const valores =

        this.items()

          .map(

            item =>

              item.ingenieroSoluciones

                ?.trim()

          )

          .filter(

            (

              ingeniero

            ): ingeniero is string =>

              !!ingeniero

          );





      return [

        ...new Set(valores)

      ].sort(

        (a, b) =>

          a.localeCompare(

            b,

            'es',

            {

              sensitivity: 'base'

            }

          )

      );



    });





  // =========================================================

  // RESULTADOS FILTRADOS

  // =========================================================



  readonly resultados =

    computed(() => {



      const texto =

        this.busqueda()

          .trim()

          .toLowerCase();





      const estado =

        this.estadoSeleccionado();





      const sprint =

        this.sprintSeleccionado();





      const tema =

        this.temaSeleccionado();

  const frente = this.frenteSeleccionado();



      const ingeniero =

        this.ingenieroSeleccionado();





      return this.items()

        .filter(item => {



          // ---------------------------------------------------

          // BÚSQUEDA GENERAL

          // ---------------------------------------------------

const coincideFrente =

  !frente ||

  item.frente?.trim() === frente;

          const coincideBusqueda =



            !texto ||



            String(item.id ?? "").includes(texto) ||

            `sol-${item.id ?? ""}`.includes(texto) ||

            item.nombreWo?.toLowerCase().includes(texto) ||

            item.wo

              ?.toLowerCase()

              .includes(texto) ||



            item.tema

              ?.toLowerCase()

              .includes(texto) ||



            item.ordenTrabajo

              ?.toLowerCase()

              .includes(texto) ||



            item.resumenNecesidad

              ?.toLowerCase()

              .includes(texto) ||



            item.ingenieroSoluciones

              ?.toLowerCase()

              .includes(texto) ||



            item.frente

              ?.toLowerCase()

              .includes(texto) ||



            item.clasificacion

              ?.toLowerCase()

              .includes(texto);





          // ---------------------------------------------------

          // ESTADO

          // ---------------------------------------------------



         const coincideEstado =

  !estado ||

  this.normalizarEstado(item.estado) ===

  this.normalizarEstado(estado);





          // ---------------------------------------------------

          // SPRINT

          // ---------------------------------------------------



          const coincideSprint =



            !sprint ||



            item.sprint ===

              sprint;





          // ---------------------------------------------------

          // TEMA

          // ---------------------------------------------------



          const coincideTema =



            !tema ||



            item.tema ===

              tema;





          // ---------------------------------------------------

          // INGENIERO DE SOLUCIONES

          // ---------------------------------------------------



          let coincideIngeniero =

            true;





          if (

            ingeniero ===

            '__SIN_ASIGNAR__'

          ) {



            coincideIngeniero =

              !item

                .ingenieroSoluciones

                ?.trim();



          } else if (

            ingeniero

          ) {



            coincideIngeniero =



              item

                .ingenieroSoluciones

                ?.trim() ===

              ingeniero;



          }





          return (



            coincideBusqueda &&

  coincideEstado &&

  coincideSprint &&

  coincideTema &&

  coincideIngeniero &&

  coincideFrente



          );



        });



    });





  // =========================================================

  // EVENTOS DE FILTROS

  // =========================================================



  actualizarBusqueda(

    event: Event

  ): void {



    const input =

      event.target as

        HTMLInputElement;





    this.busqueda.set(

      input.value

    );



  }





  actualizarEstado(

    event: Event

  ): void {



    const select =

      event.target as

        HTMLSelectElement;





    this.estadoSeleccionado.set(

      select.value

    );



  }





  actualizarSprint(

    event: Event

  ): void {



    const select =

      event.target as

        HTMLSelectElement;





    this.sprintSeleccionado.set(

      select.value

    );



  }





  actualizarTema(

    event: Event

  ): void {



    const select =

      event.target as

        HTMLSelectElement;





    this.temaSeleccionado.set(

      select.value

    );



  }





  actualizarIngeniero(

    event: Event

  ): void {



    const select =

      event.target as

        HTMLSelectElement;





    this.ingenieroSeleccionado.set(

      select.value

    );



  }





  limpiarFiltros(): void {



    this.busqueda.set('');



    this.estadoSeleccionado.set('');



    this.sprintSeleccionado.set('');



    this.temaSeleccionado.set('');



    this.ingenieroSeleccionado.set('');

    this.frenteSeleccionado.set('');



  }





  // =========================================================

  // UTILIDADES DE PRESENTACIÓN

  // =========================================================



  limpiarEstado(

    estado: string

  ): string {



    if (!estado) {



      return 'Sin estado';



    }





    return estado.replace(

      /^\d+\.\s*/,

      ''

    );



  }





  actualizarFrente(event: Event): void {

  const select = event.target as HTMLSelectElement;

  this.frenteSeleccionado.set(select.value);

}





  claseEstado(

    estado: string

  ): string {



    const valor =

      estado

        ?.toLowerCase() ??

      '';





    if (

      valor.includes(

        'desplegado'

      )

    ) {



      return `

        bg-brand-green-soft

        text-brand-green

      `;



    }





    if (

      valor.includes(

        'bloqueado'

      )

    ) {



      return `

        bg-brand-red-soft

        text-brand-red

      `;



    }





    if (

      valor.includes(

        'desarrollo'

      )

    ) {



      return `

        bg-amber-50

        text-amber-700

      `;



    }





    if (

      valor.includes(

        'pruebas'

      ) ||

      valor.includes(

        'certificación'

      )

    ) {



      return `

        bg-blue-50

        text-blue-700

      `;



    }





    if (

      valor.includes(

        'requerimiento'

      )

    ) {



      return `

        bg-violet-50

        text-violet-700

      `;



    }





    if (

      valor.includes(

        'diseño'

      )

    ) {



      return `

        bg-cyan-50

        text-cyan-700

      `;



    }





    return `

      bg-slate-100

      text-slate-600

    `;



  }



  private normalizarEstado(

  valor: string | null | undefined

): string {



  return (valor ?? '')

    .trim()

    .normalize('NFD')

    .replace(/[\u0300-\u036f]/g, '')

    .replace(/^\d+\s*\.\s*/, '')

    .replace(/\s+/g, ' ')

    .toLowerCase();

}



}