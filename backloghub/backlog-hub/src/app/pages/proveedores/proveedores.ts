import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Subject, takeUntil } from 'rxjs';
import Swal from 'sweetalert2';
import {
  ProveedoresService, Proveedor, ProveedorRequest, Bolsa, BolsaRequest,
  DetalleBolsa, Tarifa, TarifaRequest, EjecucionRequest, TipoProveedor, TipoTarifa
} from '../../services/proveedores.service';

const alerta = Swal.mixin({
  buttonsStyling: false,
  reverseButtons: true,
  heightAuto: false,
  confirmButtonText: 'Entendido',
  cancelButtonText: 'Cancelar',
  customClass: {
    popup: 'rounded-3xl border border-slate-200 bg-white shadow-2xl',
    title: 'text-xl font-bold text-slate-900',
    htmlContainer: 'text-sm leading-relaxed text-slate-600',
    confirmButton: 'rounded-xl bg-emerald-700 px-6 py-3 text-sm font-semibold text-white hover:bg-emerald-800',
    cancelButton: 'rounded-xl border border-slate-200 bg-white px-6 py-3 text-sm font-semibold text-slate-700 hover:bg-slate-50',
    actions: 'gap-3'
  }
});
const notificacion = Swal.mixin({
  toast: true, position: 'top-end', showConfirmButton: false,
  timer: 2600, timerProgressBar: true,
  customClass: { popup: 'rounded-2xl border border-emerald-100 bg-white shadow-xl', title: 'text-sm font-semibold text-slate-900' }
});

type EstadoFiltro = 'TODOS' | 'ACTIVOS' | 'INACTIVOS';
type Modal = 'proveedor' | 'bolsa' | 'tarifa' | 'ejecucion' | null;

@Component({
  selector: 'app-proveedores',
  standalone: true,
  imports: [FormsModule, DecimalPipe],
  templateUrl: './proveedores.html',
  styleUrl: './proveedores.css'
})
export class Proveedores implements OnInit, OnDestroy {
  private readonly service = inject(ProveedoresService);
  private readonly destroy$ = new Subject<void>();
  private solicitudBolsas = 0;
  private solicitudDetalle = 0;

  readonly proveedores = signal<Proveedor[]>([]);
  readonly bolsas = signal<Bolsa[]>([]);
  readonly proveedorSeleccionado = signal<Proveedor | null>(null);
  readonly bolsaSeleccionada = signal<Bolsa | null>(null);
  readonly detalle = signal<DetalleBolsa | null>(null);
  readonly cargandoProveedores = signal(false);
  readonly cargandoBolsas = signal(false);
  readonly cargandoDetalle = signal(false);
  readonly guardando = signal(false);
  readonly error = signal('');
  readonly busquedaProveedores = signal('');
  readonly busquedaBolsas = signal('');
  readonly filtroEstado = signal<EstadoFiltro>('TODOS');
  readonly modal = signal<Modal>(null);
  readonly editandoId = signal<number | null>(null);

  proveedorForm: ProveedorRequest = this.proveedorVacio();
  bolsaForm: BolsaRequest = this.bolsaVacia();
  tarifaForm: TarifaRequest = this.tarifaVacia();
  ejecucionForm: EjecucionRequest = this.ejecucionVacia();

  readonly proveedoresFiltrados = computed(() => {
    const q = this.normalizar(this.busquedaProveedores());
    const estado = this.filtroEstado();
    return this.proveedores().filter(p =>
      (!q || this.normalizar(`${p.nombre} ${p.nit ?? ''} ${p.tipo}`).includes(q)) &&
      (estado === 'TODOS' || (estado === 'ACTIVOS' ? p.activo : !p.activo))
    );
  });
  readonly bolsasFiltradas = computed(() => {
    const q = this.normalizar(this.busquedaBolsas());
    return this.bolsas().filter(b =>
      !q || this.normalizar(`${b.numeroContrato ?? ''} ${b.servicioNombre ?? ''} ${b.id}`).includes(q)
    );
  });
  readonly proveedoresActivos = computed(() => this.proveedores().filter(p => p.activo).length);
  readonly bolsasActivas = computed(() => this.bolsas().filter(b => b.activa).length);
  readonly resumen = computed(() => this.detalle()?.resumen ?? null);
  readonly tarifas = computed(() => this.detalle()?.tarifas ?? []);
  readonly ejecuciones = computed(() => this.detalle()?.ejecuciones ?? []);

