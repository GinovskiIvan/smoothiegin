package com.smoothiegin.planner;

/** Aggregate macros (and optional cost) over the whole plan. */
public record MacroTotals(double proteinG, int calories, int estimatedCostCents, int slotCount) {
}
