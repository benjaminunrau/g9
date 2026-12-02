import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { catchError, map, Observable, of, switchMap, tap } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { AuthUser, Role } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private restored = false;

  readonly user = signal<AuthUser | null>(null);

  isAdmin(): boolean {
    return this.user()?.role === 'ADMIN';
  }

  hasRole(role: Role): boolean {
    return this.user()?.role === role;
  }

  /** Restores the server session once (page reload); later calls reuse the known state. */
  ensureSession(): Observable<AuthUser | null> {
    if (this.restored) {
      return of(this.user());
    }
    return this.http.get<AuthUser>(`${API_BASE_URL}/api/auth/me`).pipe(
      catchError(() => of(null)),
      tap((user) => {
        this.restored = true;
        this.user.set(user);
      }),
    );
  }

  login(email: string, password: string): Observable<AuthUser> {
    // The CSRF endpoint sets the XSRF-TOKEN cookie required by the login POST.
    return this.http.get<void>(`${API_BASE_URL}/api/auth/csrf`).pipe(
      switchMap(() => this.http.post<AuthUser>(`${API_BASE_URL}/api/auth/login`, { email, password })),
      tap((user) => {
        this.restored = true;
        this.user.set(user);
      }),
    );
  }

  logout(): Observable<boolean> {
    return this.http.post<void>(`${API_BASE_URL}/api/auth/logout`, null).pipe(
      map(() => true),
      catchError(() => of(true)),
      tap(() => this.clear()),
    );
  }

  clear(): void {
    this.restored = true;
    this.user.set(null);
  }
}
