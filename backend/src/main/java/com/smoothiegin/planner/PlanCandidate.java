package com.smoothiegin.planner;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Catalogue recipe reduced to what the meal-plan solver needs. Ingredient names are matched
 * case-insensitively as substrings against exclusion terms (same idea as list {@code exclude}).
 */
public record PlanCandidate(
        long recipeId,
        String slug,
        String name,
        double proteinG,
        int calories,
        List<String> ingredientNames,
        int estimatedCostCents
) {
    public PlanCandidate {
        Objects.requireNonNull(slug, "slug");
        Objects.requireNonNull(name, "name");
        ingredientNames = List.copyOf(ingredientNames == null ? List.of() : ingredientNames);
    }

    /** True when any ingredient name contains any exclusion term (case-insensitive substring). */
    public boolean matchesExclusion(List<String> exclusions) {
        if (exclusions == null || exclusions.isEmpty()) {
            return false;
        }
        for (String ingredient : ingredientNames) {
            String lower = ingredient.toLowerCase(Locale.ROOT);
            for (String term : exclusions) {
                if (term != null && !term.isBlank() && lower.contains(term.toLowerCase(Locale.ROOT).trim())) {
                    return true;
                }
            }
        }
        return false;
    }
}
