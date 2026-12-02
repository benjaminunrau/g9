import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { applyFieldErrors, toApiError } from '../core/api-error';
import { PropertiesApi } from '../core/crm-api';
import { entries, OPERATION_LABELS, PROPERTY_STATUS_LABELS, PROPERTY_TYPE_LABELS } from '../core/labels';
import { OperationType, PropertyInput, PropertyStatus, PropertyType } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-property-form',
  imports: [ReactiveFormsModule, RouterLink, StateComponent],
  template: `
    <h1>{{ id ? 'Editar inmueble' : 'Nuevo inmueble' }}</h1>
    <app-state [loading]="loading()" [error]="loadError()" (retry)="ngOnInit()">
      <form class="card form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label for="title">Título</label>
        <input id="title" formControlName="title" maxlength="120" />
        @if (invalid('title')) { <p class="field-error">{{ message('title') }}</p> }

        <label for="description">Descripción</label>
        <textarea id="description" rows="4" formControlName="description" maxlength="2000"></textarea>
        @if (invalid('description')) { <p class="field-error">{{ message('description') }}</p> }

        <div class="grid">
          <div>
            <label for="propertyType">Tipo</label>
            <select id="propertyType" formControlName="propertyType">
              @for (o of types; track o.value) { <option [value]="o.value">{{ o.label }}</option> }
            </select>
          </div>
          <div>
            <label for="operationType">Operación</label>
            <select id="operationType" formControlName="operationType">
              @for (o of operations; track o.value) { <option [value]="o.value">{{ o.label }}</option> }
            </select>
          </div>
          <div>
            <label for="status">Estado</label>
            <select id="status" formControlName="status">
              @for (o of statuses; track o.value) { <option [value]="o.value">{{ o.label }}</option> }
            </select>
            @if (invalid('status')) { <p class="field-error">{{ message('status') }}</p> }
          </div>
        </div>

        <div class="grid">
          <div>
            <label for="price">Precio</label>
            <input id="price" type="number" step="0.01" min="0.01" formControlName="price" />
            @if (invalid('price')) { <p class="field-error">{{ message('price') }}</p> }
          </div>
          <div>
            <label for="currency">Moneda (3 letras)</label>
            <input id="currency" formControlName="currency" maxlength="3" />
            @if (invalid('currency')) { <p class="field-error">{{ message('currency') }}</p> }
          </div>
          <div>
            <label for="city">Ciudad</label>
            <input id="city" formControlName="city" maxlength="100" />
            @if (invalid('city')) { <p class="field-error">{{ message('city') }}</p> }
          </div>
        </div>

        @if (formError()) { <p class="form-error" role="alert">{{ formError() }}</p> }

        <div class="actions">
          <button class="btn btn--primary" type="submit" [disabled]="saving()">{{ saving() ? 'Guardando…' : 'Guardar' }}</button>
          <a class="btn" routerLink="/properties">Cancelar</a>
        </div>
      </form>
    </app-state>
  `,
})
export class PropertyFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly api = inject(PropertiesApi);
  private readonly router = inject(Router);
  protected readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id');

  protected readonly types = entries(PROPERTY_TYPE_LABELS);
  protected readonly operations = entries(OPERATION_LABELS);
  protected readonly statuses = entries(PROPERTY_STATUS_LABELS);

  protected readonly loading = signal(false);
  protected readonly loadError = signal<string | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(120)]],
    description: ['', [Validators.required, Validators.maxLength(2000)]],
    propertyType: ['HOUSE' as PropertyType, Validators.required],
    operationType: ['SALE' as OperationType, Validators.required],
    price: [0, [Validators.required, Validators.min(0.01)]],
    currency: ['PYG', [Validators.required, Validators.pattern(/^[A-Z]{3}$/)]],
    city: ['', [Validators.required, Validators.maxLength(100)]],
    status: ['AVAILABLE' as PropertyStatus, Validators.required],
  });

  ngOnInit(): void {
    if (!this.id) {
      return;
    }
    this.loading.set(true);
    this.loadError.set(null);
    this.api.get(this.id).subscribe({
      next: (property) => {
        this.form.patchValue(property);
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

  protected message(name: string): string {
    const errors = this.form.get(name)?.errors ?? {};
    if (errors['server']) return errors['server'] as string;
    if (errors['required']) return 'Este campo es obligatorio.';
    if (errors['min']) return 'El valor debe ser mayor que cero.';
    if (errors['pattern']) return 'Usá 3 letras mayúsculas (ej. PYG, USD).';
    if (errors['maxlength']) return 'El texto es demasiado largo.';
    return 'Valor inválido.';
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.formError.set(null);
    const input = this.form.getRawValue() as PropertyInput;
    const request = this.id ? this.api.update(this.id, input) : this.api.create(input);
    request.subscribe({
      next: (saved) => void this.router.navigate(['/properties', saved.id]),
      error: (err) => {
        const apiError = toApiError(err);
        const unmatched = applyFieldErrors(this.form, apiError);
        const hasFieldErrors = Object.keys(apiError.fieldErrors ?? {}).length > 0;
        this.formError.set(
          unmatched.length > 0
            ? unmatched.join(' ')
            : hasFieldErrors
              ? 'Corregí los campos marcados.'
              : apiError.message,
        );
        this.saving.set(false);
      },
    });
  }
}
