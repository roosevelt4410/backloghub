
import {
  Component,
  HostListener,
  OnInit,
  OnDestroy,
  inject,
  signal
} from '@angular/core';

import { RouterOutlet } from '@angular/router';

import { Sidebar } from '../sidebar/sidebar';
import { Header } from '../header/header';
import { SessionTimeoutService } from '../../services/session-timeout.service';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    Sidebar,
    Header
  ],
  templateUrl: './app-layout.html',
  styleUrl: './app-layout.css'
})
export class AppLayout implements OnInit, OnDestroy {

  // =========================================================
  // SERVICIO DE CONTROL DE SESIÓN
  // =========================================================

  private readonly sessionTimeoutService =
    inject(SessionTimeoutService);

  // =========================================================
  // ESTADO DEL SHELL
  // =========================================================

  readonly sidebarCollapsed = signal(false);

  readonly mobileMenuOpen = signal(false);

  // =========================================================
  // CICLO DE VIDA
  // =========================================================

  ngOnInit(): void {
    this.sessionTimeoutService.iniciar();
  }

  ngOnDestroy(): void {
    this.sessionTimeoutService.detener();
  }

  // =========================================================
  // SIDEBAR DESKTOP
  // =========================================================

  toggleSidebar(): void {
    this.sidebarCollapsed.update(
      collapsed => !collapsed
    );
  }

  // =========================================================
  // SIDEBAR MOBILE
  // =========================================================

  openMobileMenu(): void {
    this.mobileMenuOpen.set(true);
  }

  closeMobileMenu(): void {
    this.mobileMenuOpen.set(false);
  }

  // =========================================================
  // ESCAPE
  // =========================================================

  @HostListener('document:keydown.escape')
  onEscape(): void {
    if (this.mobileMenuOpen()) {
      this.closeMobileMenu();
    }
  }
}
