package com.smoothiegin.api;

import com.smoothiegin.importer.RecipeImporter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API behaviour against the six recipes in datasets/sample-recipes.json, run once per database
 * (H2 and PostgreSQL) by the subclasses. File order makes the newest-first order
 * almond-cacao, mango-turmeric, berry-oat, peanut-power, citrus-immunity, green-start.
 */
@SpringBootTest(properties = "smoothiegin.dataset.mode=off")
@AutoConfigureMockMvc
abstract class RecipeApiTestBase {

    static final String GREEN = "green-start-juice";
    static final String CITRUS = "citrus-immunity-juice";
    static final String PEANUT = "peanut-power-smoothie";
    static final String BERRY = "berry-oat-smoothie";
    static final String MANGO = "mango-turmeric-smoothie";
    static final String ALMOND = "almond-cacao-smoothie";

    @Autowired
    MockMvc mvc;

    @Autowired
    RecipeImporter importer;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void loadSampleRecipes() throws IOException {
        jdbc.update("DELETE FROM recipes");
        importer.importJson(sample(), "sample-recipes.json");
    }

    static String sample() throws IOException {
        try (var in = Objects.requireNonNull(RecipeApiTestBase.class.getResourceAsStream("/datasets/sample-recipes.json"))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    ResultActions list(String query) throws Exception {
        return mvc.perform(get("/api/recipes" + (query.isEmpty() ? "" : "?" + query)));
    }

    void expectSlugs(String query, String... slugs) throws Exception {
        list(query).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(slugs.length))
                .andExpect(jsonPath("$.items[*].slug", containsInAnyOrder(slugs)));
    }

    void expectOrder(String query, String... slugs) throws Exception {
        list(query).andExpect(status().isOk()).andExpect(jsonPath("$.items[*].slug", contains(slugs)));
    }

    @Test
    void listsEverythingNewestFirstByDefault() throws Exception {
        list("").andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(6))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(12))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.items[*].slug", contains(ALMOND, MANGO, BERRY, PEANUT, CITRUS, GREEN)));
    }

    @Test
    void summariesCarryCardFields() throws Exception {
        list("q=mango").andExpect(jsonPath("$.items[0].slug").value(MANGO))
                .andExpect(jsonPath("$.items[0].type").value("smoothie"))
                .andExpect(jsonPath("$.items[0].emoji").value("🥭"))
                .andExpect(jsonPath("$.items[0].accent", contains("#f59f00", "#ffe066")))
                .andExpect(jsonPath("$.items[0].calories").value(210))
                .andExpect(jsonPath("$.items[0].mainIngredients",
                        contains("Frozen mango chunks", "Pineapple", "Ground turmeric", "Coconut water")))
                .andExpect(jsonPath("$.items[0].tags[*].slug",
                        contains("immunity", "anti-inflammatory",
                                "vegan", "dairy-free", "gluten-free", "nut-free", "no-added-sugar")));
    }

    @Test
    void filtersByType() throws Exception {
        expectSlugs("type=juice", GREEN, CITRUS);
        expectSlugs("type=smoothie", PEANUT, BERRY, MANGO, ALMOND);
        expectSlugs("type=all", GREEN, CITRUS, PEANUT, BERRY, MANGO, ALMOND);
    }

    @Test
    void dietaryFlagsMustAllMatch() throws Exception {
        expectSlugs("dietary=vegan", GREEN, CITRUS, BERRY, MANGO, ALMOND);
        expectSlugs("dietary=vegan,nut-free", GREEN, CITRUS, BERRY, MANGO);
        expectSlugs("dietary=vegan&dietary=low-sugar", GREEN, ALMOND);
        expectSlugs("dietary=high-protein", PEANUT);
        expectSlugs("dietary=no-added-sugar&dietary=gluten-free", GREEN, CITRUS, PEANUT, MANGO, ALMOND);
        expectSlugs("dietary=Dairy Free", GREEN, CITRUS, BERRY, MANGO, ALMOND);
    }

    @Test
    void healthGoalsMatchAny() throws Exception {
        expectSlugs("goal=immunity", CITRUS, MANGO);
        expectSlugs("goal=energy,immunity", CITRUS, PEANUT, BERRY, MANGO);
        expectSlugs("goal=heart-health&goal=post-workout", PEANUT, BERRY);
    }

    @Test
    void generalTagsMustAllMatch() throws Exception {
        expectSlugs("tag=breakfast", PEANUT, BERRY);
        expectSlugs("tag=breakfast,antioxidant", BERRY);
    }

    @Test
    void includeRequiresEveryIngredient() throws Exception {
        expectSlugs("include=banana", PEANUT, BERRY);
        expectSlugs("include=banana,oat", BERRY);
        expectSlugs("include=GINGER", CITRUS);
        expectSlugs("include=bananas", PEANUT, BERRY);
        expectSlugs("include=berry", BERRY);
    }

    @Test
    void excludeRejectsAnyIngredient() throws Exception {
        expectSlugs("exclude=banana", GREEN, CITRUS, MANGO, ALMOND);
        expectSlugs("exclude=almond,peanut", GREEN, CITRUS, BERRY, MANGO);
        expectSlugs("include=banana&exclude=peanut", BERRY);
    }

    @Test
    void filtersByMaxPrepTime() throws Exception {
        expectSlugs("maxPrepMinutes=5", GREEN, PEANUT);
        expectSlugs("maxPrepMinutes=8", GREEN, PEANUT, BERRY, CITRUS);
    }

    @Test
    void filtersByCalorieRange() throws Exception {
        expectSlugs("minCalories=200&maxCalories=350", BERRY, MANGO, ALMOND);
        expectSlugs("maxCalories=130", GREEN, CITRUS);
        expectSlugs("minCalories=400", PEANUT);
    }

    @Test
    void searchesNameDescriptionIngredientsAndTags() throws Exception {
        expectSlugs("q=ginger", CITRUS);
        expectSlugs("q=mango turmeric", MANGO);
        expectSlugs("q=berries", BERRY);
        expectSlugs("q=breakfast", PEANUT, BERRY);
        expectSlugs("q=whey", PEANUT);
        expectSlugs("q=100%25", new String[0]);
    }

    @Test
    void sortsByPrepTimeCaloriesAndName() throws Exception {
        expectOrder("sort=prepTime", GREEN, PEANUT, BERRY, CITRUS, MANGO, ALMOND);
        expectOrder("sort=calories", GREEN, CITRUS, MANGO, BERRY, ALMOND, PEANUT);
        expectOrder("sort=name", ALMOND, BERRY, CITRUS, GREEN, MANGO, PEANUT);
        expectOrder("sort=newest", ALMOND, MANGO, BERRY, PEANUT, CITRUS, GREEN);
        expectOrder("sort=prep-time&type=smoothie", PEANUT, BERRY, MANGO, ALMOND);
    }

    @Test
    void paginates() throws Exception {
        list("sort=name&size=4&page=2").andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].slug", contains(MANGO, PEANUT)))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.totalItems").value(6))
                .andExpect(jsonPath("$.totalPages").value(2));
        list("page=5").andExpect(status().isOk()).andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void combinesFilters() throws Exception {
        expectOrder("type=smoothie&dietary=vegan&maxPrepMinutes=10&sort=calories", MANGO, BERRY);
        expectSlugs("type=smoothie&dietary=vegan&goal=energy&exclude=banana");
        expectSlugs("q=smoothie&dietary=nut-free&goal=immunity&minCalories=100", MANGO);
    }

    @Test
    void rejectsInvalidParameters() throws Exception {
        list("type=tea").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("type must be one of: juice, smoothie, all"));
        list("sort=popular").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail", containsString("newest, prepTime, calories, name")));
        list("page=0").andExpect(status().isBadRequest());
        list("size=500").andExpect(status().isBadRequest());
        list("maxPrepMinutes=0").andExpect(status().isBadRequest());
        list("maxPrepMinutes=soon").andExpect(status().isBadRequest());
        list("minCalories=400&maxCalories=100").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("minCalories must not be greater than maxCalories"));
    }

    @Test
    void returnsDetailBySlug() throws Exception {
        mvc.perform(get("/api/recipes/" + MANGO)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mango Turmeric Smoothie"))
                .andExpect(jsonPath("$.ingredients", hasSize(4)))
                .andExpect(jsonPath("$.ingredients[1].name").value("Pineapple"))
                .andExpect(jsonPath("$.ingredients[1].quantity").value(1.5))
                .andExpect(jsonPath("$.ingredients[1].unit").value("cup"))
                .andExpect(jsonPath("$.ingredients[1].notes").value("chunks"))
                .andExpect(jsonPath("$.ingredients[1].category").value("fruit"))
                .andExpect(jsonPath("$.steps", contains("Pour in the coconut water.", "Add the fruit and turmeric.",
                        "Blend for a minute.")))
                .andExpect(jsonPath("$.nutrition.calories").value(210))
                .andExpect(jsonPath("$.nutrition.carbsG").value(50.0))
                .andExpect(jsonPath("$.nutrition.isEstimate").value(false))
                .andExpect(jsonPath("$.sources[0].title").value("Turmeric fact sheet"))
                .andExpect(jsonPath("$.sources[0].url").value("https://www.nccih.nih.gov/health/turmeric"))
                .andExpect(jsonPath("$.tags[?(@.kind == 'health_goal')].slug",
                        containsInAnyOrder("immunity", "anti-inflammatory")));
    }

    @Test
    void returns404ForUnknownSlug() throws Exception {
        mvc.perform(get("/api/recipes/no-such-recipe")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No recipe with slug 'no-such-recipe'"));
    }

    @Test
    void listsTagsWithRecipeCounts() throws Exception {
        mvc.perform(get("/api/tags?kind=dietary")).andExpect(status().isOk())
                .andExpect(jsonPath("$[*].slug", contains("vegan", "dairy-free", "gluten-free", "nut-free",
                        "low-sugar", "no-added-sugar", "high-protein")))
                .andExpect(jsonPath("$[0].recipeCount").value(5))
                .andExpect(jsonPath("$[6].recipeCount").value(1));
        mvc.perform(get("/api/tags?kind=health_goal")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.slug == 'weight-management')].recipeCount", contains(1)));
        mvc.perform(get("/api/tags?kind=colour")).andExpect(status().isBadRequest());
    }

    @Test
    void listsIngredientsMostUsedFirst() throws Exception {
        mvc.perform(get("/api/ingredients")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(24)))
                .andExpect(jsonPath("$[0].name").value("Almond butter"))
                .andExpect(jsonPath("$[?(@.slug == 'rolled-oats')].category", contains("grain")));
        jdbc.update("DELETE FROM recipes WHERE slug <> ?", BERRY);
        mvc.perform(get("/api/ingredients")).andExpect(jsonPath("$", hasSize(5)));
    }

    @Test
    void reimportUpdatesInPlace() throws Exception {
        Long before = jdbc.queryForObject("SELECT COUNT(*) FROM recipe_ingredients", Long.class);
        var createdAt = jdbc.queryForObject("SELECT created_at FROM recipes WHERE slug = ?", Object.class, MANGO);

        var summary = importer.importJson(sample(), "sample-recipes.json");

        assertThat(summary.recipesUpdated()).isEqualTo(6);
        assertThat(summary.recipesCreated()).isZero();
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM recipe_ingredients", Long.class))
                .isEqualTo(before);
        assertThat(jdbc.queryForObject("SELECT created_at FROM recipes WHERE slug = ?",
                Object.class, MANGO)).isEqualTo(createdAt);
        list("").andExpect(jsonPath("$.totalItems").value(6));
    }
}
