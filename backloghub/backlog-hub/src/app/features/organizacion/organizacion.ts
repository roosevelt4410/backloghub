import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, HostListener, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin, Observable } from 'rxjs';
import Swal from 'sweetalert2';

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


import {
  OrganizacionService, Direccion, Equipo, Integrante, UsuarioOrganizacion,
  DireccionForm, EquipoForm, IntegranteForm
} from '../../services/organizacion.service';

type TabOrganizacion = 'estructura' | 'personas';
type ModalOrganizacion = 'direccion' | 'equipo' | 'integrante' | null;

@Component({
  selector: 'app-organizacion',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './organizacion.html',
  styleUrl: './organizacion.css'
})
export class Organizacion implements OnInit {
  private readonly api = inject(OrganizacionService);
  private readonly cdr = inject(ChangeDetectorRef);

  tab: TabOrganizacion = 'estructura';
  direcciones: Direccion[] = [];
  equipos: Equipo[] = [];
  integrantes: Integrante[] = [];
  usuarios: UsuarioOrganizacion[] = [];

  cargando = false;
  cargandoIntegrantes = false;
  guardando = false;
  error = '';
  busqueda = '';
  equipoFiltro = 0;
  modal: ModalOrganizacion = null;
  editId?: number;

  direccionForm: DireccionForm = this.nuevaDireccion();
  equipoForm: EquipoForm = this.nuevoEquipo();
  integranteForm: IntegranteForm = this.nuevoIntegrante();

  readonly roles = [
    'Product Owner', 'Líder Funcional', 'Jefe de Soluciones', 'Project Lead',
    'Ing. Requerimientos', 'Ing. Soluciones', 'Arquitecto', 'Líder Técnico',
    'Líder Desarrollo', 'Ing. QA'
  ];

  ngOnInit(): void { this.cargar(); }

  @HostListener('document:keydown.escape')
  onEscape(): void { this.cerrar(); }

  private nuevaDireccion(): DireccionForm {
    return { codigo: '', nombre: '', activo: true };
  }

  private nuevoEquipo(): EquipoForm {
    return { direccionId: 0, codigo: '', nombre: '', activo: true };
  }

  private nuevoIntegrante(): IntegranteForm {
    return { equipoId: 0, usuarioId: 0, rolFuncional: '', dedicacionPorcentaje: 100, activo: true };
  }

  cambiarTab(tab: TabOrganizacion): void {
    this.tab = tab;
    this.busqueda = '';
    this.equipoFiltro = 0;
  }

  cargar(): void {
    this.cargando = true;
    this.cargandoIntegrantes = false;
    this.error = '';
    this.cdr.detectChanges();

    forkJoin({
      direcciones: this.api.direcciones(),
      equipos: this.api.equipos(),
      usuarios: this.api.usuarios()
    }).subscribe({
      next: data => {
        this.direcciones = [...data.direcciones];
        this.equipos = [...data.equipos];
        this.usuarios = [...data.usuarios];
        this.cargando = false;
        this.cdr.detectChanges();
        this.cargarIntegrantes();
      },
      error: (err: unknown) => {
        this.cargando = false;
        this.error = this.mensajeError(err);
        this.cdr.detectChanges();
      }
    });
  }

  cargarIntegrantes(): void {
    if (!this.equipos.length) {
      this.integrantes = [];
      this.cargandoIntegrantes = false;
      this.cdr.detectChanges();
      return;
    }
    this.cargandoIntegrantes = true;
    forkJoin(this.equipos.map(e => this.api.integrantes(e.id))).subscribe({
      next: grupos => {
        this.integrantes = grupos.flat();
        this.cargandoIntegrantes = false;
        this.cdr.detectChanges();
      },
      error: (err: unknown) => {
        this.cargandoIntegrantes = false;
        this.error = this.mensajeError(err);
        this.cdr.detectChanges();
      }
    });
  }

