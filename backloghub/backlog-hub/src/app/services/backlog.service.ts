import { HttpClient } from '@angular/common/http';

import { Injectable, inject, signal } from '@angular/core';

import { Observable, tap } from 'rxjs';

import { BacklogItem } from '../core/models/backlog-item.model';

import { environment } from '../../environments/environment';

@Injectable({

  providedIn: 'root'

})

export class BacklogService {

  // =========================================================

  // DEPENDENCIAS

  // =========================================================

  private readonly http =

    inject(HttpClient);

  private readonly apiUrl =

    `${environment.apiUrl}/iniciativas`;

  // =========================================================

  // ESTADO CENTRAL

  // =========================================================

  private readonly _items =

    signal<BacklogItem[]>([]);

  readonly items =

    this._items.asReadonly();

  // =========================================================

  // ESTADO DE CARGA

  // =========================================================

  private readonly _cargando =

    signal<boolean>(false);

  readonly cargando =

    this._cargando.asReadonly();

  private readonly _error =

    signal<string | null>(null);

  readonly error =

    this._error.asReadonly();

  // =========================================================

  // CONSTRUCTOR

  // =========================================================

  constructor() {

    this.cargar();

  }

  // =========================================================

  // CARGAR BACKLOG DESDE SPRING BOOT

  // =========================================================

  cargar(): void {

    this._cargando.set(true);

    this._error.set(null);

    this.http

      .get<BacklogItem[]>(

        this.apiUrl

      )

      .subscribe({

        next: (items) => {

          this._items.set(items);

          this._cargando.set(false);

          console.log(

            'Backlog cargado desde backend:',

            items.length

          );

        },

        error: (error) => {

          console.error(

            'Error cargando backlog:',

            error

          );

          this._error.set(

            'No fue posible cargar el backlog.'

          );

          this._cargando.set(false);

        }

      });

  }

  // =========================================================

  // CONSULTAS

  // =========================================================

  getAll(): BacklogItem[] {

    return this._items();

  }

  getTotal(): number {

    return this._items().length;

  }

  findByNumero(numero: number): BacklogItem | undefined {
    return this._items().find(item => item.numero != null && item.numero === numero);
  }

  findById(id: number): BacklogItem | undefined {
    return this._items().find(item => item.id === id);
  }

  getSiguienteNumero(): number {
    const numeros = this._items()
      .map(item => item.numero)
      .filter((numero): numero is number => typeof numero === 'number' && Number.isFinite(numero));
    return numeros.length ? Math.max(...numeros) + 1 : 1;
  }

  crear(

    item: BacklogItem

  ): Observable<BacklogItem> {

    const nuevo: BacklogItem = { ...item };

    // Estos campos los genera el backend.

    delete nuevo.id;

    delete nuevo.createdAt;

    delete nuevo.updatedAt;

    return this.http

      .post<BacklogItem>(

        this.apiUrl,

        nuevo

      )

      .pipe(

        tap(creado => {

          this._items.update(

            items => [

              creado,

              ...items

            ]

          );

          console.log(

            'Iniciativa persistida en backend:',

            creado

          );

        })

      );

  }

  // =========================================================

  // ACTUALIZAR

  // =========================================================

  // Operaciones nuevas: siempre por ID persistido, incluso sin numero ni WO.
  actualizarPorId(id: number, cambios: Partial<BacklogItem>): Observable<BacklogItem> | undefined {
    const actual = this.findById(id);
    if (!actual) return undefined;
    const actualizado: BacklogItem = { ...actual, ...cambios, id: actual.id, numero: actual.numero };
    return this.http.put<BacklogItem>(`${this.apiUrl}/${id}`, actualizado).pipe(
      tap(guardado => this._items.update(items => items.map(item => item.id === id ? guardado : item)))
    );
  }

  // Compatibilidad con pantallas históricas que todavía usan numero.
  actualizar(numero: number, cambios: Partial<BacklogItem>): Observable<BacklogItem> | undefined {
    const item = this.findByNumero(numero);
    return item?.id != null ? this.actualizarPorId(item.id, cambios) : undefined;
  }

