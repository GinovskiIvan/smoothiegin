import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { MealPlanGenerateRequest, MealPlanGenerateResponse } from '../models/meal-plan';

@Injectable({ providedIn: 'root' })
export class MealPlanApi {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBase}/api`;

  generate(body: MealPlanGenerateRequest): Observable<MealPlanGenerateResponse> {
    return this.http.post<MealPlanGenerateResponse>(`${this.base}/meal-plans/generate`, body);
  }
}