  ngOnInit(): void { this.cargarProveedores(); }
  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  cargarProveedores(): void {
    this.cargandoProveedores.set(true);
    this.error.set('');
    this.service.listarProveedores().pipe(takeUntil(this.destroy$)).subscribe({
      next: items => {
        const ordenados = [...items].sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'));
        this.proveedores.set(ordenados);
        this.cargandoProveedores.set(false);
        const actual = this.proveedorSeleccionado()?.id;
        const seleccionado = ordenados.find(p => p.id === actual) ?? ordenados[0] ?? null;
        if (seleccionado) this.seleccionarProveedor(seleccionado);
        else this.limpiarSeleccion();
      },
      error: err => {
        this.cargandoProveedores.set(false);
        this.mostrarError('No fue posible consultar los proveedores.', err);
      }
    });
  }

  seleccionarProveedor(proveedor: Proveedor): void {
    if (this.guardando()) return;
    this.proveedorSeleccionado.set(proveedor);
    this.bolsaSeleccionada.set(null);
    this.detalle.set(null);
    this.busquedaBolsas.set('');
    this.cargarBolsas(proveedor.id);
  }

  cargarBolsas(proveedorId = this.proveedorSeleccionado()?.id): void {
    if (proveedorId == null) return;
    const solicitud = ++this.solicitudBolsas;
    this.solicitudDetalle++;
    this.cargandoDetalle.set(false);
    this.cargandoBolsas.set(true);
    this.error.set('');
    this.service.listarBolsas(proveedorId).pipe(takeUntil(this.destroy$)).subscribe({
      next: items => {
        if (solicitud !== this.solicitudBolsas) return;
        this.bolsas.set(items);
        this.cargandoBolsas.set(false);
        const anterior = this.bolsaSeleccionada()?.id;
        const seleccionada = items.find(b => b.id === anterior) ?? items[0] ?? null;
        if (seleccionada) this.seleccionarBolsa(seleccionada);
        else { this.bolsaSeleccionada.set(null); this.detalle.set(null); }
      },
      error: err => {
        if (solicitud !== this.solicitudBolsas) return;
        this.cargandoBolsas.set(false);
        this.mostrarError('No fue posible cargar las bolsas del proveedor.', err);
      }
    });
  }

  seleccionarBolsa(bolsa: Bolsa): void {
    this.bolsaSeleccionada.set(bolsa);
    this.detalle.set(null);
    this.cargarDetalle(bolsa.id);
  }

  cargarDetalle(bolsaId = this.bolsaSeleccionada()?.id): void {
    if (bolsaId == null) return;
    const solicitud = ++this.solicitudDetalle;
    this.cargandoDetalle.set(true);
    this.service.obtenerDetalle(bolsaId).pipe(takeUntil(this.destroy$)).subscribe({
      next: detalle => {
        if (solicitud !== this.solicitudDetalle) return;
        this.detalle.set(detalle);
        this.cargandoDetalle.set(false);
      },
      error: err => {
        if (solicitud !== this.solicitudDetalle) return;
        this.cargandoDetalle.set(false);
        this.mostrarError('No fue posible consultar el detalle de la bolsa.', err);
      }
    });
  }

