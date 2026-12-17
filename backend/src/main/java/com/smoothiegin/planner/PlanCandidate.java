package com.smoothiegin.planner;

import com.smoothiegin.service.SearchTerms;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Catalogue recipe reduced to what the meal-plan solver needs. Ingredient names are matched
 * case-insensitively as substrings against exclusion terms, including singular/plural variants
 * (same idea as list {@code exclude} via {@link SearchTerms#variants}).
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

    /**
     * True when any ingredient name contains any exclusion term or its singular/plural variant
     * (case-insensitive substring).
     */
    public boolean matchesExclusion(List<String> exclusions) {
        if (exclusions == null || exclusions.isEmpty()) {
            return false;
        }
        for (String ingredient : ingredientNames) {
            String lower = ingredient.toLowerCase(Locale.ROOT);
            for (String term : exclusions) {
                if (term == null || term.isBlank()) {
                    continue;
                }
                for (String variant : SearchTerms.variants(term)) {
                    if (lower.contains(variant)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
