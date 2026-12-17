package com.smoothiegin.dto;

/** Aggregate macros over the generated plan. */
public record MealPlanTotalsDto(double proteinG, int calories, int estimatedCostCents, int slotCount) {
}
