import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    localStorage.clear();
  });

  it('maps the backend response and stores the session', () => {
    const token = tokenWithExpiration(Date.now() + 60_000);

    service.login('12345678', 'Admin123').subscribe((session) => {
      expect(session.role).toBe('admin');
      expect(session.name).toBe('Maria Torres');
    });

    const request = http.expectOne('/api/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush({
      token,
      usuario: {
        id_usuario: 1,
        dni: '12345678',
        nombre: 'Maria',
        apellido: 'Torres',
        rol: 'admin',
      },
    });

    expect(service.isAuthenticated()).toBe(true);
    expect(service.getToken()).toBe(token);
    expect(JSON.parse(localStorage.getItem('genesis_session') ?? '{}').dni).toBe('12345678');
  });

  it('does not expose an expired token', () => {
    service.login('12345678', 'Admin123').subscribe();
    http.expectOne('/api/auth/login').flush({
      token: tokenWithExpiration(Date.now() - 60_000),
      usuario: {
        id_usuario: 1,
        dni: '12345678',
        nombre: 'Maria',
        apellido: 'Torres',
        rol: 'admin',
      },
    });

    expect(service.isAuthenticated()).toBe(false);
    expect(service.getToken()).toBeNull();
  });
});

function tokenWithExpiration(expiration: number): string {
  const payload = btoa(JSON.stringify({ exp: Math.floor(expiration / 1000) }))
    .replace(/=/g, '')
    .replace(/\+/g, '-')
    .replace(/\//g, '_');
  return `header.${payload}.signature`;
}
