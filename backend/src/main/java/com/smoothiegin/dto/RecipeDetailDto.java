package com.smoothiegin.dto;

import com.smoothiegin.model.RecipeType;

import java.time.Instant;
import java.util.List;

public record RecipeDetailDto(
        String slug,
        String name,
        RecipeType type,
        String description,
        String emoji,
        List<String> accent,
        int prepMinutes,
        int servings,
        String healthNote,
        List<IngredientLineDto> ingredients,
        List<String> steps,
        NutritionDto nutrition,
        List<TagDto> tags,
        List<SourceDto> sources,
        Instant createdAt,
        Instant updatedAt
) {
}