  eliminarPorId(id: number): Observable<void> | undefined {
    if (!this.findById(id)) return undefined;
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => this._items.update(items => items.filter(item => item.id !== id)))
    );
  }

  // Compatibilidad: no permite usar un numero nulo para eliminar.
  eliminar(numero: number): Observable<void> | undefined {
    const item = this.findByNumero(numero);
    return item?.id != null ? this.eliminarPorId(item.id) : undefined;
  }

  agregarSeguimiento(

    numero: number,

    observacion: string,

    estado: string

  ): Observable<BacklogItem> | undefined {

    const item =

      this.findByNumero(numero);

    if (!item) {

      return undefined;

    }

    const texto =

      observacion.trim();

    if (!texto) {

      return undefined;

    }

    const ahora =

      new Date();

    const fecha =

      ahora.toLocaleDateString(

        'es-CO',

        {

          day: '2-digit',

          month: '2-digit',

          year: 'numeric'

        }

      );

    const hora =

      ahora.toLocaleTimeString(

        'es-CO',

        {

          hour: '2-digit',

          minute: '2-digit'

        }

      );

    const nuevoSeguimiento =

      `[${fecha} ${hora}] ${texto}`;

    const observacionesActualizadas =

      item.observaciones?.trim()

        ? `${nuevoSeguimiento}\n\n${item.observaciones}`

        : nuevoSeguimiento;

    return this.actualizar(

      numero,

      {

        estado:

          estado ||

          item.estado,

        observaciones:

          observacionesActualizadas

      }

    );

  }

  // =========================================================

  // FILTRO POR ESTADO

  // =========================================================

  agregarSeguimientoPorId(id: number, observacion: string, estado: string): Observable<BacklogItem> | undefined {
    const item = this.findById(id);
    if (!item || !observacion.trim()) return undefined;
    const ahora = new Date();
    const fecha = ahora.toLocaleString('es-CO');
    const nuevo = `[${fecha}] ${observacion.trim()}`;
    const observaciones = item.observaciones?.trim()
      ? `${nuevo}\n\n${item.observaciones}` : nuevo;
    return this.actualizarPorId(id, { estado: estado || item.estado, observaciones });
  }

  getByEstado(

    estado: string

  ): BacklogItem[] {

    return this._items().filter(

      item =>

        item.estado

          ?.trim()

          .toLowerCase() ===

        estado

          .trim()

          .toLowerCase()

    );

  }

  // =========================================================

  // FILTRO POR SPRINT

  // =========================================================

  getBySprint(

    sprint: string

  ): BacklogItem[] {

    return this._items().filter(

      item =>

        item.sprint

          ?.trim()

          .toLowerCase() ===

        sprint

          .trim()

          .toLowerCase()

    );

  }

  // =========================================================

  // FILTRO POR FRENTE

  // =========================================================

  getByFrente(

    frente: string

  ): BacklogItem[] {

    return this._items().filter(

      item =>

        item.frente

          ?.trim()

          .toLowerCase() ===

        frente

          .trim()

          .toLowerCase()

    );

  }

