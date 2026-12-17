package com.smoothiegin.planner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Deterministic greedy meal-plan / macro optimiser over a catalogue of drink recipes.
 *
 * <p><b>Hard constraints</b> (never violated): recipes whose ingredient names match any exclusion
 * term are removed before selection. Recipes without usable nutrition are skipped.
 *
 * <p><b>Soft goals</b>, fixed priority when the catalogue cannot satisfy everything:
 * protein → calories → variety → budget. Missed soft goals are listed in {@code conflictNotes};
 * the plan still returns the best feasible assignment under that priority.
 *
 * <p>Selection is slot-by-slot: for each day and meal, pick the eligible candidate with the best
 * lexicographic score (protein shortfall, calorie deviation vs remaining-slots-aware slot target,
 * prior usage, cost, slug).
 */
public final class MealPlanSolver {

    /** Cents charged per ingredient line when estimating recipe cost. */
    public static final int CENTS_PER_INGREDIENT = 75;

    private static final double PROTEIN_TOLERANCE_G = 0.5;
    private static final int CALORIE_ABS_TOLERANCE = 40;

    private MealPlanSolver() {
    }

    public static int estimateCostCents(int ingredientCount) {
        return Math.max(1, ingredientCount) * CENTS_PER_INGREDIENT;
    }

    public static MealPlanResult solve(MealPlanRequest request, List<PlanCandidate> catalogue) {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(catalogue, "catalogue");
        request.validate();

        List<String> exclusions = normalizeExclusions(request.excludeIngredients());
        List<PlanCandidate> withNutrition = catalogue.stream()
                .filter(c -> c.proteinG() >= 0 && c.calories() >= 0)
                .toList();
        List<PlanCandidate> eligible = withNutrition.stream()
                .filter(c -> !c.matchesExclusion(exclusions))
                .sorted(Comparator.comparing(PlanCandidate::slug))
                .toList();

        List<String> conflicts = new ArrayList<>();
        if (eligible.isEmpty()) {
            conflicts.add(emptyCatalogueConflict(catalogue.size(), withNutrition.size(), exclusions));
            return new MealPlanResult(request.days(), request.mealsPerDay(), List.of(),
                    new MacroTotals(0, 0, 0, 0), conflicts);
        }

        Map<String, Integer> usage = new HashMap<>();
        List<PlanSlot> slots = new ArrayList<>();

        for (int day = 1; day <= request.days(); day++) {
            double remProtein = request.proteinTargetG();
            int remCalories = request.calorieTarget();

            for (int meal = 1; meal <= request.mealsPerDay(); meal++) {
                int mealsLeft = request.mealsPerDay() - meal + 1;
                PlanCandidate pick = pickBest(eligible, remProtein, remCalories, mealsLeft, usage,
                        request.budgetCentsPerDay());
                usage.merge(pick.slug(), 1, Integer::sum);
                slots.add(new PlanSlot(day, meal, pick.recipeId(), pick.slug(), pick.name(),
                        pick.proteinG(), pick.calories(), pick.estimatedCostCents()));
                remProtein = Math.max(0, remProtein - pick.proteinG());
                remCalories -= pick.calories();
            }
        }

        MacroTotals totals = sum(slots);
        conflicts.addAll(softConflicts(request, slots, totals, eligible.size()));
        return new MealPlanResult(request.days(), request.mealsPerDay(), slots, totals, conflicts);
    }

    private static PlanCandidate pickBest(List<PlanCandidate> eligible, double remProtein, int remCalories,
                                          int mealsLeft, Map<String, Integer> usage, Integer budgetCentsPerDay) {
        return eligible.stream()
                .min(Comparator
                        .comparingDouble((PlanCandidate c) -> proteinShortfallAfter(remProtein, c.proteinG()))
                        .thenComparingDouble(c -> calorieDeviationAfter(remCalories, c.calories(), mealsLeft))
                        .thenComparingInt(c -> usage.getOrDefault(c.slug(), 0))
                        .thenComparingInt(c -> budgetCentsPerDay == null ? 0 : c.estimatedCostCents())
                        .thenComparing(PlanCandidate::slug))
                .orElseThrow();
    }

    /** Remaining protein shortfall after assigning this recipe (lower is better). */
    static double proteinShortfallAfter(double remProtein, double recipeProtein) {
        return Math.max(0, remProtein - recipeProtein);
    }

