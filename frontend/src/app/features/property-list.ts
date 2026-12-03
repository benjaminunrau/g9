import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { toApiError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { PropertiesApi } from '../core/crm-api';
import { entries, OPERATION_LABELS, PROPERTY_STATUS_LABELS, PROPERTY_TYPE_LABELS } from '../core/labels';
import { Property } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-property-list',
  imports: [StateComponent, RouterLink, DecimalPipe, FormsModule],
  template: `
    <div class="page-head">
      <h1>Inmuebles</h1>
      @if (auth.isAdmin()) {
        <a class="btn btn--primary" routerLink="/properties/new">Nuevo inmueble</a>
      }
    </div>

    <div class="filters">
      <label for="statusFilter">Estado</label>
      <select id="statusFilter" [ngModel]="statusFilter()" (ngModelChange)="statusFilter.set($event)">
        <option value="">Todos</option>
        @for (s of statuses; track s.value) { <option [value]="s.value">{{ s.label }}</option> }
      </select>
    </div>

    <app-state [loading]="loading()" [error]="error()" (retry)="load()">
      @if (visible().length === 0) {
        <p class="empty">No hay inmuebles para mostrar.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead>
              <tr><th>Título</th><th>Tipo</th><th>Operación</th><th>Ciudad</th><th>Precio</th><th>Estado</th><th></th></tr>
            </thead>
            <tbody>
              @for (p of visible(); track p.id) {
                <tr>
                  <td>{{ p.title }}</td>
                  <td>{{ typeLabels[p.propertyType] }}</td>
                  <td>{{ operationLabels[p.operationType] }}</td>
                  <td>{{ p.city }}</td>
                  <td>{{ p.currency }} {{ p.price | number: '1.0-2' }}</td>
                  <td><span class="badge">{{ statusLabels[p.status] }}</span></td>
                  <td><a [routerLink]="['/properties', p.id]">Ver</a></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </app-state>
  `,
})
export class PropertyListComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(PropertiesApi);

  protected readonly typeLabels = PROPERTY_TYPE_LABELS;
  protected readonly operationLabels = OPERATION_LABELS;
  protected readonly statusLabels = PROPERTY_STATUS_LABELS;
  protected readonly statuses = entries(PROPERTY_STATUS_LABELS);

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly properties = signal<Property[]>([]);
  protected readonly statusFilter = signal(
    this.statuses.some((s) => s.value === inject(ActivatedRoute).snapshot.queryParamMap.get('status'))
      ? (inject(ActivatedRoute).snapshot.queryParamMap.get('status') as string)
      : '',
  );
  protected readonly visible = computed(() => {
    const filter = this.statusFilter();
    return filter ? this.properties().filter((p) => p.status === filter) : this.properties();
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.list().subscribe({
      next: (items) => {
        this.properties.set(items);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }
}
