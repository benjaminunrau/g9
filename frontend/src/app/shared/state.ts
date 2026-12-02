import { Component, input, output } from '@angular/core';

/** Shows a loading indicator or a recoverable error; otherwise renders its content. */
@Component({
  selector: 'app-state',
  template: `
    @if (loading()) {
      <p class="state state--loading" role="status" aria-live="polite">Cargando…</p>
    } @else if (error()) {
      <div class="state state--error" role="alert">
        <p>{{ error() }}</p>
        <button type="button" class="btn" (click)="retry.emit()">Reintentar</button>
      </div>
    } @else {
      <ng-content />
    }
  `,
})
export class StateComponent {
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly retry = output<void>();
}
