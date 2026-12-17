package com.smoothiegin.planner;

import java.util.List;

/** Solver output: ordered slots, totals, and soft-constraint conflict notes. */
public record MealPlanResult(
        int days,
        int mealsPerDay,
        List<PlanSlot> slots,
        MacroTotals totals,
        List<String> conflictNotes
) {
    public MealPlanResult {
        slots = List.copyOf(slots);
        conflictNotes = List.copyOf(conflictNotes);
    }
}
