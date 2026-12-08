import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { Component } from '@angular/core';
import { Auth } from '../services/auth';
import { Favorites } from '../services/favorites';
import { authInterceptor, isAuthCredentialRequest, isGuardedAppUrl } from './auth.interceptor';

@Component({ standalone: true, template: '' })
class Blank {}

describe('authInterceptor helpers', () => {
  it('detects login and signup credential requests', () => {
    expect(isAuthCredentialRequest('/api/auth/login')).toBe(true);
    expect(isAuthCredentialRequest('/api/auth/signup')).toBe(true);
    expect(isAuthCredentialRequest('/api/me')).toBe(false);
    expect(isAuthCredentialRequest('/api/me/favorites')).toBe(false);
  });

  it('detects guarded app URLs', () => {
    expect(isGuardedAppUrl('/profile')).toBe(true);
    expect(isGuardedAppUrl('/favorites')).toBe(true);
    expect(isGuardedAppUrl('/favorites?x=1')).toBe(true);
    expect(isGuardedAppUrl('/recipes')).toBe(false);
    expect(isGuardedAppUrl('/login')).toBe(false);
  });
});

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let router: Router;
  let logout: ReturnType<typeof vi.fn>;
  let resetFavorites: ReturnType<typeof vi.fn>;
  const token = signal<string | null>('stale-token');

  beforeEach(() => {
    logout = vi.fn(() => token.set(null));
    resetFavorites = vi.fn();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'login', component: Blank },
          { path: 'profile', component: Blank },
          { path: 'favorites', component: Blank },
          { path: 'recipes', component: Blank },
        ]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        {
          provide: Auth,
          useValue: {
            token: token.asReadonly(),
            logout,
          },
        },
        {
          provide: Favorites,
          useValue: { reset: resetFavorites },
        },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    token.set('stale-token');
  });

  afterEach(() => httpMock.verify());

  it('attaches the Bearer token to API requests', () => {
    http.get('/api/me').subscribe({ error: () => undefined });
    const req = httpMock.expectOne('/api/me');
    expect(req.request.headers.get('Authorization')).toBe('Bearer stale-token');
    req.flush({
      email: 'a@b.co',
      displayName: 'A',
      dailyProteinGoal: null,
      dailyCalorieGoal: null,
    });
  });

  it('clears the session on 401 from /api/me and redirects from a guarded route', async () => {
    await router.navigateByUrl('/profile');
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    let failed = false;
    http.get('/api/me').subscribe({
      error: () => {
        failed = true;
      },
    });
    httpMock
      .expectOne('/api/me')
      .flush({ detail: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
    expect(failed).toBe(true);
    expect(logout).toHaveBeenCalled();
    expect(resetFavorites).toHaveBeenCalled();
    expect(navigate).toHaveBeenCalledWith(['/login'], {
      queryParams: { returnUrl: '/profile' },
    });
  });

  it('clears the session on 401 from favorites without redirecting on a public page', async () => {
    await router.navigateByUrl('/recipes');
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    http.delete('/api/me/favorites/peanut-power').subscribe({ error: () => undefined });
    httpMock
      .expectOne('/api/me/favorites/peanut-power')
      .flush({ detail: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });
    expect(logout).toHaveBeenCalled();
    expect(resetFavorites).toHaveBeenCalled();
    expect(navigate).not.toHaveBeenCalled();
  });

  it('does not clear the session on login 401', async () => {
    await router.navigateByUrl('/login');
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    http.post('/api/auth/login', { email: 'a@b.co', password: 'wrong' }).subscribe({
      error: () => undefined,
    });
    httpMock
      .expectOne('/api/auth/login')
      .flush({ detail: 'Invalid email or password' }, { status: 401, statusText: 'Unauthorized' });
    expect(logout).not.toHaveBeenCalled();
    expect(resetFavorites).not.toHaveBeenCalled();
    expect(navigate).not.toHaveBeenCalled();
  });
});
