package com.smoothiegin.dto;

import java.util.List;

/** Response for {@code POST /api/meal-plans/generate}. */
public record MealPlanGenerateResponse(
        int days,
        int mealsPerDay,
        List<MealPlanSlotDto> slots,
        MealPlanTotalsDto totals,
        List<String> conflictNotes
) {
}
