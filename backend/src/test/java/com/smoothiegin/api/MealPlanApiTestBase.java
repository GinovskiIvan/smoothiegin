package com.smoothiegin.api;

import com.smoothiegin.importer.RecipeImporter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Meal-plan generate API against the six recipes in datasets/sample-recipes.json.
 */
@SpringBootTest(properties = "smoothiegin.dataset.mode=off")
@AutoConfigureMockMvc
abstract class MealPlanApiTestBase {

    static final String PEANUT = "peanut-power-smoothie";

    @Autowired
    MockMvc mvc;

    @Autowired
    RecipeImporter importer;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void loadSampleRecipes() throws IOException {
        jdbc.update("DELETE FROM user_favorites");
        jdbc.update("DELETE FROM users");
        jdbc.update("DELETE FROM recipes");
        importer.importJson(sample(), "sample-recipes.json");
    }

    static String sample() throws IOException {
        try (var in = Objects.requireNonNull(RecipeApiTestBase.class.getResourceAsStream("/datasets/sample-recipes.json"))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void generatesPlanFromSampleCatalogue() throws Exception {
        String body = """
                {
                  "proteinTargetG": 40,
                  "calorieTarget": 800,
                  "mealsPerDay": 2,
                  "days": 1
                }
                """;
        mvc.perform(post("/api/meal-plans/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days").value(1))
                .andExpect(jsonPath("$.mealsPerDay").value(2))
                .andExpect(jsonPath("$.slots").isArray())
                .andExpect(jsonPath("$.slots.length()").value(2))
                .andExpect(jsonPath("$.slots[0].slug").isString())
                .andExpect(jsonPath("$.slots[0].recipeId", greaterThan(0)))
                .andExpect(jsonPath("$.totals.slotCount").value(2))
                .andExpect(jsonPath("$.totals.proteinG", greaterThan(0.0)))
                .andExpect(jsonPath("$.totals.calories", greaterThan(0)));
    }

    @Test
    void hardExclusionOmitsPeanutRecipes() throws Exception {
        String body = """
                {
                  "proteinTargetG": 50,
                  "calorieTarget": 900,
                  "excludeIngredients": ["peanut"],
                  "mealsPerDay": 3,
                  "days": 1
                }
                """;
        mvc.perform(post("/api/meal-plans/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slots[*].slug", everyItem(not(PEANUT))))
                .andExpect(jsonPath("$.slots.length()").value(3));
    }

    @Test
    void rejectsMissingTargets() throws Exception {
        mvc.perform(post("/api/meal-plans/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mealsPerDay\":2,\"days\":1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsNullExcludeEntriesWith400() throws Exception {
        String body = """
                {
                  "proteinTargetG": 40,
                  "calorieTarget": 800,
                  "excludeIngredients": ["peanut", null],
                  "mealsPerDay": 2,
                  "days": 1
                }
                """;
        mvc.perform(post("/api/meal-plans/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("excludeIngredients")));
    }

    @Test
    void rejectsOutOfRangeMeals() throws Exception {
        String body = """
                {
                  "proteinTargetG": 40,
                  "calorieTarget": 800,
                  "mealsPerDay": 99,
                  "days": 1
                }
                """;
        mvc.perform(post("/api/meal-plans/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("mealsPerDay")));
    }
}
