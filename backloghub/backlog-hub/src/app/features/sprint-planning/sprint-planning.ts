import { Component, computed, inject, signal } from '@angular/core';

import { forkJoin } from 'rxjs';
import Swal from 'sweetalert2';

import { BacklogService } from '../../services/backlog.service';

import { BacklogItem } from '../../core/models/backlog-item.model';

import { Talento, TalentoService } from '../../services/talento.service';

import {

  PlanificacionCicloService, CicloDto, CicloRequest, SprintDto, SprintRequest,

  WoDto, AusenciaDto, ProveedorDto, EstadoPlanificacion

} from '../../services/planificacion-ciclo.service';



@Component({

  selector: 'app-sprint-planning',

  standalone: true,

  templateUrl: './sprint-planning.html',

  styleUrl: './sprint-planning.css'

})

export class SprintPlanning {

  private readonly api = inject(PlanificacionCicloService);

  private readonly backlogService = inject(BacklogService);

  private readonly talentoService = inject(TalentoService);



  readonly backlog = this.backlogService.items;

  readonly ciclos = signal<CicloDto[]>([]);

  readonly sprints = signal<SprintDto[]>([]);

  readonly asignaciones = signal<WoDto[]>([]);

  readonly ausencias = signal<AusenciaDto[]>([]);

  readonly proveedores = signal<ProveedorDto[]>([]);

  readonly talentos = signal<Talento[]>([]);

  readonly cicloId = signal<number | null>(null);

  readonly cargando = signal(false);

  readonly guardando = signal(false);

  readonly error = signal('');

  readonly mensaje = signal('');

  readonly mostrarCiclo = signal(false);

  readonly mostrarSprint = signal(false);

  readonly mostrarAusencia = signal(false);

  readonly mostrarWo = signal(false);

  readonly busqueda = signal('');

  readonly editandoCiclo = signal<number | null>(null);

  readonly editandoSprint = signal<number | null>(null);



  readonly codigo = signal('');

  readonly nombreCiclo = signal('');

  readonly inicioCiclo = signal('');

  readonly finCiclo = signal('');

  readonly reservaCiclo = signal(30);
  readonly horasProductivasDia = signal(6);

  readonly estadoCiclo = signal<EstadoPlanificacion>('PLANEADO');

  readonly observacionCiclo = signal('');



  readonly proveedorId = signal(0);

  readonly nombreSprint = signal('');

  readonly inicioSprint = signal('');

  readonly finSprint = signal('');

  readonly capacidadSprint = signal(0);

  readonly comprometidasSprint = signal(0);

  readonly estadoSprint = signal<EstadoPlanificacion>('PLANEADO');



  readonly iniciativaId = signal(0);

  readonly sprintIdWo = signal<number | null>(null);

  readonly horasWo = signal(0);

  readonly talentoId = signal(0);

  readonly tipoAusencia = signal('Vacaciones');

  readonly inicioAusencia = signal('');

  readonly finAusencia = signal('');

  readonly horasAusencia = signal(8);



  readonly ciclosActivos = computed(() => this.ciclos().filter(c => c.estado === 'ACTIVO').length);
  readonly ciclosPlaneados = computed(() => this.ciclos().filter(c => c.estado === 'PLANEADO').length);
  readonly ciclosCerrados = computed(() => this.ciclos().filter(c => c.estado === 'CERRADO').length);
  readonly cicloActual = computed(() => this.ciclos().find(c => c.id === this.cicloId()) ?? null);

  readonly capacidadTotal = computed(() => this.sprints().reduce((s, x) => s + Number(x.horas_capacidad), 0));

  readonly comprometidasTotal = computed(() => this.sprints().reduce((s, x) => s + Number(x.horas_comprometidas), 0));

  readonly ocupacion = computed(() => this.capacidadTotal() > 0 ? Math.round(this.comprometidasTotal() * 100 / this.capacidadTotal()) : 0);

  readonly candidatos = computed(() => {

    const usados = new Set(this.asignaciones().map(a => a.iniciativa_id));

    const q = this.busqueda().trim().toLowerCase();

    return this.backlog().filter(i => i.id != null && !usados.has(i.id) &&

      (!q || [i.wo, i.nombreWo, i.tema, i.ordenTrabajo, i.id == null ? '' : `SOL-${i.id}`, String(i.numero ?? '')].some(v => String(v ?? '').toLowerCase().includes(q))));

  });