  nuevoProveedor(): void {
    this.proveedorForm = this.proveedorVacio();
    this.editandoId.set(null);
    this.modal.set('proveedor');
  }
  editarProveedor(proveedor: Proveedor): void {
    this.proveedorForm = {
      nombre: proveedor.nombre, nit: proveedor.nit, tipo: proveedor.tipo,
      capacidadSprintReferencia: proveedor.capacidadSprintReferencia, activo: proveedor.activo
    };
    this.editandoId.set(proveedor.id);
    this.modal.set('proveedor');
  }
  async guardarProveedor(): Promise<void> {
    if (this.guardando()) return;
    const request: ProveedorRequest = {
      ...this.proveedorForm,
      nombre: this.proveedorForm.nombre.trim(),
      nit: this.proveedorForm.nit?.trim() || null,
      capacidadSprintReferencia: this.proveedorForm.capacidadSprintReferencia == null ? null : Number(this.proveedorForm.capacidadSprintReferencia)
    };
    if (!request.nombre || !['DESARROLLO', 'CALIDAD'].includes(request.tipo) ||
        (request.capacidadSprintReferencia !== null && (!Number.isFinite(request.capacidadSprintReferencia) || request.capacidadSprintReferencia < 0))) {
      await alerta.fire({ icon: 'warning', title: 'Revisa los datos', text: 'Indica nombre, tipo y una capacidad válida.' });
      return;
    }
    const id = this.editandoId();
    const confirmar = await alerta.fire({ icon: 'question', title: id == null ? '¿Crear proveedor?' : '¿Actualizar proveedor?',
      text: request.nombre, showCancelButton: true, confirmButtonText: 'Confirmar' });
    if (!confirmar.isConfirmed || this.guardando()) return;
    this.guardando.set(true);
    const operacion = id == null ? this.service.crearProveedor(request) : this.service.actualizarProveedor(id, request);
    operacion.pipe(takeUntil(this.destroy$)).subscribe({
      next: () => { this.guardando.set(false); this.cerrarModal(); this.cargarProveedores(); this.exito('Proveedor guardado correctamente'); },
      error: err => { this.guardando.set(false); this.mostrarError('No fue posible guardar el proveedor.', err); }
    });
  }

