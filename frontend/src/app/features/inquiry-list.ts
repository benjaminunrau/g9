import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { toApiError } from '../core/api-error';
import { InquiriesApi } from '../core/crm-api';
import { entries, INQUIRY_STATUS_LABELS } from '../core/labels';
import { Inquiry, InquiryStatus } from '../core/models';
import { StateComponent } from '../shared/state';

@Component({
  selector: 'app-inquiry-list',
  imports: [StateComponent, RouterLink, DatePipe],
  template: `
    <div class="page-head">
      <h1>Consultas</h1>
      <a class="btn btn--primary" routerLink="/inquiries/new">Nueva consulta</a>
    </div>
    @if (actionError()) { <p class="form-error" role="alert">{{ actionError() }}</p> }
    <app-state [loading]="loading()" [error]="error()" (retry)="load()">
      @if (inquiries().length === 0) {
        <p class="empty">No hay consultas para mostrar.</p>
      } @else {
        <div class="table-wrap">
          <table>
            <thead><tr><th>Inmueble</th><th>Cliente</th><th>Notas</th><th>Fecha</th><th>Estado</th></tr></thead>
            <tbody>
              @for (i of inquiries(); track i.id) {
                <tr>
                  <td><a [routerLink]="['/properties', i.propertyId]">{{ i.propertyTitle }}</a></td>
                  <td>{{ i.clientName }}</td>
                  <td>{{ i.notes || '—' }}</td>
                  <td>{{ i.createdAt | date: 'dd/MM/yyyy' }}</td>
                  <td>
                    <label class="sr-only" [for]="'status-' + i.id">Estado de la consulta</label>
                    <select [id]="'status-' + i.id" (change)="changeStatus(i, $any($event.target).value)">
                      @for (s of statuses; track s.value) { <option [value]="s.value" [selected]="s.value === i.status">{{ s.label }}</option> }
                    </select>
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
export class InquiryListComponent implements OnInit {
  private readonly api = inject(InquiriesApi);

  protected readonly statuses = entries(INQUIRY_STATUS_LABELS);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly inquiries = signal<Inquiry[]>([]);

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.list().subscribe({
      next: (items) => {
        this.inquiries.set(items);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(toApiError(err).message);
        this.loading.set(false);
      },
    });
  }

  protected changeStatus(inquiry: Inquiry, status: InquiryStatus): void {
    this.actionError.set(null);
    this.api.updateStatus(inquiry.id, status).subscribe({
      next: (updated) => this.inquiries.update((items) => items.map((i) => (i.id === updated.id ? updated : i))),
      error: (err) => {
        this.actionError.set(toApiError(err).message);
        this.inquiries.update((items) => [...items]); // reset the select to the stored value
      },
    });
  }
}