  readonly capacidadInterna = computed(() => {

    const ciclo = this.cicloActual();

    if (!ciclo) return [];

    const bruto = this.diasHabiles(ciclo.fecha_inicio, ciclo.fecha_fin) * Number(ciclo.horas_productivas_dia ?? 6);

    return this.talentos().map(t => {

      const ausencia = this.ausencias().filter(a => a.talento_id === t.id).reduce((n, a) => n + Number(a.horas_ausencia), 0);

      const neto = Math.max(0, bruto - ausencia);

      const reserva = neto * Number(ciclo.porcentaje_reserva) / 100;

      return { talento: t, bruto, ausencia, reserva, disponible: Math.max(0, neto - reserva) };

    });

  });



  constructor() { this.recargar(); this.cargarTalentos(); }



  recargar(): void {

    this.cargando.set(true);

    forkJoin({ ciclos: this.api.listar(), proveedores: this.api.listarProveedores() }).subscribe({

      next: r => { this.ciclos.set(r.ciclos); this.proveedores.set(r.proveedores); this.cargando.set(false); if (this.cicloId() != null) this.cargarDetalle(this.cicloId()!); },

      error: e => this.fallar(e, 'No fue posible cargar ciclos y proveedores.')

    });

  }

  private cargarTalentos(): void {

    this.talentoService.listar().subscribe({ next: r => this.talentos.set(r ?? []), error: () => this.error.set('No fue posible consultar el equipo interno.') });

  }

  private fallar(e: any, mensaje: string): void {

    this.guardando.set(false); this.cargando.set(false);

    this.error.set(e?.error?.detail || e?.error?.message || e?.error?.error || mensaje);
    void Swal.fire({ icon: 'error', title: 'No fue posible completar la operación', text: this.error(), confirmButtonColor: '#116f3a' });

  }

  private exito(mensaje: string): void { this.guardando.set(false); this.error.set(''); this.mensaje.set(mensaje); }

  private detalleActualizado(mensaje: string): void { this.exito(mensaje); const id = this.cicloId(); if (id != null) this.cargarDetalle(id); }

  abrirCiclo(id: number): void { this.cicloId.set(id); this.mensaje.set(''); this.error.set(''); this.cargarDetalle(id); }

  volver(): void { this.cicloId.set(null); this.recargar(); }

  cargarDetalle(id: number): void {

    this.cargando.set(true);

    forkJoin({ sprints: this.api.listarSprints(id), wo: this.api.listarWo(id), ausencias: this.api.listarAusencias(id) }).subscribe({

      next: r => { this.sprints.set(r.sprints); this.asignaciones.set(r.wo); this.ausencias.set(r.ausencias); this.cargando.set(false); },

      error: e => this.fallar(e, 'No fue posible cargar el detalle del ciclo.')

    });

  }

  nuevoCiclo(): void {

    this.editandoCiclo.set(null); this.codigo.set(''); this.nombreCiclo.set(''); this.inicioCiclo.set('');

    this.finCiclo.set(''); this.reservaCiclo.set(30); this.horasProductivasDia.set(6); this.estadoCiclo.set('PLANEADO');

    this.observacionCiclo.set(''); this.mostrarCiclo.set(true);

  }

  editarCiclo(c: CicloDto): void {

    this.editandoCiclo.set(c.id); this.codigo.set(c.codigo); this.nombreCiclo.set(c.nombre);

    this.inicioCiclo.set(c.fecha_inicio); this.finCiclo.set(c.fecha_fin);

    this.reservaCiclo.set(Number(c.porcentaje_reserva)); this.horasProductivasDia.set(Number(c.horas_productivas_dia ?? 6)); this.estadoCiclo.set(c.estado);

    this.observacionCiclo.set(c.observacion ?? ''); this.mostrarCiclo.set(true);

  }

  guardarCiclo(): void {

    if (!this.codigo().trim() || !this.nombreCiclo().trim() || !this.inicioCiclo() || !this.finCiclo() ||

      this.inicioCiclo() > this.finCiclo() || this.reservaCiclo() < 0 || this.reservaCiclo() > 100 ||
      !Number.isFinite(this.horasProductivasDia()) || this.horasProductivasDia() <= 0 || this.horasProductivasDia() > 24) {

      this.error.set('Revisa código, nombre, fechas y porcentaje de reserva.'); void Swal.fire({icon:'warning', title:'Revisa el formulario', text:this.error(), confirmButtonColor:'#116f3a'}); return;

    }

    const r: CicloRequest = { codigo: this.codigo().trim(), nombre: this.nombreCiclo().trim(),

      fechaInicio: this.inicioCiclo(), fechaFin: this.finCiclo(), porcentajeReserva: this.reservaCiclo(),
      horasProductivasDia: this.horasProductivasDia(),

      estado: this.estadoCiclo(), observacion: this.observacionCiclo() || null, creadoPor: null };

    this.guardando.set(true);

    const id = this.editandoCiclo();

    const peticion = id == null ? this.api.crear(r) : this.api.actualizar(id, r);

    peticion.subscribe({ next: c => { this.exito('Ciclo guardado en PostgreSQL.'); this.mostrarCiclo.set(false); this.cicloId.set(c.id); this.recargar(); },

      error: e => this.fallar(e, 'No fue posible guardar el ciclo.') });

  }

