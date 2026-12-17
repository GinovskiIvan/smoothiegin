package com.smoothiegin.dto;

import java.util.List;

/** Body for {@code POST /api/meal-plans/generate}. Targets are per day. */
public record MealPlanGenerateRequest(
        Double proteinTargetG,
        Integer calorieTarget,
        List<String> excludeIngredients,
        Integer mealsPerDay,
        Integer days,
        Integer budgetCentsPerDay
) {
}
