import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { toApiError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { ClientsApi } from '../core/crm-api';
import { Client } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-client-list',
  imports: [StateComponent, RouterLink],
  template: `
    <div class="page-head">
      <h1>Clientes</h1>
      <a class="btn btn--primary" routerLink="/clients/new">Nuevo cliente</a>
    </div>
    @if (actionError()) { <p class="form-error" role="alert">{{ actionError() }}</p> }
    <app-state [loading]="loading()" [error]="error()" (retry)="load()">
      @if (clients().length === 0) {
        <p class="empty">Todavía no hay clientes registrados.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead><tr><th>Nombre</th><th>Correo</th><th>Teléfono</th><th></th></tr></thead>
            <tbody>
              @for (c of clients(); track c.id) {
                <tr>
                  <td>{{ c.fullName }}</td>
                  <td>{{ c.email ?? '—' }}</td>
                  <td>{{ c.phone ?? '—' }}</td>
                  <td class="row-actions">
                    <a [routerLink]="['/clients', c.id, 'edit']">Editar</a>
                    @if (auth.isAdmin()) {
                      <button type="button" class="link-danger" (click)="remove(c)">Eliminar</button>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </app-state>
  `,
})
export class ClientListComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(ClientsApi);

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly clients = signal<Client[]>([]);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.list().subscribe({
      next: (items) => {
        this.clients.set(items);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected remove(client: Client): void {
    if (!confirm(`¿Eliminar a ${client.fullName}?`)) return;
    this.actionError.set(null);
    this.api.delete(client.id).subscribe({
      next: () => this.clients.update((items) => items.filter((c) => c.id !== client.id)),
      error: (err) => this.actionError.set(toApiError(err).message),
    });
  }
}
