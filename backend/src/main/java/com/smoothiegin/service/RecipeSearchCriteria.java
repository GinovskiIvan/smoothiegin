package com.smoothiegin.service;

import com.smoothiegin.model.RecipeType;

import java.util.List;

/**
 * Filters for the recipe list. Within {@code dietary} and {@code tags} every value must match
 * (vegan AND nut-free); within {@code goals} any goal may match (energy OR immunity). {@code include} requires every
 * ingredient term, {@code exclude} rejects recipes containing any of its terms. Null means "no filter".
 */
public record RecipeSearchCriteria(
        String query,
        RecipeType type,
        List<String> dietary,
        List<String> goals,
        List<String> tags,
        List<String> include,
        List<String> exclude,
        Integer maxPrepMinutes,
        Integer minCalories,
        Integer maxCalories,
        RecipeSort sort,
        int page,
        int size
) {
    public static final int DEFAULT_SIZE = 12;
    public static final int MAX_SIZE = 60;

    public RecipeSearchCriteria {
        dietary = dietary == null ? List.of() : List.copyOf(dietary);
        goals = goals == null ? List.of() : List.copyOf(goals);
        tags = tags == null ? List.of() : List.copyOf(tags);
        include = include == null ? List.of() : List.copyOf(include);
        exclude = exclude == null ? List.of() : List.copyOf(exclude);
        sort = sort == null ? RecipeSort.DEFAULT : sort;
    }

    public static RecipeSearchCriteria all() {
        return new RecipeSearchCriteria(null, null, null, null, null, null, null, null, null, null, null, 1, DEFAULT_SIZE);
    }
}
