import { Component, ElementRef, ViewChild, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { BacklogService } from '../../services/backlog.service';
import { BacklogItem } from '../../core/models/backlog-item.model';

interface KanbanColumn {
  estado: string;
  nombre: string;
  items: BacklogItem[];
}

@Component({
  selector: 'app-kanban',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './kanban.html',
  styleUrl: './kanban.css'
})
export class Kanban {
  private readonly backlogService = inject(BacklogService);

  @ViewChild('kanbanScroll')
  private kanbanScroll?: ElementRef<HTMLDivElement>;

  readonly backlog = this.backlogService.items;
  readonly cargando = this.backlogService.cargando;
  readonly error = this.backlogService.error;
  readonly busqueda = signal('');
  readonly limitePorColumna = 8;
  private readonly columnasExpandidas = signal<ReadonlySet<string>>(new Set<string>());

  readonly estados = computed(() => {
    const valores = this.backlog().map(item => item.estado?.trim() || 'Sin estado');
    return [...new Set(valores)].sort((a, b) =>
      this.numeroEstado(a) - this.numeroEstado(b) || a.localeCompare(b, 'es')
    );
  });

  readonly itemsFiltrados = computed(() => {
    const texto = this.normalizarTexto(this.busqueda());
    if (!texto) return this.backlog();
    return this.backlog().filter(item =>
      [item.wo, item.tema, item.ordenTrabajo, item.nombreWo, item.frente,
       item.ingenieroSoluciones, item.numero, item.id,
       item.id != null ? `SOL-${item.id}` : '']
        .some(valor => this.normalizarTexto(valor).includes(texto))
    );
  });

  readonly columnas = computed<KanbanColumn[]>(() =>
    this.estados().map(estado => ({
      estado,
      nombre: this.limpiarEstado(estado),
      items: this.itemsFiltrados().filter(item =>
        (item.estado?.trim() || 'Sin estado') === estado
      )
    }))
  );

  readonly totalVisibles = computed(() => this.itemsFiltrados().length);
  readonly totalBloqueados = computed(() => this.itemsFiltrados().filter(item =>
    this.normalizarTexto(item.estado).includes('bloque')
  ).length);
  readonly hayBusqueda = computed(() => this.busqueda().trim().length > 0);

  actualizarBusqueda(event: Event): void {
    this.busqueda.set((event.target as HTMLInputElement).value);
  }

  limpiarBusqueda(): void { this.busqueda.set(''); }
  limpiarFiltros(): void { this.limpiarBusqueda(); }
  actualizarTablero(): void { this.backlogService.cargar(); }

  columnaExpandida(estado: string): boolean {
    return this.columnasExpandidas().has(estado);
  }

  alternarColumna(estado: string): void {
    this.columnasExpandidas.update(actual => {
      const siguiente = new Set(actual);
      if (siguiente.has(estado)) siguiente.delete(estado);
      else siguiente.add(estado);
      return siguiente;
    });
  }

  itemsColumna(columna: KanbanColumn): BacklogItem[] {
    return this.columnaExpandida(columna.estado)
      ? columna.items
      : columna.items.slice(0, this.limitePorColumna);
  }

  desplazarKanban(direccion: 'izquierda' | 'derecha'): void {
    this.kanbanScroll?.nativeElement.scrollBy({
      left: direccion === 'derecha' ? 350 : -350,
      behavior: 'smooth'
    });
  }

  private normalizarTexto(valor?: string | number | null): string {
    return String(valor ?? '').normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '').trim().toLowerCase();
  }

  private numeroEstado(estado: string): number {
    const match = estado.match(/^\s*(\d+)\s*[.\-_)]/);
    return match ? Number(match[1]) : 999;
  }

  limpiarEstado(estado: string): string {
    return (estado || 'Sin estado').replace(/^\s*\d+\s*[.\-_)]\s*/, '');
  }

  identificador(item: BacklogItem): string {
    if (item.numero != null) return `#${item.numero}`;
    return item.id != null ? `SOL-${item.id}` : 'Sin identificador';
  }

  tituloIniciativa(item: BacklogItem): string {
    return item.ordenTrabajo?.trim() || item.nombreWo?.trim() ||
      item.resumenNecesidad?.trim() || item.tema?.trim() || 'Solicitud sin título';
  }

  colorColumna(index: number): string {
    return ['#116f3a', '#c62828', '#111412'][index % 3];
  }

  iniciales(nombre?: string): string {
    if (!nombre?.trim()) return '--';
    return nombre.trim().split(/\s+/).slice(0, 2)
      .map(palabra => palabra.charAt(0)).join('').toUpperCase();
  }
}
