import { CommonModule } from '@angular/common';
import { AfterViewInit, Component, ElementRef, EventEmitter, OnDestroy, Output, Renderer2, inject, signal } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CAMPOS_FORMULARIO_DEMANDA, CampoFormularioDemanda } from './demanda-formularios.config';

type DemoEstado = 'PENDIENTE' | 'COMPLETADA' | 'APROBADA' | 'DEVUELTA';
type DemoTab = 'actividades' | 'ficha' | 'aprobaciones' | 'documentos' | 'costos' | 'historial';
interface DemoActividad { codigo: string; nombre: string; fase: number; tipo: 'APROBACION' | 'REGISTRO_AVANCE'; rol: string; ans: number | null; horas: number; }
interface DemoEvento { fecha: string; codigo: string; accion: string; observacion: string; }
interface DemoDocumento { nombre: string; actividad: string; nota: string; }

// Escenarios demostrativos, no representan el catálogo completo del backend.
const ACTIVIDADES_DEMO: DemoActividad[] = [
  { codigo:'1.1', nombre:'Documentar necesidad', fase:1, tipo:'REGISTRO_AVANCE', rol:'Negocio', ans:null, horas:0.5 },
  { codigo:'1.2', nombre:'Evaluar necesidades', fase:1, tipo:'APROBACION', rol:'Líder Funcional', ans:2, horas:1 },
  { codigo:'1.3', nombre:'Realizar análisis inicial', fase:1, tipo:'REGISTRO_AVANCE', rol:'Líder Funcional', ans:3, horas:2 },
  { codigo:'1.4', nombre:'Priorizar necesidad', fase:1, tipo:'REGISTRO_AVANCE', rol:'Gestor de demanda', ans:2, horas:1 },
  { codigo:'2.1', nombre:'Levantar requerimientos', fase:2, tipo:'REGISTRO_AVANCE', rol:'Analista funcional', ans:5, horas:8 },
  { codigo:'2.3', nombre:'Definir alcance funcional', fase:2, tipo:'REGISTRO_AVANCE', rol:'Analista funcional', ans:3, horas:4 },
  { codigo:'2.4', nombre:'Validar impacto contable', fase:2, tipo:'REGISTRO_AVANCE', rol:'Experto contable', ans:2, horas:2 },
  { codigo:'2.5', nombre:'Aprobar historia funcional', fase:2, tipo:'APROBACION', rol:'Líder Funcional', ans:2, horas:1 },
  { codigo:'3.1', nombre:'Elaborar diseño de solución', fase:3, tipo:'REGISTRO_AVANCE', rol:'Arquitectura', ans:5, horas:12 },
  { codigo:'3.4', nombre:'Aprobar diseño técnico', fase:3, tipo:'APROBACION', rol:'Arquitectura', ans:2, horas:1 },
  { codigo:'4.1', nombre:'Implementar solución', fase:4, tipo:'REGISTRO_AVANCE', rol:'Desarrollo', ans:10, horas:40 },
  { codigo:'4.8', nombre:'Aprobar construcción', fase:4, tipo:'APROBACION', rol:'Líder Técnico', ans:2, horas:2 },
  { codigo:'5.1', nombre:'Ejecutar pruebas', fase:5, tipo:'REGISTRO_AVANCE', rol:'QA', ans:5, horas:16 },
  { codigo:'5.8', nombre:'Aprobar validación', fase:5, tipo:'APROBACION', rol:'QA', ans:2, horas:1 },
  { codigo:'6.1', nombre:'Ejecutar despliegue', fase:6, tipo:'REGISTRO_AVANCE', rol:'Operaciones', ans:2, horas:4 },
  { codigo:'6.2', nombre:'Validar liberación', fase:6, tipo:'APROBACION', rol:'Líder de liberación', ans:1, horas:1 },
  { codigo:'7.1', nombre:'Monitorear estabilización', fase:7, tipo:'REGISTRO_AVANCE', rol:'Soporte', ans:5, horas:8 },
  { codigo:'7.2', nombre:'Aprobar cierre', fase:7, tipo:'APROBACION', rol:'Gestor de demanda', ans:2, horas:1 }
];
@Component({
  selector:'app-demanda-simulador', standalone:true,
  imports:[CommonModule, FormsModule],
  templateUrl:'./demanda-simulador.component.html',
  styleUrl:'./demanda-simulador.component.css'
})
export class DemandaSimuladorComponent implements AfterViewInit, OnDestroy {
  private readonly host = inject(ElementRef<HTMLElement>);
  private readonly renderer = inject(Renderer2);
  private readonly document = inject(DOCUMENT);
  private originalParent: Node | null = null;
  private originalNextSibling: Node | null = null;

  // Montar fuera del layout evita que el sidebar y sus stacking contexts tapen el simulador.
  ngAfterViewInit(): void {
    const element = this.host.nativeElement;
    this.originalParent = element.parentNode;
    this.originalNextSibling = element.nextSibling;
    this.renderer.appendChild(this.document.body, element);
  }

  ngOnDestroy(): void {
    const element = this.host.nativeElement;
    // El componente fue trasladado al body. Al destruirlo, retirarlo
    // explícitamente: no restaurarlo al contenedor de Angular ya destruido.
    if (element.parentNode) {
      this.renderer.removeChild(element.parentNode, element);
    }
  }

