import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { MealPlanGenerateResponse } from '../../models/meal-plan';
import { MealPlanApi } from '../../services/meal-plan-api';

@Component({
  selector: 'app-meal-plan',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './meal-plan.html',
  styleUrl: './meal-plan.scss',
})
export class MealPlanPage {
  private readonly api = inject(MealPlanApi);

  proteinTargetG = 80;
  calorieTarget = 600;
  mealsPerDay = 3;
  days = 1;
  excludeText = '';
  budgetCentsPerDay: number | null = null;

  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly plan = signal<MealPlanGenerateResponse | null>(null);

  generate(): void {
    this.loading.set(true);
    this.error.set(null);
    const exclude = this.excludeText
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean);

    this.api
      .generate({
        proteinTargetG: Number(this.proteinTargetG),
        calorieTarget: Number(this.calorieTarget),
        mealsPerDay: Number(this.mealsPerDay),
        days: Number(this.days),
        excludeIngredients: exclude.length ? exclude : undefined,
        budgetCentsPerDay:
          this.budgetCentsPerDay == null ? undefined : Number(this.budgetCentsPerDay),
      })
      .subscribe({
        next: (response) => {
          this.plan.set(response);
          this.loading.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.plan.set(null);
          this.error.set(this.toMessage(err));
        },
      });
  }

  private toMessage(err: HttpErrorResponse): string {
    const detail = err.error?.detail;
    if (typeof detail === 'string' && detail.trim()) {
      return detail;
    }
    if (err.status === 0) {
      return 'Could not reach the API. Is the backend running?';
    }
    return 'Could not generate a plan. Check your targets and try again.';
  }
}
