package com.smoothiegin.planner;

/** One assigned drink in the generated plan (1-based day and meal index). */
public record PlanSlot(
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
