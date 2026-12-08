import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  AuthResponse,
  LoginRequest,
  SignupRequest,
  UpdateProfileRequest,
  UserProfile,
} from '../models/auth';
import { RecipeSummary } from '../models/recipe';

@Injectable({ providedIn: 'root' })
export class AuthApi {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBase}/api`;

  signup(body: SignupRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/auth/signup`, body);
  }

  login(body: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/auth/login`, body);
  }

  me(): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${this.base}/me`);
  }

  updateProfile(body: UpdateProfileRequest): Observable<UserProfile> {
    return this.http.put<UserProfile>(`${this.base}/me`, body);
  }

  favorites(): Observable<RecipeSummary[]> {
    return this.http.get<RecipeSummary[]>(`${this.base}/me/favorites`);
  }

  addFavorite(slug: string): Observable<void> {
    return this.http.post<void>(`${this.base}/me/favorites/${encodeURIComponent(slug)}`, null);
  }

  removeFavorite(slug: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/me/favorites/${encodeURIComponent(slug)}`);
  }
}
