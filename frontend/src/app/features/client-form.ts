import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { applyFieldErrors, toApiError } from '../core/api-error';
import { ClientsApi } from '../core/crm-api';
import { ClientInput } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-client-form',
  imports: [ReactiveFormsModule, RouterLink, StateComponent],
  template: `
    <h1>{{ id ? 'Editar cliente' : 'Nuevo cliente' }}</h1>
    <app-state [loading]="loading()" [error]="loadError()" (retry)="ngOnInit()">
      <form class="card form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <label for="fullName">Nombre completo</label>
        <input id="fullName" formControlName="fullName" maxlength="120" />
        @if (invalid('fullName')) { <p class="field-error">{{ message('fullName') }}</p> }

        <label for="email">Correo electrónico (opcional)</label>
        <input id="email" type="email" formControlName="email" />
        @if (invalid('email')) { <p class="field-error">{{ message('email') }}</p> }

        <label for="phone">Teléfono (opcional)</label>
        <input id="phone" formControlName="phone" maxlength="40" />
        @if (invalid('phone')) { <p class="field-error">{{ message('phone') }}</p> }

        <label for="notes">Notas internas</label>
        <textarea id="notes" rows="4" formControlName="notes" maxlength="2000"></textarea>

        @if (formError()) { <p class="form-error" role="alert">{{ formError() }}</p> }

        <div class="actions">
          <button class="btn btn--primary" type="submit" [disabled]="saving()">{{ saving() ? 'Guardando…' : 'Guardar' }}</button>
          <a class="btn" routerLink="/clients">Cancelar</a>
        </div>
      </form>
    </app-state>
  `,
})
export class ClientFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly api = inject(ClientsApi);
  private readonly router = inject(Router);
  protected readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id');

  protected readonly loading = signal(false);
  protected readonly loadError = signal<string | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    fullName: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.email, Validators.maxLength(254)]],
    phone: ['', [Validators.pattern(/^\s*$|^[+0-9() .-]{7,40}$/)]],
    notes: ['', Validators.maxLength(2000)],
  });

  ngOnInit(): void {
    if (!this.id) return;
    this.loading.set(true);
    this.loadError.set(null);
    this.api.get(this.id).subscribe({
      next: (c) => {
        this.form.patchValue({ fullName: c.fullName, email: c.email ?? '', phone: c.phone ?? '', notes: c.notes });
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
    if (errors['email']) return 'Ingresá un correo válido.';
    if (errors['pattern']) return 'Ingresá un teléfono válido (7 a 40 dígitos y símbolos + ( ) - .).';
    return 'Valor inválido.';
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.formError.set(null);
    const raw = this.form.getRawValue();
    const input: ClientInput = {
      fullName: raw.fullName,
      email: raw.email.trim() || null,
      phone: raw.phone.trim() || null,
      notes: raw.notes,
    };
    const request = this.id ? this.api.update(this.id, input) : this.api.create(input);
    request.subscribe({
      next: () => void this.router.navigate(['/clients']),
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