  get integrantesActivos(): number {
    return this.integrantes.filter(i => i.activo).length;
  }

  get usuariosAsignados(): number {
    return new Set(this.integrantes.filter(i => i.activo).map(i => i.usuarioId)).size;
  }

  get direccionesVisibles(): Direccion[] {
    const q = this.busqueda.toLocaleLowerCase().trim();
    return this.direcciones.filter(d => !q ||
      `${d.nombre} ${d.codigo}`.toLocaleLowerCase().includes(q) ||
      this.equipos.some(e => e.direccionId === d.id &&
        `${e.nombre} ${e.codigo}`.toLocaleLowerCase().includes(q)));
  }

  get equiposVisibles(): Equipo[] {
    const q = this.busqueda.toLocaleLowerCase().trim();
    return this.equipos.filter(e => !q ||
      `${e.nombre} ${e.codigo} ${this.nombreDireccion(e.direccionId)}`
        .toLocaleLowerCase().includes(q));
  }

  get personasVisibles(): Integrante[] {
    const q = this.busqueda.toLocaleLowerCase().trim();
    return this.integrantes.filter(i =>
      (!this.equipoFiltro || i.equipoId === this.equipoFiltro) &&
      (!q || `${this.nombreUsuario(i.usuarioId)} ${i.rolFuncional} ${this.nombreEquipo(i.equipoId)}`
        .toLocaleLowerCase().includes(q)));
  }

  equiposDe(direccionId: number): Equipo[] {
    return this.equiposVisibles.filter(e => e.direccionId === direccionId);
  }

  cantidadEquipos(direccionId: number): number {
    return this.equipos.filter(e => e.direccionId === direccionId).length;
  }

  integrantesDe(equipoId: number): Integrante[] {
    return this.integrantes.filter(i => i.equipoId === equipoId && i.activo);
  }

  nombreDireccion(id: number): string {
    return this.direcciones.find(d => d.id === id)?.nombre ?? 'Sin dirección';
  }

  nombreEquipo(id: number): string {
    return this.equipos.find(e => e.id === id)?.nombre ?? 'Sin equipo';
  }

  direccionDeEquipo(equipoId: number): string {
    const equipo = this.equipos.find(e => e.id === equipoId);
    return equipo ? this.nombreDireccion(equipo.direccionId) : 'Sin dirección';
  }

  nombreUsuario(id: number): string {
    const u = this.usuarios.find(usuario => usuario.id === id);
    return u ? `${u.nombreCompleto} (${u.usuarioRed})` : `Usuario #${id}`;
  }

  inicialesUsuario(id: number): string {
    const nombre = this.usuarios.find(u => u.id === id)?.nombreCompleto ?? '';
    return nombre.trim().split(/\s+/).slice(0, 2).map(p => p.charAt(0)).join('').toUpperCase() || 'U';
  }

  abrirDireccion(d?: Direccion): void {
    this.editId = d?.id;
    this.direccionForm = d
      ? { codigo: d.codigo, nombre: d.nombre, activo: d.activo }
      : this.nuevaDireccion();
    this.modal = 'direccion';
  }

  abrirEquipo(e?: Equipo, direccionId?: number): void {
    this.editId = e?.id;
    this.equipoForm = e
      ? { direccionId: e.direccionId, codigo: e.codigo, nombre: e.nombre, activo: e.activo }
      : { ...this.nuevoEquipo(), direccionId: direccionId ?? this.direcciones[0]?.id ?? 0 };
    this.modal = 'equipo';
  }

  abrirIntegrante(i?: Integrante, equipoId?: number): void {
    this.editId = i?.id;
    this.integranteForm = i
      ? {
          equipoId: i.equipoId, usuarioId: i.usuarioId, rolFuncional: i.rolFuncional,
          dedicacionPorcentaje: i.dedicacionPorcentaje, activo: i.activo
        }
      : { ...this.nuevoIntegrante(), equipoId: equipoId ?? this.equipos[0]?.id ?? 0 };
    this.modal = 'integrante';
  }

