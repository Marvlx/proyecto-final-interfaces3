import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';
import { API_URL } from '../config/api.config';
import { LoginResponse, Session } from '../models/auth.model';
import { AppRole } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly storageKey = 'genesis_session';
  private readonly sessionState = signal<Session | null>(this.loadSession());

  readonly session = this.sessionState.asReadonly();
  readonly isAuthenticated = computed(() => {
    const token = this.sessionState()?.token;
    return !!token && !this.isTokenExpired(token);
  });

  constructor(
    private http: HttpClient,
    private router: Router,
  ) {}

  login(dni: string, password: string): Observable<Session> {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, { dni, password }).pipe(
      map((response) => ({
        id: response.usuario.id_usuario,
        dni: response.usuario.dni,
        name: `${response.usuario.nombre} ${response.usuario.apellido}`,
        position: this.roleLabel(response.usuario.rol),
        role: response.usuario.rol,
        token: response.token,
      })),
      tap((session) => {
        localStorage.setItem(this.storageKey, JSON.stringify(session));
        this.sessionState.set(session);
      }),
    );
  }

  logout(): void {
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem(this.storageKey);
    }
    this.sessionState.set(null);
    this.router.navigate(['/login']);
  }

  hasRole(roles: AppRole[]): boolean {
    const session = this.sessionState();
    return !!session && roles.includes(session.role);
  }

  getToken(): string | null {
    const token = this.sessionState()?.token;
    return token && !this.isTokenExpired(token) ? token : null;
  }

  private loadSession(): Session | null {
    if (typeof localStorage === 'undefined') return null;
    const stored = localStorage.getItem(this.storageKey);
    if (!stored) return null;

    try {
      const session = JSON.parse(stored) as Session;
      if (this.isTokenExpired(session.token)) {
        localStorage.removeItem(this.storageKey);
        return null;
      }
      return session;
    } catch {
      localStorage.removeItem(this.storageKey);
      return null;
    }
  }

  private isTokenExpired(token: string): boolean {
    try {
      const encodedPayload = token.split('.')[1];
      if (!encodedPayload) return true;

      const base64 = encodedPayload.replace(/-/g, '+').replace(/_/g, '/');
      const paddedBase64 = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=');
      const payload = JSON.parse(atob(paddedBase64)) as { exp?: number };
      return !payload.exp || payload.exp * 1000 <= Date.now();
    } catch {
      return true;
    }
  }

  private roleLabel(role: AppRole): string {
    return role === 'admin' ? 'Administrador' : role === 'profesor' ? 'Profesor' : 'Estudiante';
  }
}
