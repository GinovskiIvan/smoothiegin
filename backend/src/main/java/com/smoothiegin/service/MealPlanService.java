package com.smoothiegin.service;

import com.smoothiegin.dto.MealPlanGenerateRequest;
import com.smoothiegin.dto.MealPlanGenerateResponse;
import com.smoothiegin.dto.MealPlanSlotDto;
import com.smoothiegin.dto.MealPlanTotalsDto;
import com.smoothiegin.model.Nutrition;
import com.smoothiegin.model.Recipe;
import com.smoothiegin.model.RecipeIngredient;
import com.smoothiegin.planner.MealPlanRequest;
import com.smoothiegin.planner.MealPlanResult;
import com.smoothiegin.planner.MealPlanSolver;
import com.smoothiegin.planner.PlanCandidate;
import com.smoothiegin.repository.RecipeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class MealPlanService {

    private final RecipeRepository recipeRepository;

    public MealPlanService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Transactional(readOnly = true)
    public MealPlanGenerateResponse generate(MealPlanGenerateRequest body) {
        MealPlanRequest request;
        try {
            request = toPlannerRequest(body);
            request.validate();
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

        List<PlanCandidate> catalogue = loadCandidates();
        MealPlanResult result = MealPlanSolver.solve(request, catalogue);
        return toResponse(result);
    }

    List<PlanCandidate> loadCandidates() {
        List<Recipe> recipes = recipeRepository.findAllWithIngredients();
        List<PlanCandidate> out = new ArrayList<>(recipes.size());
        for (Recipe recipe : recipes) {
            Nutrition nutrition = recipe.getNutrition();
            if (nutrition == null || nutrition.getCalories() == null || nutrition.getProteinG() == null) {
                continue;
            }
            List<String> ingredientNames = recipe.getIngredients().stream()
                    .map(RecipeIngredient::getIngredient)
                    .map(ing -> ing.getName())
                    .toList();
            out.add(new PlanCandidate(
                    recipe.getId() == null ? 0L : recipe.getId(),
                    recipe.getSlug(),
                    recipe.getName(),
                    toDouble(nutrition.getProteinG()),
                    nutrition.getCalories(),
                    ingredientNames,
                    MealPlanSolver.estimateCostCents(ingredientNames.size())));
        }
        return out;
    }

    private static MealPlanRequest toPlannerRequest(MealPlanGenerateRequest body) {
        if (body == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "request body is required");
        }
        if (body.proteinTargetG() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "proteinTargetG is required");
        }
        if (body.calorieTarget() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "calorieTarget is required");
        }
        if (body.mealsPerDay() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "mealsPerDay is required");
        }
        if (body.days() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "days is required");
        }
        return new MealPlanRequest(
                body.proteinTargetG(),
                body.calorieTarget(),
                body.excludeIngredients() == null ? List.of() : body.excludeIngredients(),
                body.mealsPerDay(),
                body.days(),
                body.budgetCentsPerDay());
    }

    private static MealPlanGenerateResponse toResponse(MealPlanResult result) {
        List<MealPlanSlotDto> slots = result.slots().stream()
                .map(s -> new MealPlanSlotDto(s.day(), s.mealIndex(), s.recipeId(), s.slug(), s.name(),
                        s.proteinG(), s.calories(), s.estimatedCostCents()))
                .toList();
        MealPlanTotalsDto totals = new MealPlanTotalsDto(
                result.totals().proteinG(),
                result.totals().calories(),
                result.totals().estimatedCostCents(),
                result.totals().slotCount());
        return new MealPlanGenerateResponse(
                result.days(), result.mealsPerDay(), slots, totals, result.conflictNotes());
    }

    private static double toDouble(BigDecimal value) {
        return value.doubleValue();
    }
}
