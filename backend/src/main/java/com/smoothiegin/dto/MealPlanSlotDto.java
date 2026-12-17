package com.smoothiegin.dto;

/** One assigned drink in a generated meal plan. */
public record MealPlanSlotDto(
        int day,
        int mealIndex,
        long recipeId,
        String slug,
        String name,
        double proteinG,
        int calories,
        int estimatedCostCents
) {
}
