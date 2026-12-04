package com.smoothiegin.importer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smoothiegin.model.RecipeType;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class RecipeDatasetParserTest {

    /** The real dataset, relative to backend/ (Maven's working directory for tests). */
    static final Path REPO_DATASET = Path.of("../data/recipes.json");

    private final RecipeDatasetParser parser = new RecipeDatasetParser(new ObjectMapper());

    static String resource(String name) throws IOException {
        try (var in = Objects.requireNonNull(RecipeDatasetParserTest.class.getResourceAsStream("/datasets/" + name))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void sampleFileIsValid() throws IOException {
        DatasetValidationResult result = parser.parse(resource("sample-recipes.json"));

        assertThat(result.errors()).isEmpty();
        assertThat(result.recipes()).hasSize(6);

        ParsedRecipe mango = result.recipes().get(4);
        assertThat(mango.slug()).isEqualTo("mango-turmeric-smoothie");
        assertThat(mango.type()).isEqualTo(RecipeType.SMOOTHIE);
        assertThat(mango.ingredients()).extracting(ParsedRecipe.Ingredient::quantity)
                .containsExactly(new BigDecimal("0.500"), new BigDecimal("1.500"), new BigDecimal("0.500"),
                        new BigDecimal("1.000"));
        assertThat(mango.nutrition().isEstimate()).isFalse();
        assertThat(mango.sources()).containsExactly(
                new ParsedRecipe.Source("Turmeric fact sheet", "https://www.nccih.nih.gov/health/turmeric"));
        assertThat(mango.accent()).containsExactly("#f59f00", "#ffe066");

        ParsedRecipe green = result.recipes().get(0);
        assertThat(green.ingredients().get(0).notes()).as("empty notes become null").isNull();
        assertThat(green.sources()).containsExactly(new ParsedRecipe.Source("fdc.nal.usda.gov", "https://fdc.nal.usda.gov/"));
        assertThat(green.dietary()).contains("no-added-sugar", "low-sugar");
    }

    @Test
    void sampleFileHasNoWarnings() throws IOException {
        DatasetValidationResult result = parser.parse(resource("sample-recipes.json"));
        assertThat(result.warnings()).isEmpty();
    }

    @Test
    void invalidFileReportsEveryProblemWithItsPath() throws IOException {
        DatasetValidationResult result = parser.parse(resource("invalid-recipes.json"));

        assertThat(result.isValid()).isFalse();
        assertThat(result.errors()).contains(
                "recipes[0] (Bad Slug).slug: must be lowercase kebab-case (a-z, 0-9 and single hyphens)",
                "recipes[0] (Bad Slug).name: is required and must be a non-empty string",
                "recipes[0] (Bad Slug).type: must be \"juice\" or \"smoothie\", got \"tea\"",
                "recipes[0] (Bad Slug).prepMinutes: must be a whole number of at least 1",
                "recipes[0] (Bad Slug).servings: must be a whole number of at least 1",
                "recipes[0] (Bad Slug).ingredients[0].quantity: must be a number or a fraction like \"1/2\", got \"a handful\"",
                "recipes[0] (Bad Slug).ingredients[1].name: is required and must be a non-empty string",
                "recipes[0] (Bad Slug).ingredients[1].quantity: must be greater than 0 and at most 99999.999, got -1",
                "recipes[0] (Bad Slug).steps: must be a non-empty array of strings",
                "recipes[0] (Bad Slug).nutrition.calories: must be a non-negative number",
                "recipes[0] (Bad Slug).tags: must be an array of strings",
                "recipes[0] (Bad Slug).sources[0]: \"not a url\" is not an http(s) URL",
                "recipes[2] (duplicate-slug).nutrition.isEstimate: must be true or false");
        assertThat(result.warnings()).contains(
                "recipes[1] (duplicate-slug).dietary: vegan recipes should also be dairy-free",
                "recipes[1] (duplicate-slug).dietary: low-sugar but sugarG is 15.0 (> 10)",
                "recipes[2] (duplicate-slug).ingredients[0].category: \"orchard\" is not one of "
                        + RecipeDatasetParser.INGREDIENT_CATEGORIES);
        assertThat(result.recipes()).extracting(ParsedRecipe::slug).containsExactly("duplicate-slug");
    }

    @Test
    void duplicateSlugsAreErrors() {
        String recipe = """
                {"slug": "same", "name": "%s", "type": "juice", "description": "d", "prepMinutes": 1, "servings": 1,
                 "ingredients": [{"name": "Apple", "quantity": 1, "unit": "whole"}], "steps": ["Juice."],
                 "nutrition": {"calories": 50, "proteinG": 0, "carbsG": 12, "fatG": 0, "fiberG": 1, "sugarG": 10}}
                """;
        DatasetValidationResult result = parser.parse("[" + recipe.formatted("A") + "," + recipe.formatted("B") + "]");
        assertThat(result.errors()).containsExactly("recipes[1] (same).slug: duplicate of recipes[0]");
    }

    @Test
    void dietaryFlagsAreCheckedAgainstTheDatasetRules() {
        String json = """
                [{"slug": "x", "name": "X", "type": "smoothie", "description": "d", "prepMinutes": 1, "servings": 1,
                  "ingredients": [{"name": "Dates", "quantity": 2, "unit": "whole", "category": "sweetener"}],
                  "steps": ["Blend."], "dietary": ["high-protein", "no-added-sugar"],
                  "nutrition": {"calories": 100, "proteinG": 4, "carbsG": 20, "fatG": 0, "fiberG": 2, "sugarG": 18}}]
                """;
        assertThat(parser.parse(json).warnings()).containsExactly(
                "recipes[0] (x).dietary: high-protein but proteinG is 4.0 (< 15)",
                "recipes[0] (x).dietary: no-added-sugar but contains sweetener \"Dates\"");
    }

    @Test
    void parsesQuantityText() {
        assertThat(RecipeDatasetParser.parseQuantityText("1/2")).isEqualByComparingTo("0.5");
        assertThat(RecipeDatasetParser.parseQuantityText("1 1/2")).isEqualByComparingTo("1.5");
        assertThat(RecipeDatasetParser.parseQuantityText("1/3")).isEqualByComparingTo("0.333");
        assertThat(RecipeDatasetParser.parseQuantityText("0.75")).isEqualByComparingTo("0.75");
        assertThat(RecipeDatasetParser.parseQuantityText("1/0")).isNull();
        assertThat(RecipeDatasetParser.parseQuantityText("some")).isNull();
    }

    @Test
    void rejectsNonArrayRoots() {
        assertThat(parser.parse("{\"name\": \"x\"}").errors())
                .containsExactly("Expected a JSON array of recipes (or an object with a \"recipes\" array)");
        assertThat(parser.parse("not json").errors()).singleElement().asString().startsWith("File is not valid JSON");
    }

    @Test
    void repositoryDatasetIsValid() throws IOException {
        assumeTrue(Files.exists(REPO_DATASET), "data/recipes.json is not in this checkout");

        DatasetValidationResult result = parser.parse(Files.readString(REPO_DATASET));

        assertThat(result.errors()).isEmpty();
        assertThat(result.recipes()).hasSizeGreaterThanOrEqualTo(100);
        assertThat(result.recipes()).extracting(ParsedRecipe::slug).contains(
                "green-machine-juice", "carrot-ginger-glow", "beet-reset", "citrus-sunrise",
                "pineapple-mint-cooler", "watermelon-hydrator", "berry-blast-smoothie",
                "spinach-mango-green-smoothie", "peanut-butter-banana-oat-smoothie",
                "tropical-turmeric-smoothie", "avocado-cacao-smoothie", "strawberry-chia-breakfast-smoothie");
        List<String> unexpected = result.warnings().stream()
                .filter(w -> !w.contains("has category"))
                .toList();
        assertThat(unexpected).as("warnings other than known ingredient-category inconsistencies").isEmpty();
    }
}