  cerrar(): void {
    if (!this.guardando) this.modal = null;
  }

  async guardar(): Promise<void> {
    if (!this.modal || this.guardando) return;

    if (this.modal === 'direccion' &&
      (!this.direccionForm.codigo.trim() || !this.direccionForm.nombre.trim())) {
      await this.alertaValidacion('Completa el código y el nombre de la dirección.');
      return;
    }

    if (this.modal === 'equipo' &&
      (!this.equipoForm.direccionId || !this.equipoForm.codigo.trim() || !this.equipoForm.nombre.trim())) {
      await this.alertaValidacion('Selecciona una dirección y completa los datos del equipo.');
      return;
    }

    if (this.modal === 'integrante') {
      if (!this.integranteForm.equipoId || !this.integranteForm.usuarioId || !this.integranteForm.rolFuncional) {
        await this.alertaValidacion('Selecciona equipo, usuario y rol funcional.');
        return;
      }
      const porcentaje = this.integranteForm.dedicacionPorcentaje;
      if (porcentaje == null || !Number.isFinite(Number(porcentaje)) || porcentaje < 0 || porcentaje > 100) {
        await this.alertaValidacion('La dedicación debe estar entre 0 y 100.');
        return;
      }
    }

    const tipo = this.modal === 'direccion' ? 'la dirección'
      : this.modal === 'equipo' ? 'el equipo' : 'la asignación';
    const confirmacion = await alerta.fire({
      icon: 'question',
      title: this.editId == null ? '¿Confirmar creación?' : '¿Guardar modificaciones?',
      text: this.editId == null
        ? `Se registrará ${tipo} en la estructura organizacional.`
        : `Se actualizará ${tipo} en la estructura organizacional.`,
      showCancelButton: true,
      confirmButtonText: this.editId == null ? 'Crear registro' : 'Guardar cambios'
    });
    if (!confirmacion.isConfirmed) return;

    const esCreacion = this.editId == null;
    this.guardando = true;
    let solicitud: Observable<unknown>;
    switch (this.modal) {
      case 'direccion':
        solicitud = this.api.guardarDireccion(this.direccionForm, this.editId);
        break;
      case 'equipo':
        solicitud = this.api.guardarEquipo(this.equipoForm, this.editId);
        break;
      case 'integrante':
        solicitud = this.api.guardarIntegrante(this.integranteForm, this.editId);
        break;
    }

    solicitud.subscribe({
      next: () => {
        this.guardando = false;
        this.modal = null;
        this.cargar();
        void notificacion.fire({
          icon: 'success',
          title: esCreacion ? 'Registro creado' : 'Cambios guardados'
        });
      },
      error: (err: HttpErrorResponse) => {
        this.guardando = false;
        this.cdr.detectChanges();
        void alerta.fire({
          icon: 'error',
          title: 'No se pudo guardar',
          text: this.mensajeError(err)
        });
      }
    });
  }

  private async alertaValidacion(texto: string): Promise<void> {
    await alerta.fire({ icon: 'warning', title: 'Revisa los datos', text: texto });
  }

  private mensajeError(err: unknown): string {
    const e = err as { status?: number; error?: { message?: string; detail?: string } } | null;
    if (e?.status === 409) return e.error?.message || 'Ya existe una asignación con estas características.';
    if (e?.status === 403) return 'No tienes permisos para realizar esta operación.';
    if (e?.status === 401) return 'Tu sesión expiró. Inicia sesión nuevamente.';
    if (e?.status === 400) return e.error?.message || 'Los datos enviados no son válidos.';
    if (e?.status === 500) return 'Se presentó un error interno en el servidor.';
    if (e?.status === 0) return 'No se pudo conectar con el backend.';
    return e?.error?.detail || e?.error?.message || `Error HTTP ${e?.status ?? 'desconocido'}`;
  }
}
