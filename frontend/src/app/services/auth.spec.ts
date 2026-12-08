import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AuthResponse } from '../models/auth';
import { Auth, authErrorMessage } from './auth';
import { AuthApi } from './auth-api';

describe('Auth service', () => {
  let auth: Auth;
  let api: {
    signup: ReturnType<typeof vi.fn>;
    login: ReturnType<typeof vi.fn>;
    me: ReturnType<typeof vi.fn>;
  };

  const response: AuthResponse = {
    token: 'jwt-token',
    user: {
      email: 'lifter@example.com',
      displayName: 'Lifter',
      dailyProteinGoal: null,
      dailyCalorieGoal: null,
    },
  };

  beforeEach(() => {
    localStorage.clear();
    api = {
      signup: vi.fn().mockReturnValue(of(response)),
      login: vi.fn().mockReturnValue(of(response)),
      me: vi.fn().mockReturnValue(of(response.user)),
    };
    TestBed.configureTestingModule({
      providers: [Auth, { provide: AuthApi, useValue: api }],
    });
    auth = TestBed.inject(Auth);
  });

  afterEach(() => localStorage.clear());

  it('stores the token and user on login', () => {
    auth.login({ email: 'lifter@example.com', password: 'password1' }).subscribe();
    expect(auth.isLoggedIn()).toBe(true);
    expect(auth.token()).toBe('jwt-token');
    expect(auth.user()?.displayName).toBe('Lifter');
    expect(localStorage.getItem('smoothiegin.auth.token')).toBe('jwt-token');
  });

  it('clears storage on logout', () => {
    auth.login({ email: 'lifter@example.com', password: 'password1' }).subscribe();
    auth.logout();
    expect(auth.isLoggedIn()).toBe(false);
    expect(auth.token()).toBeNull();
    expect(localStorage.getItem('smoothiegin.auth.token')).toBeNull();
  });

  it('maps auth errors for the form', () => {
    expect(authErrorMessage({ status: 401 })).toBe('Invalid email or password');
    expect(authErrorMessage({ error: { detail: 'email is required' } })).toBe('email is required');
  });
});
