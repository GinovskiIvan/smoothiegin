package com.smoothiegin.controller;

import com.smoothiegin.dto.PageResponse;
import com.smoothiegin.dto.RecipeDetailDto;
import com.smoothiegin.dto.RecipeSummaryDto;
import com.smoothiegin.model.RecipeType;
import com.smoothiegin.service.RecipeSearchCriteria;
import com.smoothiegin.service.RecipeService;
import com.smoothiegin.service.RecipeSort;
import com.smoothiegin.support.Slugs;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Multi-value parameters accept repeated keys ({@code ?dietary=vegan&dietary=nut-free}) or a
 * comma-separated list ({@code ?dietary=vegan,nut-free}).
 */
@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private static final int MAX_QUERY_LENGTH = 200;

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    @GetMapping
    public PageResponse<RecipeSummaryDto> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) List<String> dietary,
            @RequestParam(required = false) List<String> goal,
            @RequestParam(required = false) List<String> tag,
            @RequestParam(required = false) List<String> include,
            @RequestParam(required = false) List<String> exclude,
            @RequestParam(required = false) Integer maxPrepMinutes,
            @RequestParam(required = false) Integer minCalories,
            @RequestParam(required = false) Integer maxCalories,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + RecipeSearchCriteria.DEFAULT_SIZE) int size) {

        if (q != null && q.length() > MAX_QUERY_LENGTH) {
            throw badRequest("q must be at most " + MAX_QUERY_LENGTH + " characters");
        }
        if (page < 1) {
            throw badRequest("page must be 1 or greater");
        }
        if (size < 1 || size > RecipeSearchCriteria.MAX_SIZE) {
            throw badRequest("size must be between 1 and " + RecipeSearchCriteria.MAX_SIZE);
        }
        if (maxPrepMinutes != null && maxPrepMinutes < 1) {
            throw badRequest("maxPrepMinutes must be 1 or greater");
        }
        if ((minCalories != null && minCalories < 0) || (maxCalories != null && maxCalories < 0)) {
            throw badRequest("minCalories and maxCalories must not be negative");
        }
        if (minCalories != null && maxCalories != null && minCalories > maxCalories) {
            throw badRequest("minCalories must not be greater than maxCalories");
        }

        RecipeSearchCriteria criteria = new RecipeSearchCriteria(
                q == null || q.isBlank() ? null : q.trim(),
                parseType(type),
                clean(dietary, Slugs::slugify),
                clean(goal, Slugs::slugify),
                clean(tag, Slugs::slugify),
                clean(include, RecipeController::normalizeTerm),
                clean(exclude, RecipeController::normalizeTerm),
                maxPrepMinutes, minCalories, maxCalories,
                parseSort(sort), page, size);
        return recipeService.search(criteria);
    }

    @GetMapping("/{slug}")
    public RecipeDetailDto get(@PathVariable String slug) {
        return recipeService.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No recipe with slug '" + slug + "'"));
    }

    private static RecipeType parseType(String type) {
        if (type == null || type.isBlank() || type.equalsIgnoreCase("all")) {
            return null;
        }
        return RecipeType.fromCode(type)
                .orElseThrow(() -> badRequest("type must be one of: juice, smoothie, all"));
    }

    private static RecipeSort parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return RecipeSort.DEFAULT;
        }
        return RecipeSort.fromCode(sort)
                .orElseThrow(() -> badRequest("sort must be one of: " + RecipeSort.allowedValues()));
    }

    private static List<String> clean(List<String> values, UnaryOperator<String> normalizer) {
        if (values == null) {
            return List.of();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(normalizer)
                .filter(v -> !v.isBlank())
                .distinct()
                .toList();
    }

    private static String normalizeTerm(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
