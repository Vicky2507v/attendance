import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  email: string;
  password: string;
  role: 'ADMIN' | 'TEACHER' | 'STUDENT';
  invitationCode: string;
  studentId?: number | null;
  teacherId?: number | null;
}

export interface AuthResponse {
  token: string;
  email?: string;
  role?: string;
  name?: string;
}

export interface DecodedUser {
  email: string;
  role: string;
  name?: string;
  exp?: number;
}

const TOKEN_KEY = 'attendflow_jwt';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly _token = signal<string | null>(this.readStoredToken());

  readonly token = this._token.asReadonly();
  readonly user = computed<DecodedUser | null>(() => {
    const t = this._token();
    return t ? this.decodeToken(t) : null;
  });
  readonly isAuthenticated = computed(() => {
    const u = this.user();
    if (!u) return false;
    if (u.exp && Date.now() >= u.exp * 1000) {
      return false;
    }
    return true;
  });
  readonly userRole = computed(() => this.user()?.role ?? 'USER');

  login(payload: LoginPayload): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/login`, payload).pipe(
      tap((res) => {
        if (res?.token) {
          this.setToken(res.token);
        }
      })
    );
  }

  register(payload: RegisterPayload): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_BASE_URL}/auth/register`, payload).pipe(
      tap((res) => {
        if (res?.token) {
          this.setToken(res.token);
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    this._token.set(null);
    this.router.navigate(['/login']);
  }

  private setToken(token: string): void {
    localStorage.setItem(TOKEN_KEY, token);
    this._token.set(token);
  }

  private readStoredToken(): string | null {
    try {
      return localStorage.getItem(TOKEN_KEY);
    } catch {
      return null;
    }
  }

  private decodeToken(token: string): DecodedUser | null {
    try {
      const payloadPart = token.split('.')[1];
      if (!payloadPart) return null;
      const base64 = payloadPart.replace(/-/g, '+').replace(/_/g, '/');
      const json = decodeURIComponent(
        atob(base64)
          .split('')
          .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      const parsed = JSON.parse(json);
      const rawRole = parsed.role || parsed.roles?.[0] || parsed.authorities?.[0] || 'USER';
      const normalizedRole = String(rawRole).replace(/^ROLE_/, '').toUpperCase();
      return {
        email: parsed.sub || parsed.email || '',
        role: normalizedRole,
        name: parsed.name || parsed.sub || 'User',
        exp: parsed.exp,
      };
    } catch {
      return null;
    }
  }
}
