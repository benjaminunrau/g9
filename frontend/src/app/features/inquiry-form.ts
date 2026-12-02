import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { applyFieldErrors, toApiError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { ClientsApi, InquiriesApi, PropertiesApi } from '../core/crm-api';
import { Client, Property } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-inquiry-form',
  imports: [ReactiveFormsModule, RouterLink, StateComponent],
  template: `
    <h1>Nueva consulta</h1>
    <app-state [loading]="loading()" [error]="loadError()" (retry)="ngOnInit()">
      <form class="card form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label for="propertyId">Inmueble</label>
        <select id="propertyId" formControlName="propertyId">
          <option value="">Seleccioná un inmueble</option>
          @for (p of properties(); track p.id) { <option [value]="p.id">{{ p.title }} — {{ p.city }}</option> }
        </select>
        @if (invalid('propertyId')) { <p class="field-error">Seleccioná un inmueble.</p> }
        @if (properties().length === 0) {
          <p class="muted">No tenés inmuebles disponibles para registrar consultas.</p>
        }

        <label for="clientId">Cliente</label>
        <select id="clientId" formControlName="clientId">
          <option value="">Seleccioná un cliente</option>
          @for (c of clients(); track c.id) { <option [value]="c.id">{{ c.fullName }}</option> }
        </select>
        @if (invalid('clientId')) { <p class="field-error">Seleccioná un cliente.</p> }

        <label for="notes">Notas</label>
        <textarea id="notes" rows="4" formControlName="notes" maxlength="2000"></textarea>

        @if (formError()) { <p class="form-error" role="alert">{{ formError() }}</p> }

        <div class="actions">
          <button class="btn btn--primary" type="submit" [disabled]="saving()">{{ saving() ? 'Guardando…' : 'Registrar consulta' }}</button>
          <a class="btn" routerLink="/inquiries">Cancelar</a>
        </div>
      </form>
    </app-state>
  `,
})
export class InquiryFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly auth = inject(AuthService);
  private readonly propertiesApi = inject(PropertiesApi);
  private readonly clientsApi = inject(ClientsApi);
  private readonly api = inject(InquiriesApi);
  private readonly router = inject(Router);

  protected readonly loading = signal(true);
  protected readonly loadError = signal<string | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);
  protected readonly properties = signal<Property[]>([]);
  protected readonly clients = signal<Client[]>([]);

  protected readonly form = this.fb.group({
    propertyId: ['', Validators.required],
    clientId: ['', Validators.required],
    notes: ['', Validators.maxLength(2000)],
  });

  ngOnInit(): void {
    this.loading.set(true);
    this.loadError.set(null);
    forkJoin({ properties: this.propertiesApi.list(), clients: this.clientsApi.list() }).subscribe({
      next: ({ properties, clients }) => {
        const user = this.auth.user();
        // Agents may only register inquiries on their own properties (enforced by the API too).
        this.properties.set(user?.role === 'ADMIN' ? properties : properties.filter((p) => p.agentId === user?.id));
        this.clients.set(clients);
        this.loading.set(false);
      },
      error: (err) => {
        this.loadError.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected invalid(name: string): boolean {
    const control = this.form.get(name);
    return !!control && control.invalid && (control.touched || control.dirty);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.formError.set(null);
    this.api.create(this.form.getRawValue()).subscribe({
      next: () => void this.router.navigate(['/inquiries']),
      error: (err) => {
        const apiError = toApiError(err);
        applyFieldErrors(this.form, apiError);
        this.formError.set(apiError.message);
        this.saving.set(false);
      },
    });
  }
}
