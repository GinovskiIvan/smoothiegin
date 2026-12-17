/** Mirrors backend MealPlanGenerateRequest / Response DTOs. */
export interface MealPlanGenerateRequest {
  proteinTargetG: number;
  calorieTarget: number;
  excludeIngredients?: string[];
  mealsPerDay: number;
  days: number;
  budgetCentsPerDay?: number | null;
}

export interface MealPlanSlot {
  day: number;
  mealIndex: number;
  recipeId: number;
  slug: string;
  name: string;
  proteinG: number;
  calories: number;
  estimatedCostCents: number;
}

export interface MealPlanTotals {
  proteinG: number;
  calories: number;
  estimatedCostCents: number;
  slotCount: number;
}

export interface MealPlanGenerateResponse {
  days: number;
  mealsPerDay: number;
  slots: MealPlanSlot[];
  totals: MealPlanTotals;
  conflictNotes: string[];
}