private obtenerEstadoVisual(

  estado?: string | null

): {

  nombre: string;

  orden: number;

} {

  const original =

    estado?.trim() || 'Sin estado';

  /*

   * Conservamos el estado original que viene

   * del Excel/BD y únicamente limpiamos el

   * prefijo numérico para presentación.

   *

   * Ejemplos:

   *

   * 0.Sin iniciar      -> Sin iniciar

   * 2.Requerimiento    -> Requerimiento

   * 3.Diseño técnico   -> Diseño técnico

   * 9.Entrega          -> Entrega

   */

  const match = original.match(

    /^\s*(\d+)\s*[\.\\-\_\\)]\s*(.+)$/

  );

  if (match) {

    return {

      orden: Number(match[1]),

      nombre: match[2].trim()

    };

  }

  return {

    nombre: original,

    orden: 999

  };

}

  // =========================================================

  // ESTADOS

  // =========================================================

  getEstados(): {

  nombre: string;

  cantidad: number;

  porcentaje: number;

}[] {

  const agrupados = new Map<

    string,

    {

      nombre: string;

      cantidad: number;

      orden: number;

    }

  >();

  for (const item of this._items()) {

    const estado = this.obtenerEstadoVisual(

      item.estado

    );

    const clave = this.normalizarTexto(

      estado.nombre

    );

    const actual = agrupados.get(clave);

    if (actual) {

      actual.cantidad++;

    } else {

      agrupados.set(

        clave,

        {

          nombre: estado.nombre,

          cantidad: 1,

          orden: estado.orden

        }

      );

    }

  }

  const total = this._items().length;

  return Array

    .from(agrupados.values())

    .map(item => ({

      nombre: item.nombre,

      cantidad: item.cantidad,

      porcentaje:

        total > 0

          ? Math.round(

              (item.cantidad / total) * 100

            )

          : 0,

      orden: item.orden

    }))

    .sort(

      (a, b) =>

        a.orden - b.orden

    );

}

  // =========================================================

  // SPRINTS

  // =========================================================

  getSprints(): {

    nombre: string;

    cantidad: number;

  }[] {

    const agrupados =

      new Map<string, number>();

    for (

      const item of this._items()

    ) {

      const sprint =

        item.sprint?.trim() ||

        'Sin sprint';

      agrupados.set(

        sprint,

        (

          agrupados.get(sprint) ??

          0

        ) + 1

      );

    }

    return Array

      .from(

        agrupados.entries()

      )

      .map(

        ([nombre, cantidad]) => ({

          nombre,

          cantidad

        })

      )

      .sort(

        (a, b) =>

          b.cantidad -

          a.cantidad

      );

  }

  // =========================================================

  // FRENTES

  // =========================================================

  getFrentes(): {

    nombre: string;

    cantidad: number;

  }[] {

    const agrupados =

      new Map<string, number>();

    for (

      const item of this._items()

    ) {

      const frente =

        item.frente?.trim() ||

        'Sin frente';

      agrupados.set(

        frente,

        (

          agrupados.get(frente) ??

          0

        ) + 1

      );

    }

    return Array

      .from(

        agrupados.entries()

      )

      .map(

        ([nombre, cantidad]) => ({

          nombre,

          cantidad

        })

      )

      .sort(

        (a, b) =>

          b.cantidad -

          a.cantidad

      );

  }

  // =========================================================

  // TOTAL INICIATIVAS

  // =========================================================

  getTotalIniciativas(): number {

    return this._items().length;

  }

  // =========================================================

  // ÉPICAS

  // =========================================================

  getEpicas(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.epicaPadre,

      'Sin épica'

    );

  }

  // =========================================================

  // ÁREAS SOLICITANTES

  // =========================================================

  getAreasSolicitantes(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.areaSolicitante,

      'Sin área solicitante'

    );

  }

  // =========================================================

  // INGENIEROS DE SOLUCIONES

  // =========================================================

  getIngenierosSoluciones(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.ingenieroSoluciones,

      'Sin asignar'

    );

  }

  // =========================================================

  // PROJECT LEADS

  // =========================================================

  getProjectLeads(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.projectLead,

      'Sin Project Lead'

    );

  }

  // =========================================================

  // PROCESOS

  // =========================================================

  getProcesos(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.proceso,

      'Sin proceso'

    );

  }

  // =========================================================

  // APLICATIVOS

  // =========================================================

  getAplicativos(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.aplicativo,

      'Sin aplicativo'

    );

  }

  // =========================================================

  // ALIADOS DE DESARROLLO

  // =========================================================

  getAliadosDesarrollo(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.aliadoDesarrollo,

      'Sin aliado de desarrollo'

    );

  }

  // =========================================================

  // ALIADOS DE CALIDAD

  // =========================================================

  getAliadosCalidad(): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    return this.agruparPor(

      item => item.aliadoCalidad,

      'Sin aliado de calidad'

    );

  }

  // =========================================================

  // PRIORIDADES

  // =========================================================

  getPrioridades(): {

    prioridad: number | null;

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    const agrupados =

      new Map<string, number>();

    for (const item of this._items()) {

      const prioridad =

        item.prioridadBacklog ??

        item.prioridadNegocio ??

        null;

      const clave =

        prioridad === null

          ? 'Sin prioridad'

          : `Prioridad ${prioridad}`;

      agrupados.set(

        clave,

        (agrupados.get(clave) ?? 0) + 1

      );

    }

    const total =

      this._items().length;

    return Array

      .from(agrupados.entries())

      .map(([nombre, cantidad]) => {

        const match =

          nombre.match(/\d+/);

        return {

          prioridad:

            match

              ? Number(match[0])

              : null,

          nombre,

          cantidad,

          porcentaje:

            total

              ? Math.round(

                  (cantidad / total) * 100

                )

              : 0

        };

      })

      .sort((a, b) => {

        if (

          a.prioridad === null &&

          b.prioridad === null

        ) {

          return 0;

        }

        if (a.prioridad === null) {

          return 1;

        }

        if (b.prioridad === null) {

          return -1;

        }

        return (

          a.prioridad -

          b.prioridad

        );

      });

  }

  // =========================================================

  // PRIORIDAD 1

  // =========================================================

  getPrioridadUno(): number {

    return this._items()

      .filter(item =>

        (

          item.prioridadBacklog ??

          item.prioridadNegocio

        ) === 1

      )

      .length;

  }

  // =========================================================

  // BLOQUEADAS

  // =========================================================

  getBloqueadas(): number {

    return this._items()

      .filter(item =>

        this.contieneEstado(

          item.estado,

          'bloque'

        )

      )

      .length;

  }

  // =========================================================

  // SIN INICIAR

  // =========================================================

  getSinIniciar(): number {

    return this._items()

      .filter(item => {

        const estado =

          this.normalizarTexto(

            item.estado

          );

        return (

          estado.includes('sin iniciar') ||

          estado.includes('por iniciar')

        );

      })

      .length;

  }

  // =========================================================

  // EN ENTREGA

  // =========================================================

  getEnEntrega(): number {

    return this._items()

      .filter(item =>

        this.contieneEstado(

          item.estado,

          'entrega'

        )

      )

      .length;

  }

  // =========================================================

  // SIN INGENIERO DE SOLUCIONES

  // =========================================================

  getSinIngenieroSoluciones(): number {

    return this._items()

      .filter(item =>

        !item.ingenieroSoluciones?.trim()

      )

      .length;

  }

  // =========================================================

  // SIN PRIORIDAD

  // =========================================================

  getSinPrioridad(): number {

    return this._items()

      .filter(item =>

        (

          item.prioridadBacklog ??

          item.prioridadNegocio

        ) == null

      )

      .length;

  }

  // =========================================================

  // SIN ESTIMACIÓN

  // =========================================================

  getSinEstimacion(): number {

    return this._items()

      .filter(item =>

        item.tiempoEstimado == null

      )

      .length;

  }

  // =========================================================

  // AGRUPADOR GENÉRICO

  // =========================================================

  private agruparPor(

    selector: (item: BacklogItem) =>

      string | null | undefined,

    valorVacio: string

  ): {

    nombre: string;

    cantidad: number;

    porcentaje: number;

  }[] {

    const agrupados =

      new Map<

        string,

        {

          nombre: string;

          cantidad: number;

        }

      >();

    for (const item of this._items()) {

      const valorOriginal =

        selector(item)?.trim();

      const nombre =

        valorOriginal ||

        valorVacio;

      const clave =

        this.normalizarTexto(nombre);

      const actual =

        agrupados.get(clave);

      if (actual) {

        actual.cantidad++;

      } else {

        agrupados.set(

          clave,

          {

            nombre,

            cantidad: 1

          }

        );

      }

    }

    const total =

      this._items().length;

    return Array

      .from(

        agrupados.values()

      )

      .map(item => ({

        nombre:

          item.nombre,

        cantidad:

          item.cantidad,

        porcentaje:

          total

            ? Math.round(

                (

                  item.cantidad /

                  total

                ) * 100

              )

            : 0

      }))

      .sort(

        (a, b) =>

          b.cantidad -

          a.cantidad

      );

  }

  // =========================================================

  // NORMALIZAR TEXTO

  // =========================================================

  private normalizarTexto(

    valor?: string | null

  ): string {

    return (

      valor ?? ''

    )

      .trim()

      .toLowerCase()

      .normalize('NFD')

      .replace(

        /[\u0300-\u036f]/g,

        ''

      )

      .replace(

        /\s+/g,

        ' '

      );

  }

  // =========================================================

  // BUSCAR TEXTO EN ESTADO

  // =========================================================

  private contieneEstado(

    estado: string | null | undefined,

    texto: string

  ): boolean {

    return this

      .normalizarTexto(estado)

      .includes(

        this.normalizarTexto(texto)

      );

  }

  // =========================================================

  // TIEMPO ESTIMADO

  // =========================================================

  getTotalTiempoEstimado(): number {

    return this._items().reduce(

      (total, item) =>

        total +

        (

          item.tiempoEstimado ??

          0

        ),

      0

    );

  }

  // =========================================================

  // ÚLTIMAS INICIATIVAS

  // =========================================================

  getUltimasIniciativas(

    limite = 6

  ): BacklogItem[] {

    return [

      ...this._items()

    ]

      .sort(

        (a, b) =>

          (b.id ?? 0) -

          (a.id ?? 0)

      )

      .slice(

        0,

        limite

      );

  }

}