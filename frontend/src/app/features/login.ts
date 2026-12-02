import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  template: `
    <main class="login">
      <form class="card login__card" [formGroup]="form" (ngSubmit)="submit()" novalidate>
        <p class="brand"><span class="brand-mark" aria-hidden="true">I</span> INMOBILIARIA <strong>CRM</strong></p>
        <h1>Ingresar</h1>

        <label for="email">Correo electrónico</label>
        <input id="email" type="email" formControlName="email" autocomplete="username" />
        @if (form.controls.email.touched && form.controls.email.invalid) {
          <p class="field-error">Ingresá un correo válido.</p>
        }

        <label for="password">Contraseña</label>
        <input id="password" type="password" formControlName="password" autocomplete="current-password" />
        @if (form.controls.password.touched && form.controls.password.invalid) {
          <p class="field-error">La contraseña es obligatoria.</p>
        }

        @if (error()) {
          <p class="form-error" role="alert">{{ error() }}</p>
        }

        <button class="btn btn--primary" type="submit" [disabled]="loading()">
          {{ loading() ? 'Ingresando…' : 'Ingresar' }}
        </button>
      </form>
    </main>
  `,
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder).nonNullable;
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading.set(true);
    this.error.set(null);
    const { email, password } = this.form.getRawValue();
    this.auth.login(email, password).subscribe({
      next: () => void this.router.navigate(['/dashboard']),
      error: (err: { status?: number }) => {
        this.loading.set(false);
        this.error.set(
          err.status === 401
            ? 'Correo o contraseña incorrectos.'
            : err.status === 0
              ? 'No se pudo conectar con el servidor.'
              : 'No se pudo iniciar sesión. Intentá nuevamente.',
        );
      },
    });
  }
}
