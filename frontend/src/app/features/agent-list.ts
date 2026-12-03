import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { applyFieldErrors, toApiError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { AgentsApi } from '../core/crm-api';
import { ManagedAgent } from '../core/models';
import { StateComponent } from '../shared/state';

type Mode = 'create' | 'edit' | 'password';

@Component({
  selector: 'app-agent-list',
  imports: [StateComponent, ReactiveFormsModule, DatePipe],
  template: `
    <div class="page-head">
      <h1>Agentes</h1>
      <button type="button" class="btn btn--primary" (click)="open('create')">Nuevo agente</button>
    </div>
    <p class="muted">Cuentas de agentes de la inmobiliaria. Un agente desactivado no puede iniciar sesión.</p>

    @if (mode(); as m) {
      <form class="card form" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <h2>{{ m === 'create' ? 'Nuevo agente' : m === 'edit' ? 'Editar agente' : 'Nueva contraseña para ' + selected()?.fullName }}</h2>

        @if (m !== 'password') {
          <label for="fullName">Nombre completo</label>
          <input id="fullName" formControlName="fullName" maxlength="120" />
          @if (invalid('fullName')) { <p class="field-error">{{ message('fullName') }}</p> }

          <label for="email">Correo electrónico</label>
          <input id="email" type="email" formControlName="email" maxlength="254" autocomplete="off" />
          @if (invalid('email')) { <p class="field-error">{{ message('email') }}</p> }
        }

        @if (m !== 'edit') {
          <label for="password">{{ m === 'create' ? 'Contraseña inicial' : 'Nueva contraseña' }} (mínimo 8 caracteres)</label>
          <input id="password" type="password" formControlName="password" maxlength="72" autocomplete="new-password" />
          @if (invalid('password')) { <p class="field-error">{{ message('password') }}</p> }
        }

        @if (formError()) { <p class="form-error" role="alert">{{ formError() }}</p> }
        <div class="actions">
          <button class="btn btn--primary" type="submit" [disabled]="saving()">{{ saving() ? 'Guardando…' : 'Guardar' }}</button>
          <button class="btn" type="button" (click)="close()">Cancelar</button>
        </div>
      </form>
    }

    @if (notice()) { <p class="notice" role="status">{{ notice() }}</p> }
    @if (actionError()) { <p class="form-error" role="alert">{{ actionError() }}</p> }

    <app-state [loading]="loading()" [error]="error()" (retry)="load()">
      @if (agents().length === 0) {
        <p class="empty">Todavía no hay agentes. Creá el primero con «Nuevo agente».</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead><tr><th>Nombre</th><th>Correo</th><th>Estado</th><th>Alta</th><th></th></tr></thead>
            <tbody>
              @for (a of agents(); track a.id) {
                <tr>
                  <td>{{ a.fullName }}</td>
                  <td>{{ a.email }}</td>
                  <td><span class="badge" [class.badge--off]="!a.active">{{ a.active ? 'Activo' : 'Inactivo' }}</span></td>
                  <td>{{ a.createdAt | date: 'dd/MM/yyyy' }}</td>
                  <td class="row-actions">
                    <button type="button" class="link" (click)="open('edit', a)">Editar</button>
                    <button type="button" class="link" (click)="open('password', a)">Contraseña</button>
                    <button type="button" class="link" [class.link-danger]="a.active" (click)="toggle(a)">
                      {{ a.active ? 'Desactivar' : 'Activar' }}
                    </button>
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
export class AgentListComponent implements OnInit {
  protected readonly auth = inject(AuthService);
  private readonly api = inject(AgentsApi);
  private readonly fb = inject(FormBuilder).nonNullable;

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly notice = signal<string | null>(null);
  protected readonly agents = signal<ManagedAgent[]>([]);

  protected readonly mode = signal<Mode | null>(null);
  protected readonly selected = signal<ManagedAgent | null>(null);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    fullName: ['', [Validators.required, Validators.maxLength(120)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.listAll().subscribe({
      next: (items) => {
        this.agents.set(items);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected open(mode: Mode, agent?: ManagedAgent): void {
    this.mode.set(mode);
    this.selected.set(agent ?? null);
    this.formError.set(null);
    this.notice.set(null);
    this.actionError.set(null);
    this.form.reset({ fullName: agent?.fullName ?? '', email: agent?.email ?? '', password: '' });
    // Only validate the fields the current form actually shows.
    const show = {
      fullName: mode !== 'password',
      email: mode !== 'password',
      password: mode !== 'edit',
    };
    for (const [name, visible] of Object.entries(show)) {
      const control = this.form.get(name)!;
      if (visible) control.enable(); else control.disable();
    }
  }

  protected close(): void {
    this.mode.set(null);
    this.selected.set(null);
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
    if (errors['minlength']) return 'Debe tener al menos 8 caracteres.';
    return 'Valor inválido.';
  }

  protected submit(): void {
    const mode = this.mode();
    if (!mode) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.formError.set(null);
    const v = this.form.getRawValue();
    const target = this.selected();

    if (mode === 'create') {
      this.run(this.api.create({ fullName: v.fullName.trim(), email: v.email.trim(), password: v.password }), 'Agente creado.');
    } else if (mode === 'edit' && target) {
      this.run(this.api.update(target.id, { fullName: v.fullName.trim(), email: v.email.trim() }), 'Agente actualizado.');
    } else if (mode === 'password' && target) {
      this.run(this.api.resetPassword(target.id, v.password), 'Contraseña actualizada.');
    }
  }

  protected toggle(agent: ManagedAgent): void {
    this.actionError.set(null);
    this.notice.set(null);
    this.api.setActive(agent.id, !agent.active).subscribe({
      next: (updated) => {
        this.agents.update((items) => items.map((a) => (a.id === updated.id ? updated : a)));
        this.notice.set(updated.active ? 'Agente activado.' : 'Agente desactivado.');
      },
      error: (err) => this.actionError.set(toApiError(err).message),
    });
  }

  private run(request: Observable<unknown>, success: string): void {
    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.close();
        this.notice.set(success);
        this.load();
      },
      error: (err) => {
        const apiError = toApiError(err);
        const unmatched = applyFieldErrors(this.form, apiError);
        const hasFieldErrors = Object.keys(apiError.fieldErrors ?? {}).length > 0;
        this.formError.set(
          unmatched.length > 0 ? unmatched.join(' ') : hasFieldErrors ? 'Corregí los campos marcados.' : apiError.message,
        );
        this.saving.set(false);
      },
    });
  }
}
