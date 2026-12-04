package com.smoothiegin.dto;

import com.smoothiegin.model.RecipeType;

import java.math.BigDecimal;
import java.util.List;

public record RecipeSummaryDto(
        String slug,
        String name,
        RecipeType type,
        String description,
        String emoji,
        List<String> accent,
        int prepMinutes,
        int servings,
        Integer calories,
        BigDecimal proteinG,
        BigDecimal sugarG,
        List<String> mainIngredients,
        List<TagDto> tags
) {
}
