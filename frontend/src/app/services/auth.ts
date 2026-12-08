import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, of, tap, throwError } from 'rxjs';
import { AuthResponse, LoginRequest, SignupRequest, UserProfile } from '../models/auth';
import { AuthApi } from './auth-api';

const TOKEN_KEY = 'smoothiegin.auth.token';
const USER_KEY = 'smoothiegin.auth.user';

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly api = inject(AuthApi);

  private readonly tokenState = signal<string | null>(readToken());
  private readonly userState = signal<UserProfile | null>(readUser());

  readonly token = this.tokenState.asReadonly();
  readonly user = this.userState.asReadonly();
  readonly isLoggedIn = computed(() => !!this.tokenState());

  signup(request: SignupRequest): Observable<AuthResponse> {
    return this.api.signup(request).pipe(tap((res) => this.persist(res)));
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.api.login(request).pipe(tap((res) => this.persist(res)));
  }

  logout(): void {
    this.tokenState.set(null);
    this.userState.set(null);
    try {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
    } catch {
      /* ignore quota / private mode */
    }
  }

  setUser(user: UserProfile): void {
    this.userState.set(user);
    try {
      localStorage.setItem(USER_KEY, JSON.stringify(user));
    } catch {
      /* ignore */
    }
  }

  refreshProfile(): Observable<UserProfile | null> {
    if (!this.tokenState()) {
      return of(null);
    }
    return this.api.me().pipe(
      tap((user) => this.setUser(user)),
      catchError(() => {
        this.logout();
        return of(null);
      }),
    );
  }

  private persist(res: AuthResponse): void {
    this.tokenState.set(res.token);
    this.userState.set(res.user);
    try {
      localStorage.setItem(TOKEN_KEY, res.token);
      localStorage.setItem(USER_KEY, JSON.stringify(res.user));
    } catch {
      /* ignore */
    }
  }
}

function readToken(): string | null {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

function readUser(): UserProfile | null {
  try {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) {
      return null;
    }
    const parsed = JSON.parse(raw) as UserProfile;
    if (!parsed || typeof parsed.email !== 'string' || typeof parsed.displayName !== 'string') {
      return null;
    }
    return parsed;
  } catch {
    return null;
  }
}

/** Pure helper for tests: map API problem detail to a short message. */
export function authErrorMessage(err: {
  error?: { detail?: string; title?: string };
  status?: number;
}): string {
  const detail = err.error?.detail || err.error?.title;
  if (detail) {
    return detail;
  }
  if (err.status === 401) {
    return 'Invalid email or password';
  }
  return 'Something went wrong. Please try again.';
}

export function mapAuthError(err: unknown): Observable<never> {
  return throwError(() => err);
}

export function toAuthMessage(err: unknown): string {
  return authErrorMessage(
    (err ?? {}) as { error?: { detail?: string; title?: string }; status?: number },
  );
}
