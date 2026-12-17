package com.smoothiegin.planner;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Hard bar for the meal-plan engine: exclusions never broken, soft tradeoffs documented,
 * macros summed from candidate nutrition.
 */
class MealPlanSolverTest {

    /**
     * Golden catalogue for soft-priority documentation.
     *
     * <ul>
     *   <li>{@code peanut-max} — highest protein, contains peanut (hard-excludable)</li>
     *   <li>{@code expensive-protein} — high protein, expensive, allergen-safe</li>
     *   <li>{@code cheap-mid} — moderate protein, cheap</li>
     *   <li>{@code cheap-low} — low protein, cheapest</li>
     * </ul>
     *
     * Soft order: protein → calories → variety → budget. When budget conflicts with protein,
     * protein wins and a budget conflict note is emitted.
     */
    static final PlanCandidate PEANUT_MAX = candidate("peanut-max", "Peanut Max", 40, 400,
            List.of("Natural peanut butter", "Banana"), 100);
    static final PlanCandidate EXPENSIVE_PROTEIN = candidate("expensive-protein", "Expensive Protein", 30, 350,
            List.of("Whey isolate", "Oat milk"), 500);
    static final PlanCandidate CHEAP_MID = candidate("cheap-mid", "Cheap Mid", 20, 280,
            List.of("Skyr", "Berries"), 50);
    static final PlanCandidate CHEAP_LOW = candidate("cheap-low", "Cheap Low", 5, 120,
            List.of("Cucumber", "Lemon"), 40);

    static final List<PlanCandidate> GOLDEN = List.of(PEANUT_MAX, EXPENSIVE_PROTEIN, CHEAP_MID, CHEAP_LOW);

    @Test
    void hardExclusionsNeverSelectMatchingRecipes() {
        MealPlanRequest request = new MealPlanRequest(90, 1000, List.of("peanut"), 3, 1, null);
        MealPlanResult result = MealPlanSolver.solve(request, GOLDEN);

        assertThat(result.slots()).isNotEmpty();
        assertThat(result.slots()).extracting(PlanSlot::slug).doesNotContain("peanut-max");
        for (PlanSlot slot : result.slots()) {
            PlanCandidate picked = GOLDEN.stream().filter(c -> c.slug().equals(slot.slug())).findFirst().orElseThrow();
            assertThat(picked.matchesExclusion(List.of("peanut"))).isFalse();
        }
    }

    @Test
    void hardExclusionsMatchPluralVariantsLikeListExclude() {
        PlanCandidate almondMilk = candidate("almond-cup", "Almond Cup", 8, 200,
                List.of("Unsweetened almond milk"), 100);
        PlanCandidate berrySafe = candidate("berry-safe", "Berry Safe", 7, 180,
                List.of("Mixed berries", "Oat milk"), 80);

        assertThat(almondMilk.matchesExclusion(List.of("almonds"))).isTrue();
        assertThat(berrySafe.matchesExclusion(List.of("almonds"))).isFalse();

        MealPlanRequest request = new MealPlanRequest(15, 400, List.of("almonds"), 2, 1, null);
        MealPlanResult result = MealPlanSolver.solve(request, List.of(almondMilk, berrySafe));
        assertThat(result.slots()).extracting(PlanSlot::slug).containsOnly("berry-safe");
    }

    @Test
    void calorieScorePrefersCloserMatchOverMassiveOvershoot() {
        // Protein already met by either pick; calories remaining 200.
        // High-cal would overshoot by 800; close-cal by 0. Soft calories must beat variety.
        PlanCandidate closeCal = candidate("close-cal", "Close Cal", 5, 200,
                List.of("Spinach"), 50);
        PlanCandidate hugeCal = candidate("huge-cal", "Huge Cal", 5, 1000,
                List.of("Banana"), 50);

        assertThat(MealPlanSolver.calorieDeviationAfter(200, 200)).isLessThan(
                MealPlanSolver.calorieDeviationAfter(200, 1000));

        MealPlanRequest request = new MealPlanRequest(5, 200, List.of(), 1, 1, null);
        MealPlanResult result = MealPlanSolver.solve(request, List.of(hugeCal, closeCal));
        assertThat(result.slots()).extracting(PlanSlot::slug).containsExactly("close-cal");
    }

    @Test
    void multiMealCaloriesUsePerSlotTargetNotFullDayRemaining() {
        // Tied protein; day target 600 kcal across 3 meals.
        // Without a slots-aware target, meal 1 would greedily pick day-dump (600 ≈ full remaining).
        // With remCalories/mealsLeft, balanced (200) matches the per-slot target.
        PlanCandidate dayDump = candidate("day-dump", "Day Dump", 5, 600,
                List.of("Banana"), 50);
        PlanCandidate balanced = candidate("balanced", "Balanced", 5, 200,
                List.of("Berries"), 50);

        assertThat(MealPlanSolver.calorieDeviationAfter(600, 200, 3))
                .isLessThan(MealPlanSolver.calorieDeviationAfter(600, 600, 3));

        MealPlanRequest request = new MealPlanRequest(5, 600, List.of(), 3, 1, null);
        MealPlanResult result = MealPlanSolver.solve(request, List.of(dayDump, balanced));

        assertThat(result.slots()).hasSize(3);
        assertThat(result.slots()).extracting(PlanSlot::slug).containsOnly("balanced");
        assertThat(result.totals().calories()).isEqualTo(600);
        assertThat(result.conflictNotes()).noneMatch(n -> n.startsWith("calories:"));
    }

