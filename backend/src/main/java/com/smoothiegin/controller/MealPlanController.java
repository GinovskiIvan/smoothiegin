package com.smoothiegin.controller;

import com.smoothiegin.dto.MealPlanGenerateRequest;
import com.smoothiegin.dto.MealPlanGenerateResponse;
import com.smoothiegin.service.MealPlanService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Meal-plan / macro optimisation API. Public generate endpoint; plans are not persisted.
 */
@RestController
@RequestMapping("/api/meal-plans")
public class MealPlanController {

    private final MealPlanService mealPlanService;

    public MealPlanController(MealPlanService mealPlanService) {
        this.mealPlanService = mealPlanService;
    }

    @PostMapping("/generate")
    public MealPlanGenerateResponse generate(@RequestBody MealPlanGenerateRequest request) {
        return mealPlanService.generate(request);
    }
}
