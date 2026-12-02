import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRouteSnapshot, provideRouter, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { firstValueFrom, Observable } from 'rxjs';
import { API_BASE_URL } from './api-config';
import { authGuard, roleGuard } from './guards';

type GuardResult = boolean | UrlTree;

describe('route guards', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  function run(guard: typeof authGuard): Promise<GuardResult> {
    const result = TestBed.runInInjectionContext(() =>
      guard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot),
    ) as Observable<GuardResult>;
    return firstValueFrom(result);
  }

  it('redirects anonymous users to the login page', async () => {
    const result = run(authGuard);
    http.expectOne(`${API_BASE_URL}/api/auth/me`).flush({}, { status: 401, statusText: 'Unauthorized' });
    const tree = (await result) as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(tree)).toBe('/login');
  });

  it('allows an authenticated session', async () => {
    const result = run(authGuard);
    http.expectOne(`${API_BASE_URL}/api/auth/me`).flush({ id: '1', fullName: 'A', email: 'a@x.test', role: 'AGENT' });
    expect(await result).toBe(true);
  });

  it('sends an agent away from admin-only routes', async () => {
    const result = run(roleGuard('ADMIN'));
    http.expectOne(`${API_BASE_URL}/api/auth/me`).flush({ id: '1', fullName: 'A', email: 'a@x.test', role: 'AGENT' });
    const tree = (await result) as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(tree)).toBe('/dashboard');
  });

  it('lets an admin into admin-only routes', async () => {
    const result = run(roleGuard('ADMIN'));
    http.expectOne(`${API_BASE_URL}/api/auth/me`).flush({ id: '1', fullName: 'A', email: 'a@x.test', role: 'ADMIN' });
    expect(await result).toBe(true);
  });
});