  cambiarEstado(estado: EstadoPlanificacion): void {

    const c = this.cicloActual(); if (!c) return;

    this.api.actualizar(c.id, { codigo: c.codigo, nombre: c.nombre, fechaInicio: c.fecha_inicio,

      fechaFin: c.fecha_fin, porcentajeReserva: Number(c.porcentaje_reserva),
      horasProductivasDia: Number(c.horas_productivas_dia ?? 6), estado,

      observacion: c.observacion, creadoPor: c.creado_por }).subscribe({

      next: actualizado => { this.ciclos.update(v => v.map(x => x.id === c.id ? actualizado : x)); this.exito('Estado actualizado.'); },

      error: e => this.fallar(e, 'No fue posible actualizar el estado.')

    });

  }

  nuevoSprint(): void {

    const c = this.cicloActual(); if (!c) return;

    this.editandoSprint.set(null); this.proveedorId.set(0); this.nombreSprint.set('');

    this.inicioSprint.set(c.fecha_inicio); this.finSprint.set(c.fecha_fin);

    this.capacidadSprint.set(0); this.comprometidasSprint.set(0); this.estadoSprint.set('PLANEADO');

    this.mostrarSprint.set(true);

  }

  editarSprint(s: SprintDto): void {

    this.editandoSprint.set(s.id); this.proveedorId.set(s.proveedor_id); this.nombreSprint.set(s.nombre);

    this.inicioSprint.set(s.fecha_inicio); this.finSprint.set(s.fecha_fin);

    this.capacidadSprint.set(Number(s.horas_capacidad)); this.comprometidasSprint.set(Number(s.horas_comprometidas));

    this.estadoSprint.set(s.estado); this.mostrarSprint.set(true);

  }

  guardarSprint(): void {

    const id = this.cicloId(); const c = this.cicloActual(); if (id == null || !c) return;

    if (!this.proveedorId() || !this.nombreSprint().trim() || this.inicioSprint() < c.fecha_inicio ||

      this.finSprint() > c.fecha_fin || this.inicioSprint() > this.finSprint() || this.capacidadSprint() < 0 || this.comprometidasSprint() < 0) {

      this.error.set('Revisa proveedor, nombre, fechas dentro del ciclo y horas.'); void Swal.fire({icon:'warning', title:'Datos incompletos', text:this.error(), confirmButtonColor:'#116f3a'}); return;

    }

    const r: SprintRequest = { proveedorId: this.proveedorId(), bolsaId: null, nombre: this.nombreSprint().trim(),

      fechaInicio: this.inicioSprint(), fechaFin: this.finSprint(), horasCapacidad: this.capacidadSprint(),

      horasComprometidas: this.comprometidasSprint(), estado: this.estadoSprint() };

    this.guardando.set(true);

    const editId = this.editandoSprint();

    const peticion = editId == null ? this.api.crearSprint(id, r) : this.api.actualizarSprint(id, editId, r);

    peticion.subscribe({ next: () => { this.mostrarSprint.set(false); this.detalleActualizado('Sprint guardado en PostgreSQL.'); },

      error: e => this.fallar(e, 'No fue posible guardar el sprint.') });

  }

  eliminarSprint(id: number): void {

    const ciclo = this.cicloId(); if (ciclo == null) return;
    void this.confirmar('¿Eliminar este sprint?', 'Las iniciativas vinculadas podrían quedar sin sprint.').then(ok => { if (ok) this.ejecutarEliminarSprint(ciclo, id); });
  }

  private async confirmar(titulo: string, descripcion: string): Promise<boolean> {
    const resultado = await Swal.fire({
      icon: 'warning',
      title: titulo,
      text: descripcion,
      showCancelButton: true,
      confirmButtonText: 'Sí, continuar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#116f3a',
      cancelButtonColor: '#64748b',
      reverseButtons: true
    });
    return resultado.isConfirmed;
  }

