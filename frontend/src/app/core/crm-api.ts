import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { Agent, Client, ClientInput, Inquiry, InquiryInput, InquiryStatus, ManagedAgent, Property, PropertyInput } from './models';

@Injectable({ providedIn: 'root' })
export class PropertiesApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/api/properties`;

  list(): Observable<Property[]> { return this.http.get<Property[]>(this.url); }
  get(id: string): Observable<Property> { return this.http.get<Property>(`${this.url}/${id}`); }
  create(input: PropertyInput): Observable<Property> { return this.http.post<Property>(this.url, input); }
  update(id: string, input: PropertyInput): Observable<Property> { return this.http.put<Property>(`${this.url}/${id}`, input); }
  assignAgent(id: string, agentId: string | null): Observable<Property> {
    return this.http.put<Property>(`${this.url}/${id}/agent`, { agentId });
  }
  delete(id: string): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class ClientsApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/api/clients`;

  list(): Observable<Client[]> { return this.http.get<Client[]>(this.url); }
  get(id: string): Observable<Client> { return this.http.get<Client>(`${this.url}/${id}`); }
  create(input: ClientInput): Observable<Client> { return this.http.post<Client>(this.url, input); }
  update(id: string, input: ClientInput): Observable<Client> { return this.http.put<Client>(`${this.url}/${id}`, input); }
  delete(id: string): Observable<void> { return this.http.delete<void>(`${this.url}/${id}`); }
}

@Injectable({ providedIn: 'root' })
export class InquiriesApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_BASE_URL}/api/inquiries`;

  list(): Observable<Inquiry[]> { return this.http.get<Inquiry[]>(this.url); }
  create(input: InquiryInput): Observable<Inquiry> { return this.http.post<Inquiry>(this.url, input); }
  updateStatus(id: string, status: InquiryStatus): Observable<Inquiry> {
    return this.http.patch<Inquiry>(`${this.url}/${id}/status`, { status });
  }
}

@Injectable({ providedIn: 'root' })
export class AgentsApi {
  private readonly http = inject(HttpClient);

  private readonly url = `${API_BASE_URL}/api/users/agents`;

  /** Active agents only (assignment dropdown). */
  list(): Observable<Agent[]> { return this.http.get<Agent[]>(this.url); }
  /** Every agent account, including deactivated ones (management screen). */
  listAll(): Observable<ManagedAgent[]> { return this.http.get<ManagedAgent[]>(`${this.url}/all`); }
  create(input: { fullName: string; email: string; password: string }): Observable<ManagedAgent> {
    return this.http.post<ManagedAgent>(this.url, input);
  }
  update(id: string, input: { fullName: string; email: string }): Observable<ManagedAgent> {
    return this.http.put<ManagedAgent>(`${this.url}/${id}`, input);
  }
  setActive(id: string, active: boolean): Observable<ManagedAgent> {
    return this.http.patch<ManagedAgent>(`${this.url}/${id}/active`, { active });
  }
  resetPassword(id: string, password: string): Observable<void> {
    return this.http.put<void>(`${this.url}/${id}/password`, { password });
  }
}
