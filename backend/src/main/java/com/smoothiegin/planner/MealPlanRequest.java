package com.smoothiegin.planner;

import java.util.List;
import java.util.Objects;

/** Inputs for {@link MealPlanSolver}. Targets are per calendar day. */
public record MealPlanRequest(
        double proteinTargetG,
        int calorieTarget,
        List<String> excludeIngredients,
        int mealsPerDay,
        int days,
        Integer budgetCentsPerDay
) {
    public MealPlanRequest {
        if (excludeIngredients == null) {
            excludeIngredients = List.of();
        } else if (excludeIngredients.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("excludeIngredients must not contain null entries");
        } else {
            excludeIngredients = List.copyOf(excludeIngredients);
        }
    }

    public static final int MIN_MEALS = 1;
    public static final int MAX_MEALS = 8;
    public static final int MIN_DAYS = 1;
    public static final int MAX_DAYS = 14;

    public void validate() {
        if (proteinTargetG <= 0) {
            throw new IllegalArgumentException("proteinTargetG must be greater than 0");
        }
        if (calorieTarget <= 0) {
            throw new IllegalArgumentException("calorieTarget must be greater than 0");
        }
        if (mealsPerDay < MIN_MEALS || mealsPerDay > MAX_MEALS) {
            throw new IllegalArgumentException(
                    "mealsPerDay must be between " + MIN_MEALS + " and " + MAX_MEALS);
        }
        if (days < MIN_DAYS || days > MAX_DAYS) {
            throw new IllegalArgumentException("days must be between " + MIN_DAYS + " and " + MAX_DAYS);
        }
        if (budgetCentsPerDay != null && budgetCentsPerDay < 0) {
            throw new IllegalArgumentException("budgetCentsPerDay must not be negative");
        }
        Objects.requireNonNull(excludeIngredients);
    }
}