  @Output() readonly salir = new EventEmitter<void>();
  readonly fases = ['Gestionar la demanda','Analizar requerimientos','Diseñar la solución','Construir la solución','Validar la solución','Liberación y despliegue','Estabilización y soporte'];
  readonly actividades = ACTIVIDADES_DEMO;
  readonly fase = signal(1);
  readonly tab = signal<DemoTab>('actividades');
  readonly seleccion = signal('1.1');
  readonly formularioAbierto = signal(false);
  readonly error = signal('');
  readonly aviso = signal('');
  readonly estados = signal<Record<string,DemoEstado>>({});
  readonly formularios = signal<Record<string,Record<string,string>>>({});
  readonly eventos = signal<DemoEvento[]>([]);
  readonly documentos = signal<DemoDocumento[]>([]);
  readonly horas = signal<Record<string,number>>({});
  readonly aprobaciones = signal<Record<string,string>>({});
  observacion = '';
  horasActividad: number | null = null;
  documentoNombre = '';
  documentoNota = '';
  readonly camposConfig = CAMPOS_FORMULARIO_DEMANDA;
  get actual(): DemoActividad { return this.actividades.find(a=>a.codigo===this.seleccion()) ?? this.actividades[0]; }
  get lista(): DemoActividad[] { return this.actividades.filter(a=>a.fase===this.fase()); }
  get pendientes(): number { return this.actividades.filter(a=>this.estado(a.codigo)==='PENDIENTE').length; }
  get completadas(): number { return this.actividades.length-this.pendientes; }
  get totalHoras(): number { return Object.values(this.horas()).reduce((a,b)=>a+b,0); }
  estado(codigo:string): DemoEstado { return this.estados()[codigo] ?? 'PENDIENTE'; }
  get campos(): readonly CampoFormularioDemanda[] { return this.camposConfig[this.actual.codigo] ?? [
    {clave:'resumen', etiqueta:'Resumen de la actividad',tipo:'textarea',requerido:true},
    {clave:'evidencia', etiqueta:'Referencia o evidencia (demostración)',tipo:'texto'}
  ]; }
  valor(clave:string): string { return this.formularios()[this.actual.codigo]?.[clave] ?? ''; }
  editar(clave:string,valor:string):void {
    const codigo=this.actual.codigo;
    this.formularios.update(f=>({...f,[codigo]:{...(f[codigo]??{}),[clave]:valor}}));
    this.error.set('');
  }
  seleccionarFase(fase:number):void { this.fase.set(fase);this.tab.set('actividades');this.seleccion.set(this.actividades.find(a=>a.fase===fase)?.codigo??'1.1');this.aviso.set(''); }
  seleccionar(codigo:string):void {this.seleccion.set(codigo);this.error.set('');this.aviso.set('');this.observacion='';this.horasActividad=null;}
  abrir(codigo:string):void {this.seleccionar(codigo);this.formularioAbierto.set(true);}
  cerrarFormulario():void {this.formularioAbierto.set(false);this.error.set('');}
  registrar(accion:string,observacion:string):void {
    this.eventos.update(e=>[{fecha:new Date().toLocaleString('es-CO'),codigo:this.actual.codigo,accion,observacion},...e]);
  }
  guardar():void {this.registrar('Borrador guardado','Datos de demostración guardados en memoria');this.aviso.set('Borrador simulado guardado. No se envió ninguna petición al servidor.');}
  validar():boolean {
    const faltantes=this.campos.filter(c=>c.requerido&&!this.valor(c.clave).trim());
    if(faltantes.length){this.error.set('Completa los campos obligatorios: '+faltantes.map(c=>c.etiqueta).join(', '));return false;}
    return true;
  }
  decidir(accion:'APROBADA'|'COMPLETADA'|'DEVUELTA'):void {
    if(accion!=='DEVUELTA'&&!this.validar())return;
    if(accion==='DEVUELTA'&&!this.observacion.trim()){this.error.set('Escribe el motivo de la devolución.');return;}
    if(this.estado(this.actual.codigo)!=='PENDIENTE'&&accion!=='DEVUELTA')return;
    this.estados.update(s=>({...s,[this.actual.codigo]:accion}));
    if(accion==='APROBADA'||accion==='DEVUELTA')this.aprobaciones.update(a=>({...a,[this.actual.codigo]:accion}));
    if(this.horasActividad!==null&&this.horasActividad>=0)this.horas.update(h=>({...h,[this.actual.codigo]:this.horasActividad!}));
    this.registrar(accion,this.observacion||'Decisión de demostración');
    this.aviso.set('Acción simulada: '+accion+'. Ningún estado real fue modificado.');
    this.formularioAbierto.set(false);
    this.error.set('');
    const proxima=this.actividades.find(a=>this.estado(a.codigo)==='PENDIENTE');
    if(proxima){this.fase.set(proxima.fase);this.seleccion.set(proxima.codigo);}
    this.observacion='';this.horasActividad=null;
  }
  agregarDocumento():void {
    if(!this.documentoNombre.trim()){this.error.set('Escribe el nombre de la evidencia ficticia.');return;}
    this.documentos.update(d=>[{nombre:this.documentoNombre.trim(),actividad:this.actual.codigo,nota:this.documentoNota.trim()},...d]);
    this.registrar('Evidencia registrada',this.documentoNombre);
    this.documentoNombre='';this.documentoNota='';this.error.set('');
  }
  reiniciar():void {this.fase.set(1);this.tab.set('actividades');this.seleccion.set('1.1');this.formularioAbierto.set(false);this.estados.set({});this.formularios.set({});this.eventos.set([]);this.documentos.set([]);this.horas.set({});this.aprobaciones.set({});this.aviso.set('Simulación reiniciada.');this.error.set('');}
}