  async cambiarEstadoProveedor(proveedor: Proveedor): Promise<void> {
    if (this.guardando()) return;
    const activo = !proveedor.activo;
    const confirmar = await alerta.fire({ icon: activo ? 'question' : 'warning',
      title: activo ? '¿Activar proveedor?' : '¿Desactivar proveedor?',
      text: proveedor.nombre, showCancelButton: true, confirmButtonText: activo ? 'Activar' : 'Desactivar' });
    if (!confirmar.isConfirmed || this.guardando()) return;
    this.guardando.set(true);
    this.service.cambiarEstadoProveedor(proveedor.id, activo).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => { this.guardando.set(false); this.cargarProveedores(); this.exito('Estado actualizado'); },
      error: err => { this.guardando.set(false); this.mostrarError('No fue posible cambiar el estado.', err); }
    });
  }

  nuevaBolsa(): void {
    const proveedor = this.proveedorSeleccionado();
    if (!proveedor || !proveedor.activo) return;
    this.bolsaForm = { ...this.bolsaVacia(), proveedorId: proveedor.id };
    this.editandoId.set(null);
    this.modal.set('bolsa');
  }
  editarBolsa(bolsa: Bolsa): void {
    this.bolsaForm = {
      proveedorId: bolsa.proveedorId, servicioCatalogoValorId: bolsa.servicioCatalogoValorId,
      direccionId: bolsa.direccionId, equipoId: bolsa.equipoId, numeroContrato: bolsa.numeroContrato,
      fechaInicio: bolsa.fechaInicio, fechaFin: bolsa.fechaFin,
      horasContratadas: bolsa.horasContratadas, horasEjecutadasIniciales: bolsa.horasEjecutadasIniciales,
      tipoTarifa: bolsa.tipoTarifa, tarifaHora: bolsa.tarifaHora, activa: bolsa.activa
    };
    this.editandoId.set(bolsa.id);
    this.modal.set('bolsa');
  }
  async guardarBolsa(): Promise<void> {
    if (this.guardando()) return;
    const f = this.bolsaForm;
    const request: BolsaRequest = {
      ...f,
      proveedorId: Number(f.proveedorId), servicioCatalogoValorId: Number(f.servicioCatalogoValorId),
      direccionId: Number(f.direccionId), equipoId: f.equipoId == null || String(f.equipoId) === '' ? null : Number(f.equipoId),
      numeroContrato: f.numeroContrato?.trim() || null,
      horasContratadas: Number(f.horasContratadas), horasEjecutadasIniciales: Number(f.horasEjecutadasIniciales),
      tarifaHora: f.tipoTarifa === 'UNICA' ? Number(f.tarifaHora) : null
    };
    if (!request.proveedorId || !request.servicioCatalogoValorId || !request.direccionId ||
        !request.fechaInicio || !request.fechaFin || request.fechaFin < request.fechaInicio ||
        !Number.isFinite(request.horasContratadas) || request.horasContratadas <= 0 ||
        !Number.isFinite(request.horasEjecutadasIniciales) || request.horasEjecutadasIniciales < 0 ||
        request.horasEjecutadasIniciales > request.horasContratadas ||
        (request.tipoTarifa === 'UNICA' && (!Number.isFinite(request.tarifaHora) || (request.tarifaHora ?? 0) <= 0))) {
      await alerta.fire({ icon: 'warning', title: 'Datos de bolsa inválidos',
        text: 'Verifica servicio, dirección, fechas, horas y tarifa.' });
      return;
    }
    const id = this.editandoId();
    const confirmar = await alerta.fire({ icon: 'question', title: id == null ? '¿Crear bolsa?' : '¿Actualizar bolsa?',
      showCancelButton: true, confirmButtonText: 'Confirmar' });
    if (!confirmar.isConfirmed || this.guardando()) return;
    this.guardando.set(true);
    const operacion = id == null ? this.service.crearBolsa(request) : this.service.actualizarBolsa(id, request);
    operacion.pipe(takeUntil(this.destroy$)).subscribe({
      next: () => { this.guardando.set(false); this.cerrarModal(); this.cargarBolsas(); this.exito('Bolsa guardada correctamente'); },
      error: err => { this.guardando.set(false); this.mostrarError('No fue posible guardar la bolsa.', err); }
    });
  }

  async cambiarEstadoBolsa(bolsa: Bolsa): Promise<void> {
    if (this.guardando()) return;
    const activo = !bolsa.activa;
    const confirmar = await alerta.fire({ icon: activo ? 'question' : 'warning',
      title: activo ? '¿Activar bolsa?' : '¿Desactivar bolsa?',
      showCancelButton: true, confirmButtonText: activo ? 'Activar' : 'Desactivar' });
    if (!confirmar.isConfirmed || this.guardando()) return;
    this.guardando.set(true);
    this.service.cambiarEstadoBolsa(bolsa.id, activo).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => { this.guardando.set(false); this.cargarBolsas(); this.exito('Estado de bolsa actualizado'); },
      error: err => { this.guardando.set(false); this.mostrarError('No fue posible cambiar el estado de la bolsa.', err); }
    });
  }

  nuevaTarifa(): void {
    if (this.bolsaSeleccionada()?.tipoTarifa !== 'POR_PERFIL') return;
    this.tarifaForm = this.tarifaVacia();
    this.editandoId.set(null);
    this.modal.set('tarifa');
  }
  editarTarifa(tarifa: Tarifa): void {
    this.tarifaForm = { perfil: tarifa.perfil, tarifaHora: tarifa.tarifaHora, activo: tarifa.activo };
    this.editandoId.set(tarifa.id);
    this.modal.set('tarifa');
  }
  async guardarTarifa(): Promise<void> {
    const bolsa = this.bolsaSeleccionada();
    if (!bolsa || this.guardando()) return;
    const request: TarifaRequest = { ...this.tarifaForm, perfil: this.tarifaForm.perfil.trim(), tarifaHora: Number(this.tarifaForm.tarifaHora) };
    if (!request.perfil || !Number.isFinite(request.tarifaHora) || request.tarifaHora <= 0) {
      await alerta.fire({ icon: 'warning', title: 'Tarifa inválida', text: 'Indica perfil y tarifa mayor que cero.' });
      return;
    }
    const id = this.editandoId();
    const confirmar = await alerta.fire({ icon: 'question', title: '¿Guardar tarifa?', showCancelButton: true, confirmButtonText: 'Guardar' });
    if (!confirmar.isConfirmed || this.guardando()) return;
    this.guardando.set(true);
    const operacion = id == null ? this.service.crearTarifa(bolsa.id, request) : this.service.actualizarTarifa(bolsa.id, id, request);
    operacion.pipe(takeUntil(this.destroy$)).subscribe({
      next: () => { this.guardando.set(false); this.cerrarModal(); this.cargarDetalle(bolsa.id); this.exito('Tarifa guardada'); },
      error: err => { this.guardando.set(false); this.mostrarError('No fue posible guardar la tarifa.', err); }
    });
  }

  nuevaEjecucion(): void {
    const bolsa = this.bolsaSeleccionada();
    if (!bolsa || !bolsa.activa || !this.proveedorSeleccionado()?.activo) return;
    this.ejecucionForm = { ...this.ejecucionVacia(), bolsaId: bolsa.id };
    this.modal.set('ejecucion');
  }
  async guardarEjecucion(): Promise<void> {
    const bolsa = this.bolsaSeleccionada();
    if (!bolsa || this.guardando()) return;
    const f = this.ejecucionForm;
    const request: EjecucionRequest = {
      bolsaId: bolsa.id,
      iniciativaId: Number(f.iniciativaId),
      tarifaPerfilId: bolsa.tipoTarifa === 'POR_PERFIL' ? Number(f.tarifaPerfilId) : null,
      fechaEjecucion: f.fechaEjecucion,
      horasEjecutadas: Number(f.horasEjecutadas),
      observacion: f.observacion?.trim() || null
    };
    if (!Number.isInteger(request.iniciativaId) || request.iniciativaId <= 0 ||
        !request.fechaEjecucion || request.fechaEjecucion < bolsa.fechaInicio || request.fechaEjecucion > bolsa.fechaFin ||
        !Number.isFinite(request.horasEjecutadas) || request.horasEjecutadas <= 0 ||
        (this.resumen() !== null && request.horasEjecutadas > this.resumen()!.horasDisponibles) ||
        (bolsa.tipoTarifa === 'POR_PERFIL' && !this.tarifas().some(t => t.id === request.tarifaPerfilId && t.activo))) {
      await alerta.fire({ icon: 'warning', title: 'Ejecución inválida',
        text: 'Verifica iniciativa, fecha dentro de la vigencia, horas disponibles y tarifa activa.' });
      return;
    }
    const confirmar = await alerta.fire({ icon: 'question', title: '¿Registrar ejecución?',
      text: `${request.horasEjecutadas} horas para la iniciativa ${request.iniciativaId}.`,
      showCancelButton: true, confirmButtonText: 'Registrar horas' });
    if (!confirmar.isConfirmed || this.guardando()) return;
    this.guardando.set(true);
    this.service.registrarEjecucion(bolsa.id, request).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => { this.guardando.set(false); this.cerrarModal(); this.cargarDetalle(bolsa.id); this.exito('Horas registradas correctamente'); },
      error: err => { this.guardando.set(false); this.mostrarError('No fue posible registrar las horas.', err); }
    });
  }

  cerrarModal(): void {
    if (this.guardando()) return;
    this.modal.set(null);
    this.editandoId.set(null);
    this.error.set('');
  }
  limpiarError(): void { this.error.set(''); }

  private limpiarSeleccion(): void {
    ++this.solicitudBolsas;
    ++this.solicitudDetalle;
    this.proveedorSeleccionado.set(null);
    this.bolsaSeleccionada.set(null);
    this.bolsas.set([]);
    this.detalle.set(null);
    this.cargandoBolsas.set(false);
    this.cargandoDetalle.set(false);
  }
  private proveedorVacio(): ProveedorRequest {
    return { nombre: '', nit: null, tipo: 'DESARROLLO', capacidadSprintReferencia: null, activo: true };
  }
  private bolsaVacia(): BolsaRequest {
    return { proveedorId: 0, servicioCatalogoValorId: 0, direccionId: 0, equipoId: null,
      numeroContrato: null, fechaInicio: '', fechaFin: '', horasContratadas: 0,
      horasEjecutadasIniciales: 0, tipoTarifa: 'UNICA', tarifaHora: null, activa: true };
  }
  private tarifaVacia(): TarifaRequest { return { perfil: '', tarifaHora: 0, activo: true }; }
  private ejecucionVacia(): EjecucionRequest {
    return { bolsaId: 0, iniciativaId: 0, tarifaPerfilId: null,
      fechaEjecucion: new Date().toLocaleDateString('en-CA'), horasEjecutadas: 0, observacion: null };
  }
  private normalizar(value: string): string {
    return value.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();
  }
  private exito(texto: string): void { void notificacion.fire({ icon: 'success', title: texto }); }
  private mostrarError(mensaje: string, err: HttpErrorResponse): void {
    console.error('[Proveedores]', err);
    const detalle = typeof err.error === 'string' ? err.error : err.error?.message;
    const texto = err.status === 403 ? 'No tienes permisos para realizar esta operación.' :
      err.status === 409 ? 'La operación entra en conflicto con los datos existentes.' :
      err.status === 400 && typeof detalle === 'string' ? detalle : mensaje;
    this.error.set(texto);
    void alerta.fire({ icon: 'error', title: 'Operación no completada', text: texto });
  }
}