  private ejecutarEliminarSprint(ciclo: number, id: number): void {

    this.api.eliminarSprint(ciclo, id).subscribe({ next: () => this.detalleActualizado('Sprint eliminado.'), error: e => this.fallar(e, 'No fue posible eliminar el sprint.') });

  }

  asignarWo(item: BacklogItem): void {

    const ciclo = this.cicloId(); if (ciclo == null || item.id == null) return;

    this.guardando.set(true);

    this.api.asignarWo(ciclo, { iniciativaId: item.id, sprintId: this.sprintIdWo(),

      horasEstimadas: Math.max(0, Number(this.horasWo()) || Number(item.tiempoEstimado) || 0), observacion: null }).subscribe({

      next: () => this.detalleActualizado('Iniciativa asignada al ciclo.'), error: e => this.fallar(e, 'No fue posible asignar la iniciativa.')

    });

  }

  quitarWo(id: number): void {

    const ciclo = this.cicloId(); if (ciclo == null) return;
    void this.confirmar('¿Retirar esta iniciativa?', 'Se quitará del ciclo seleccionado.').then(ok => { if (ok) this.ejecutarQuitarWo(ciclo, id); });
  }

  private ejecutarQuitarWo(ciclo: number, id: number): void {

    this.api.quitarWo(ciclo, id).subscribe({ next: () => this.detalleActualizado('Iniciativa retirada.'), error: e => this.fallar(e, 'No fue posible retirar la iniciativa.') });

  }

  guardarAusencia(): void {

    const c = this.cicloActual(); if (!c || !this.talentoId() || !this.tipoAusencia().trim() ||

      this.inicioAusencia() < c.fecha_inicio || this.finAusencia() > c.fecha_fin ||

      this.inicioAusencia() > this.finAusencia() || this.horasAusencia() < 0) {

      this.error.set('Revisa talento, fechas dentro del ciclo y horas de ausencia.'); void Swal.fire({icon:'warning', title:'Datos incompletos', text:this.error(), confirmButtonColor:'#116f3a'}); return;

    }

    this.guardando.set(true);

    this.api.crearAusencia(c.id, { talentoId: this.talentoId(), tipo: this.tipoAusencia(),

      fechaInicio: this.inicioAusencia(), fechaFin: this.finAusencia(), horasAusencia: this.horasAusencia(), observacion: null }).subscribe({

      next: () => { this.mostrarAusencia.set(false); this.detalleActualizado('Ausencia registrada.'); },

      error: e => this.fallar(e, 'No fue posible registrar la ausencia.')

    });

  }

  quitarAusencia(id: number): void {

    const ciclo = this.cicloId(); if (ciclo == null) return;
    void this.confirmar('¿Eliminar esta ausencia?', 'La capacidad del equipo se recalculará.').then(ok => { if (ok) this.ejecutarQuitarAusencia(ciclo, id); });
  }

  private ejecutarQuitarAusencia(ciclo: number, id: number): void {

    this.api.eliminarAusencia(ciclo, id).subscribe({ next: () => this.detalleActualizado('Ausencia eliminada.'), error: e => this.fallar(e, 'No fue posible eliminar la ausencia.') });

  }

  itemWo(id: number): BacklogItem | undefined { return this.backlog().find(x => x.id === id); }

  nombreSprintPorId(id: number | null): string { return id == null ? 'Sin sprint' : (this.sprints().find(s => s.id === id)?.nombre ?? `Sprint ${id}`); }

  nombreProveedor(id: number): string { return this.proveedores().find(x => x.id === id)?.nombre ?? `Proveedor ${id}`; }

  nombreTalento(id: number): string { return this.talentos().find(x => x.id === id)?.nombre ?? `Talento ${id}`; }

  usoSprint(s: SprintDto): number { return Number(s.horas_capacidad) > 0 ? Math.round(Number(s.horas_comprometidas) * 100 / Number(s.horas_capacidad)) : 0; }

  diasHabiles(desde: string, hasta: string): number {

    if (!desde || !hasta || desde > hasta) return 0;

    const inicio = new Date(`${desde}T12:00:00`), fin = new Date(`${hasta}T12:00:00`);

    let total = 0;

    for (const fecha = new Date(inicio); fecha <= fin; fecha.setDate(fecha.getDate() + 1)) {

      if (fecha.getDay() !== 0 && fecha.getDay() !== 6) total++;

    }

    return total;

  }

}