    /**
     * Absolute calorie miss versus a remaining-slots-aware slot target (lower is better).
     * Compares each recipe to {@code remCalories / mealsLeft}, not the full remaining day budget,
     * so multi-meal days do not front-load the whole day's calories into meal 1.
     * When already over budget ({@code remCalories <= 0}), prefers lower-calorie recipes.
     */
    static double calorieDeviationAfter(int remCalories, int recipeCalories, int mealsLeft) {
        int slots = Math.max(1, mealsLeft);
        if (remCalories <= 0) {
            return recipeCalories;
        }
        double slotTarget = remCalories / (double) slots;
        return Math.abs(slotTarget - recipeCalories);
    }

    /** Single-meal convenience for tests and call sites with one remaining slot. */
    static double calorieDeviationAfter(int remCalories, int recipeCalories) {
        return calorieDeviationAfter(remCalories, recipeCalories, 1);
    }

    static String emptyCatalogueConflict(int catalogueSize, int withNutritionCount, List<String> exclusions) {
        if (catalogueSize == 0) {
            return "No recipes in the catalogue.";
        }
        if (withNutritionCount == 0) {
            return "No recipes with usable nutrition in the catalogue.";
        }
        if (!exclusions.isEmpty()) {
            return "No eligible recipes after applying hard ingredient exclusions.";
        }
        return "No eligible recipes available.";
    }

    private static MacroTotals sum(List<PlanSlot> slots) {
        double protein = 0;
        int calories = 0;
        int cost = 0;
        for (PlanSlot slot : slots) {
            protein += slot.proteinG();
            calories += slot.calories();
            cost += slot.estimatedCostCents();
        }
        return new MacroTotals(round1(protein), calories, cost, slots.size());
    }

    private static List<String> softConflicts(MealPlanRequest request, List<PlanSlot> slots,
                                              MacroTotals totals, int eligibleCount) {
        List<String> notes = new ArrayList<>();
        // Soft priority order for reporting: protein → calories → variety → budget
        double proteinTargetPlan = request.proteinTargetG() * request.days();
        int calorieTargetPlan = request.calorieTarget() * request.days();

        if (totals.proteinG() + PROTEIN_TOLERANCE_G < proteinTargetPlan) {
            notes.add(String.format(Locale.ROOT,
                    "protein: plan totals %.1fg across %d day(s); target was %.1fg/day (%.1fg total).",
                    totals.proteinG(), request.days(), request.proteinTargetG(), proteinTargetPlan));
        }

        int calorieGap = Math.abs(totals.calories() - calorieTargetPlan);
        int calorieTol = Math.max(CALORIE_ABS_TOLERANCE * request.days(),
                (int) Math.round(0.08 * calorieTargetPlan));
        if (calorieGap > calorieTol) {
            notes.add(String.format(Locale.ROOT,
                    "calories: plan totals %d kcal across %d day(s); target was %d kcal/day (%d total).",
                    totals.calories(), request.days(), request.calorieTarget(), calorieTargetPlan));
        }

        boolean hasRepeat = usageMax(slots) > 1;
        int slotCount = slots.size();
        if (hasRepeat && eligibleCount >= slotCount) {
            notes.add("variety: plan repeats recipes even though enough distinct eligible recipes exist.");
        } else if (hasRepeat && eligibleCount > 1 && eligibleCount < slotCount) {
            notes.add("variety: plan repeats recipes because fewer eligible recipes than slots.");
        }

        if (request.budgetCentsPerDay() != null) {
            int budgetTotal = request.budgetCentsPerDay() * request.days();
            if (totals.estimatedCostCents() > budgetTotal) {
                notes.add(String.format(Locale.ROOT,
                        "budget: estimated cost %d cents exceeds budget %d cents (%d/day × %d day(s)); "
                                + "higher soft goals (protein → calories → variety) were preferred over budget.",
                        totals.estimatedCostCents(), budgetTotal, request.budgetCentsPerDay(), request.days()));
            }
        }

        return notes;
    }

    private static int usageMax(List<PlanSlot> slots) {
        Map<String, Integer> counts = new HashMap<>();
        int max = 0;
        for (PlanSlot slot : slots) {
            int n = counts.merge(slot.slug(), 1, Integer::sum);
            if (n > max) {
                max = n;
            }
        }
        return max;
    }

    private static List<String> normalizeExclusions(List<String> raw) {
        List<String> out = new ArrayList<>();
        for (String term : raw) {
            if (term != null && !term.isBlank()) {
                out.add(term.trim().toLowerCase(Locale.ROOT));
            }
        }
        return List.copyOf(out);
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
