import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { toApiError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { ClientsApi, InquiriesApi, PropertiesApi } from '../core/crm-api';
import { StateComponent } from '../shared/state';

interface Counts {
  properties: number;
  available: number;
  clients: number;
  inquiries: number;
  newInquiries: number;
}

@Component({
  selector: 'app-dashboard',
  imports: [StateComponent, RouterLink],
  template: `
    <h1>Panel</h1>
    <p class="muted">Hola, {{ auth.user()?.fullName }}.</p>
    <app-state [loading]="loading()" [error]="error()" (retry)="load()">
      @if (counts(); as c) {
        <div class="stats">
          <a class="card stat" routerLink="/properties"><strong>{{ c.properties }}</strong><span>Inmuebles</span></a>
          <a class="card stat" routerLink="/properties" [queryParams]="{ status: 'AVAILABLE' }"><strong>{{ c.available }}</strong><span>Disponibles</span></a>
          <a class="card stat" routerLink="/clients"><strong>{{ c.clients }}</strong><span>Clientes</span></a>
          <a class="card stat" routerLink="/inquiries"><strong>{{ c.inquiries }}</strong><span>Consultas</span></a>
          <a class="card stat" routerLink="/inquiries" [queryParams]="{ status: 'NEW' }"><strong>{{ c.newInquiries }}</strong><span>Consultas nuevas</span></a>
        </div>
      }
    </app-state>
  `,
})
export class DashboardComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly properties = inject(PropertiesApi);
  private readonly clients = inject(ClientsApi);
  private readonly inquiries = inject(InquiriesApi);

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly counts = signal<Counts | null>(null);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      properties: this.properties.list(),
      clients: this.clients.list(),
      inquiries: this.inquiries.list(),
    }).subscribe({
      next: ({ properties, clients, inquiries }) => {
        this.counts.set({
          properties: properties.length,
          available: properties.filter((p) => p.status === 'AVAILABLE').length,
          clients: clients.length,
          inquiries: inquiries.length,
          newInquiries: inquiries.filter((i) => i.status === 'NEW').length,
        });
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }
}
