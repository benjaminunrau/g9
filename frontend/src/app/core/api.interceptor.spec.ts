import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { API_BASE_URL } from './api-config';
import { apiInterceptor } from './api.interceptor';

describe('apiInterceptor', () => {
  let http: HttpClient;
  let controller: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([apiInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpClient);
    controller = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    document.cookie = 'XSRF-TOKEN=; expires=Thu, 01 Jan 1970 00:00:00 GMT';
    controller.verify();
  });

  it('sends credentials with API requests', () => {
    http.get(`${API_BASE_URL}/api/properties`).subscribe();
    expect(controller.expectOne(`${API_BASE_URL}/api/properties`).request.withCredentials).toBe(true);
  });

  it('adds the CSRF header to mutating requests', () => {
    document.cookie = 'XSRF-TOKEN=abc123';
    http.post(`${API_BASE_URL}/api/clients`, {}).subscribe();
    expect(controller.expectOne(`${API_BASE_URL}/api/clients`).request.headers.get('X-XSRF-TOKEN')).toBe('abc123');
  });

  it('redirects to login when the session expired', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    http.get(`${API_BASE_URL}/api/properties`).subscribe({ error: () => undefined });
    controller.expectOne(`${API_BASE_URL}/api/properties`).flush({}, { status: 401, statusText: 'Unauthorized' });
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });
});
