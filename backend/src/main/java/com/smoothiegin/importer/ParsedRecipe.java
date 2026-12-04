package com.smoothiegin.importer;

import com.smoothiegin.model.RecipeType;

import java.math.BigDecimal;
import java.util.List;

/** A recipe from the dataset file that passed validation. */
public record ParsedRecipe(
        String slug,
        String name,
        RecipeType type,
        String description,
        int prepMinutes,
        int servings,
        List<Ingredient> ingredients,
        List<String> steps,
        Nutrition nutrition,
        String healthNote,
        List<String> tags,
        List<String> dietary,
        List<Source> sources,
        String emoji,
        List<String> accent
) {
    public record Ingredient(String name, BigDecimal quantity, String unit, String notes, String category) {
    }

    public record Nutrition(int calories, BigDecimal proteinG, BigDecimal carbsG, BigDecimal fatG,
                            BigDecimal fiberG, BigDecimal sugarG, boolean isEstimate) {
    }

    public record Source(String title, String url) {
    }
}
