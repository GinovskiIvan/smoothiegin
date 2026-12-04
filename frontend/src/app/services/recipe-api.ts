import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { IngredientOption, Page, RecipeDetail, RecipeSummary, TagOption } from '../models/recipe';
import { RecipeQuery, toApiParams } from './recipe-query';

export const PAGE_SIZE = 12;

@Injectable({ providedIn: 'root' })
export class RecipeApi {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBase}/api`;

  list(query: RecipeQuery, size = PAGE_SIZE): Observable<Page<RecipeSummary>> {
    return this.http.get<Page<RecipeSummary>>(`${this.base}/recipes`, {
      params: toApiParams(query, size),
    });
  }

  get(slug: string): Observable<RecipeDetail> {
    return this.http.get<RecipeDetail>(`${this.base}/recipes/${encodeURIComponent(slug)}`);
  }

  tags(): Observable<TagOption[]> {
    return this.http.get<TagOption[]>(`${this.base}/tags`);
  }

  ingredients(): Observable<IngredientOption[]> {
    return this.http.get<IngredientOption[]>(`${this.base}/ingredients`);
  }
}
