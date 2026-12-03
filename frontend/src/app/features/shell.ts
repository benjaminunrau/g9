import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ROLE_LABELS } from '../core/labels';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="topbar">
      <a class="brand" routerLink="/dashboard"><span class="brand-mark" aria-hidden="true">I</span> INMOBILIARIA <strong>CRM</strong></a>
      <nav aria-label="Principal">
        <a routerLink="/dashboard" routerLinkActive="active">Panel</a>
        <a routerLink="/properties" routerLinkActive="active">Inmuebles</a>
        <a routerLink="/clients" routerLinkActive="active">Clientes</a>
        <a routerLink="/inquiries" routerLinkActive="active">Consultas</a>
        @if (auth.isAdmin()) {
          <a routerLink="/agents" routerLinkActive="active">Agentes</a>
        }
      </nav>
      <div class="topbar__user">
        <span>{{ auth.user()?.fullName }} · {{ roleLabel() }}</span>
        <button type="button" class="btn" (click)="logout()">Salir</button>
      </div>
    </header>
    <main class="content"><router-outlet /></main>
  `,
})
export class ShellComponent {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected roleLabel(): string {
    const role = this.auth.user()?.role;
    return role ? ROLE_LABELS[role] : '';
  }

  protected logout(): void {
    this.auth.logout().subscribe(() => void this.router.navigate(['/login']));
  }
}