    @Test
    void hardExclusionsLeaveEmptyPlanWhenNothingEligible() {
        PlanCandidate onlyPeanut = PEANUT_MAX;
        MealPlanRequest request = new MealPlanRequest(40, 400, List.of("peanut"), 1, 1, null);
        MealPlanResult result = MealPlanSolver.solve(request, List.of(onlyPeanut));

        assertThat(result.slots()).isEmpty();
        assertThat(result.conflictNotes())
                .containsExactly("No eligible recipes after applying hard ingredient exclusions.");
    }

    @Test
    void emptyCatalogueConflictMatchesFailureMode() {
        assertThat(MealPlanSolver.emptyCatalogueConflict(0, 0, List.of()))
                .isEqualTo("No recipes in the catalogue.");
        assertThat(MealPlanSolver.emptyCatalogueConflict(2, 0, List.of()))
                .isEqualTo("No recipes with usable nutrition in the catalogue.");
        assertThat(MealPlanSolver.emptyCatalogueConflict(2, 2, List.of("peanut")))
                .isEqualTo("No eligible recipes after applying hard ingredient exclusions.");

        MealPlanResult emptyCat = MealPlanSolver.solve(
                new MealPlanRequest(40, 400, List.of(), 1, 1, null), List.of());
        assertThat(emptyCat.conflictNotes()).containsExactly("No recipes in the catalogue.");
    }

    @Test
    void rejectsNullExcludeEntries() {
        java.util.ArrayList<String> withNull = new java.util.ArrayList<>();
        withNull.add("peanut");
        withNull.add(null);
        assertThatThrownBy(() -> new MealPlanRequest(40, 400, withNull, 1, 1, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("excludeIngredients must not contain null");
    }

    /**
     * Golden soft-conflict fixture: daily protein target 60 g, 2 meals, tight budget 100 cents.
     * Cheap mid × 2 = 40 g protein under target but within budget.
     * Expensive protein × 2 = 60 g protein on target but 1000 cents over budget.
     * Soft priority prefers protein over budget → expensive-protein twice + budget conflict note.
     */
    @Test
    void goldenSoftTradeoffPrefersProteinOverBudget() {
        MealPlanRequest request = new MealPlanRequest(60, 700, List.of("peanut"), 2, 1, 100);
        MealPlanResult result = MealPlanSolver.solve(request, GOLDEN);

        assertThat(result.slots()).hasSize(2);
        assertThat(result.slots()).extracting(PlanSlot::slug)
                .containsOnly("expensive-protein");
        assertThat(result.totals().proteinG()).isEqualTo(60.0);
        assertThat(result.totals().estimatedCostCents()).isGreaterThan(100);
        assertThat(result.conflictNotes()).anyMatch(n -> n.startsWith("budget:"));
        assertThat(result.conflictNotes()).noneMatch(n -> n.startsWith("protein:"));
    }

    @Test
    void planMacrosAreSumOfRecipeNutrition() {
        // Real nutrition numbers mirrored from sample-recipes.json peanut / berry / almond
        PlanCandidate peanut = candidate("peanut-power-smoothie", "Peanut Power", 35, 420,
                List.of("Natural peanut butter"), MealPlanSolver.estimateCostCents(4));
        PlanCandidate berry = candidate("berry-oat-smoothie", "Berry Oat", 7, 300,
                List.of("Mixed berries"), MealPlanSolver.estimateCostCents(5));
        PlanCandidate almond = candidate("almond-cacao-smoothie", "Almond Cacao", 8, 350,
                List.of("Almond butter"), MealPlanSolver.estimateCostCents(4));

        MealPlanRequest request = new MealPlanRequest(50, 1100, List.of(), 3, 1, null);
        MealPlanResult result = MealPlanSolver.solve(request, List.of(peanut, berry, almond));

        double expectedProtein = result.slots().stream().mapToDouble(PlanSlot::proteinG).sum();
        int expectedCalories = result.slots().stream().mapToInt(PlanSlot::calories).sum();
        assertThat(result.totals().proteinG()).isEqualTo(Math.round(expectedProtein * 10.0) / 10.0);
        assertThat(result.totals().calories()).isEqualTo(expectedCalories);
        assertThat(result.totals().slotCount()).isEqualTo(3);

        // Spot-check: every slot macro equals its catalogue recipe
        for (PlanSlot slot : result.slots()) {
            PlanCandidate source = List.of(peanut, berry, almond).stream()
                    .filter(c -> c.slug().equals(slot.slug())).findFirst().orElseThrow();
            assertThat(slot.proteinG()).isEqualTo(source.proteinG());
            assertThat(slot.calories()).isEqualTo(source.calories());
        }
    }

    @Test
    void rejectsInvalidTargets() {
        assertThatThrownBy(() -> MealPlanSolver.solve(
                new MealPlanRequest(0, 100, List.of(), 2, 1, null), GOLDEN))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("proteinTargetG");
    }

    @Test
    void estimateCostUsesIngredientCount() {
        assertThat(MealPlanSolver.estimateCostCents(0)).isEqualTo(75);
        assertThat(MealPlanSolver.estimateCostCents(4)).isEqualTo(300);
    }

    private static PlanCandidate candidate(String slug, String name, double protein, int calories,
                                           List<String> ingredients, int costCents) {
        return new PlanCandidate(slug.hashCode(), slug, name, protein, calories, ingredients, costCents);
    }
}
