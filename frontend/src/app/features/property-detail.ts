import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { toApiError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { AgentsApi, PropertiesApi } from '../core/crm-api';
import { OPERATION_LABELS, PROPERTY_STATUS_LABELS, PROPERTY_TYPE_LABELS } from '../core/labels';
import { Agent, Property } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-property-detail',
  imports: [StateComponent, RouterLink, DecimalPipe, DatePipe, FormsModule],
  template: `
    <p><a routerLink="/properties">← Volver a inmuebles</a></p>
    <app-state [loading]="loading()" [error]="error()" (retry)="load()">
      @if (property(); as p) {
        <div class="page-head">
          <h1>{{ p.title }}</h1>
          <div class="actions">
            @if (canEdit()) { <a class="btn" [routerLink]="['/properties', p.id, 'edit']">Editar</a> }
            @if (auth.isAdmin()) { <button class="btn btn--danger" type="button" (click)="remove()" [disabled]="busy()">Eliminar</button> }
          </div>
        </div>

        @if (actionError()) { <p class="form-error" role="alert">{{ actionError() }}</p> }

        <dl class="card details">
          <dt>Tipo</dt><dd>{{ typeLabels[p.propertyType] }}</dd>
          <dt>Operación</dt><dd>{{ operationLabels[p.operationType] }}</dd>
          <dt>Precio</dt><dd>{{ p.currency }} {{ p.price | number: '1.0-2' }}</dd>
          <dt>Ciudad</dt><dd>{{ p.city }}</dd>
          <dt>Estado</dt><dd><span class="badge">{{ statusLabels[p.status] }}</span></dd>
          <dt>Agente</dt><dd>{{ agentName() }}</dd>
          <dt>Descripción</dt><dd>{{ p.description }}</dd>
          <dt>Actualizado</dt><dd>{{ p.updatedAt | date: 'dd/MM/yyyy HH:mm' }}</dd>
        </dl>

        @if (auth.isAdmin()) {
          <section class="card form" aria-labelledby="assign-title">
            <h2 id="assign-title">Asignar agente</h2>
            <label for="agent">Agente</label>
            <select id="agent" [ngModel]="selectedAgent()" (ngModelChange)="selectedAgent.set($event)">
              <option value="">Sin asignar</option>
              @for (a of agents(); track a.id) { <option [value]="a.id">{{ a.fullName }}</option> }
            </select>
            <div class="actions">
              <button class="btn btn--primary" type="button" (click)="assign()" [disabled]="busy()">Guardar asignación</button>
            </div>
          </section>
        }
      }
    </app-state>
  `,
})
export class PropertyDetailComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(PropertiesApi);
  private readonly agentsApi = inject(AgentsApi);
  private readonly router = inject(Router);
  private readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id') ?? '';

  protected readonly typeLabels = PROPERTY_TYPE_LABELS;
  protected readonly operationLabels = OPERATION_LABELS;
  protected readonly statusLabels = PROPERTY_STATUS_LABELS;

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly property = signal<Property | null>(null);
  protected readonly agents = signal<Agent[]>([]);
  protected readonly selectedAgent = signal('');

  protected readonly canEdit = computed(() => {
    const p = this.property();
    const user = this.auth.user();
    return !!p && !!user && (user.role === 'ADMIN' || p.agentId === user.id);
  });

  protected readonly agentName = computed(() => {
    const p = this.property();
    if (!p?.agentId) return 'Sin asignar';
    if (p.agentId === this.auth.user()?.id) return 'Asignado a vos';
    return this.agents().find((a) => a.id === p.agentId)?.fullName ?? 'Otro agente';
  });

  ngOnInit(): void {
    this.load();
    if (this.auth.isAdmin()) {
      this.agentsApi.list().subscribe({ next: (agents) => this.agents.set(agents) });
    }
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.get(this.id).subscribe({
      next: (p) => {
        this.property.set(p);
        this.selectedAgent.set(p.agentId ?? '');
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected assign(): void {
    this.busy.set(true);
    this.actionError.set(null);
    this.api.assignAgent(this.id, this.selectedAgent() || null).subscribe({
      next: (p) => {
        this.property.set(p);
        this.busy.set(false);
      },
      error: (err) => {
        this.actionError.set(toApiError(err).message);
        this.busy.set(false);
      },
    });
  }

  protected remove(): void {
    if (!confirm('¿Eliminar este inmueble?')) return;
    this.busy.set(true);
    this.actionError.set(null);
    this.api.delete(this.id).subscribe({
      next: () => void this.router.navigate(['/properties']),
      error: (err) => {
        this.actionError.set(toApiError(err).message);
        this.busy.set(false);
      },
    });
  }
}
