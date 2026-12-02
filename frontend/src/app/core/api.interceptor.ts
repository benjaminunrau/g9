import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { AuthService } from './auth.service';

const SAFE_METHODS = ['GET', 'HEAD', 'OPTIONS'];
const AUTH_PROBES = ['/api/auth/login', '/api/auth/me'];

function readCookie(name: string): string | null {
  const match = document.cookie.split('; ').find((entry) => entry.startsWith(`${name}=`));
  return match ? decodeURIComponent(match.substring(name.length + 1)) : null;
}

/** Sends the session cookie and CSRF header with every API request; handles expired sessions. */
export const apiInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith(API_BASE_URL)) {
    return next(request);
  }

  const auth = inject(AuthService);
  const router = inject(Router);

  let apiRequest = request.clone({ withCredentials: true });
  if (!SAFE_METHODS.includes(request.method)) {
    const token = readCookie('XSRF-TOKEN');
    if (token) {
      apiRequest = apiRequest.clone({ setHeaders: { 'X-XSRF-TOKEN': token } });
    }
  }

  return next(apiRequest).pipe(
    catchError((error: unknown) => {
      const isProbe = AUTH_PROBES.some((path) => request.url.endsWith(path));
      if (error instanceof HttpErrorResponse && error.status === 401 && !isProbe) {
        auth.clear();
        void router.navigate(['/login']);
      }
      return throwError(() => error);
    }),
  );
};
