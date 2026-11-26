
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2';

import {
  ResponsablesFrenteService,
  ResponsableFrente,
  ResponsableFrenteRequest
} from '../../services/responsables-frente.service';

@Component({
  selector: 'app-responsables-frente',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: 'responsables-frente.html'
})
export class ResponsablesFrente implements OnInit {

  private readonly api = inject(ResponsablesFrenteService);

  responsables: ResponsableFrente[] = [];

  cargando = false;
  guardando = false;
  error = '';
  busqueda = '';

  modalAbierto = false;
  editId: number | null = null;

  formulario: ResponsableFrenteRequest = this.nuevoFormulario();

  readonly cargos = [
    'Ing. Soluciones',
    'Ingeniero de Requerimientos',
    'Líder Funcional',
    'Arquitecto',
    'Líder Técnico',
    'Ing. QA'
  ];

  ngOnInit(): void {
    this.cargar();
  }

  private nuevoFormulario(): ResponsableFrenteRequest {
    return {
      equipoDestino: '',
      cargoFuncional: 'Ing. Soluciones',
      username: ''
    };
  }

  get responsablesFiltrados(): ResponsableFrente[] {
    const q = this.busqueda.toLowerCase().trim();

    return this.responsables.filter(r =>
      !q ||
      `${r.equipoDestino} ${r.cargoFuncional} ${r.username}`
        .toLowerCase()
        .includes(q)
    );
  }

  get totalActivos(): number {
    return this.responsables.filter(r => r.activo).length;
  }

  get totalIngenieros(): number {
    return this.responsables.filter(r =>
      r.activo &&
      ['ing. soluciones', 'ingeniero de soluciones']
        .includes(r.cargoFuncional.toLowerCase().trim())
    ).length;
  }

  cargar(): void {
    this.cargando = true;
    this.error = '';

    this.api.listar().subscribe({
      next: data => {
        this.responsables = data;
        this.cargando = false;
      },
      error: err => {
        this.cargando = false;
        this.error = this.mensajeError(err);
      }
    });
  }

  nuevo(): void {
    this.editId = null;
    this.formulario = this.nuevoFormulario();
    this.modalAbierto = true;
  }

  editar(r: ResponsableFrente): void {
    this.editId = r.id;
    this.formulario = {
      equipoDestino: r.equipoDestino,
      cargoFuncional: r.cargoFuncional,
      username: r.username
    };
    this.modalAbierto = true;
  }

  cerrar(): void {
    if (!this.guardando) {
      this.modalAbierto = false;
    }
  }

  async guardar(): Promise<void> {
    if (this.guardando) return;

    const request: ResponsableFrenteRequest = {
      equipoDestino: this.formulario.equipoDestino.trim(),
      cargoFuncional: this.formulario.cargoFuncional.trim(),
      username: this.formulario.username.trim()
    };

    if (
      !request.equipoDestino ||
      !request.cargoFuncional ||
      !request.username
    ) {
      await Swal.fire(
        'Campos obligatorios',
        'Completa el frente, el cargo y el usuario corporativo.',
        'warning'
      );
      return;
    }

    const confirmacion = await Swal.fire({
      title: this.editId == null
        ? '¿Registrar responsable?'
        : '¿Actualizar responsable?',
      text: 'Se actualizará la parametrización del frente.',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Sí, guardar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#047857'
    });

    if (!confirmacion.isConfirmed) return;

    this.guardando = true;

    const solicitud = this.editId == null
      ? this.api.crear(request)
      : this.api.actualizar(this.editId, request);

    solicitud.subscribe({
      next: () => {
        this.guardando = false;
        this.modalAbierto = false;
        this.cargar();

        void Swal.fire({
          icon: 'success',
          title: 'Responsable guardado',
          timer: 1600,
          showConfirmButton: false
        });
      },
      error: err => {
        this.guardando = false;

        void Swal.fire({
          icon: 'error',
          title: 'No se pudo guardar',
          text: this.mensajeError(err)
        });
      }
    });
  }

  async cambiarEstado(r: ResponsableFrente): Promise<void> {
    const activar = !r.activo;

    const confirmacion = await Swal.fire({
      title: activar
        ? '¿Activar responsable?'
        : '¿Desactivar responsable?',
      text: `${r.username} - ${r.equipoDestino}`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Confirmar',
      cancelButtonText: 'Cancelar',
      confirmButtonColor: '#047857'
    });

    if (!confirmacion.isConfirmed) return;

    const solicitud = activar
      ? this.api.activar(r.id)
      : this.api.desactivar(r.id);

    solicitud.subscribe({
      next: () => {
        this.cargar();
        void Swal.fire({
          icon: 'success',
          title: 'Estado actualizado',
          timer: 1500,
          showConfirmButton: false
        });
      },
      error: err => {
        void Swal.fire({
          icon: 'error',
          title: 'No se pudo actualizar',
          text: this.mensajeError(err)
        });
      }
    });
  }

  private mensajeError(err: any): string {
    if (err?.status === 403) {
      return 'Solo un administrador puede gestionar responsables.';
    }

    if (err?.status === 409) {
      return err?.error?.detail ||
        err?.error?.message ||
        'Existe un conflicto con la asignación.';
    }

    return err?.error?.detail ||
      err?.error?.message ||
      `Error HTTP ${err?.status ?? 'desconocido'}`;
  }
}
