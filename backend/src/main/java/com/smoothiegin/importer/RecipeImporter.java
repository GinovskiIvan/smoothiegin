package com.smoothiegin.importer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smoothiegin.model.Ingredient;
import com.smoothiegin.model.Nutrition;
import com.smoothiegin.model.Recipe;
import com.smoothiegin.model.RecipeIngredient;
import com.smoothiegin.model.Source;
import com.smoothiegin.model.Tag;
import com.smoothiegin.model.TagKind;
import com.smoothiegin.repository.IngredientRepository;
import com.smoothiegin.repository.RecipeRepository;
import com.smoothiegin.repository.SourceRepository;
import com.smoothiegin.repository.TagRepository;
import com.smoothiegin.support.Slugs;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Upserts recipes keyed by slug. Child rows (ingredient lines, steps, tags, sources) are replaced
 * wholesale; ingredients, tags and sources are shared and created on first use. Recipes missing
 * from the file are left alone. Optional presentation fields (emoji, accent) keep their stored
 * value when the file omits them.
 */
@Service
public class RecipeImporter {

    private final RecipeRepository recipes;
    private final IngredientRepository ingredients;
    private final TagRepository tags;
    private final SourceRepository sources;
    private final EntityManager entityManager;
    private final RecipeDatasetParser parser;

    public RecipeImporter(RecipeRepository recipes, IngredientRepository ingredients, TagRepository tags,
                          SourceRepository sources, EntityManager entityManager, ObjectMapper objectMapper) {
        this.recipes = recipes;
        this.ingredients = ingredients;
        this.tags = tags;
        this.sources = sources;
        this.entityManager = entityManager;
        this.parser = new RecipeDatasetParser(objectMapper);
    }

    public DatasetValidationResult validate(String json) {
        return parser.parse(json);
    }

    /** Validates the whole file first; nothing is written if it has any error. */
    @Transactional
    public ImportSummary importJson(String json, String sourceName) {
        DatasetValidationResult result = parser.parse(json);
        if (!result.isValid()) {
            throw new DatasetValidationException(sourceName, result.errors());
        }
        return importRecipes(result.recipes(), result.warnings());
    }

    @Transactional
    public ImportSummary importRecipes(List<ParsedRecipe> parsed, List<String> parserWarnings) {
        Run run = new Run(parserWarnings);
        Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        for (int i = 0; i < parsed.size(); i++) {
            // Later entries in the file count as newer, so "newest" follows file order in reverse.
            upsert(parsed.get(i), now.plusMillis(i), run);
        }
        return new ImportSummary(run.recipesCreated, run.recipesUpdated, run.ingredientsCreated,
                run.tagsCreated, run.sourcesCreated, List.copyOf(run.warnings));
    }

    private void upsert(ParsedRecipe p, Instant timestamp, Run run) {
        Recipe recipe = recipes.findBySlug(p.slug()).orElse(null);
        if (recipe == null) {
            recipe = new Recipe(p.slug());
            recipe.setCreatedAt(timestamp);
            run.recipesCreated++;
        } else {
            recipe.getIngredients().clear();
            recipe.getSteps().clear();
            recipe.getTags().clear();
            recipe.getSources().clear();
            // Delete the old child rows before inserting new ones that reuse their (recipe_id, sort_order) keys.
            entityManager.flush();
            run.recipesUpdated++;
        }

        recipe.setName(p.name());
        recipe.setType(p.type());
        recipe.setDescription(p.description());
        recipe.setPrepMinutes(p.prepMinutes());
        recipe.setServings(p.servings());
        recipe.setHealthNote(p.healthNote());
        recipe.setUpdatedAt(timestamp);
        if (p.emoji() != null) {
            recipe.setEmoji(p.emoji());
        }
        if (p.accent() != null) {
            recipe.setAccent(p.accent().get(0), p.accent().get(1));
        }
        ParsedRecipe.Nutrition n = p.nutrition();
        recipe.setNutrition(new Nutrition(n.calories(), n.proteinG(), n.carbsG(), n.fatG(), n.fiberG(),
                n.sugarG(), n.isEstimate()));

        int position = 1;
        for (ParsedRecipe.Ingredient line : p.ingredients()) {
            Ingredient ingredient = run.ingredient(line);
            recipe.getIngredients().add(new RecipeIngredient(recipe, ingredient, position++,
                    line.quantity(), line.unit(), line.notes()));
        }
        recipe.getSteps().addAll(p.steps());
        for (String slug : p.tags()) {
            recipe.getTags().add(run.tag(slug, TagKind.GENERAL, p.slug()));
        }
        for (String slug : p.dietary()) {
            recipe.getTags().add(run.tag(slug, TagKind.DIETARY, p.slug()));
        }
        for (ParsedRecipe.Source source : p.sources()) {
            recipe.getSources().add(run.source(source));
        }
        recipes.save(recipe);
    }

    private static String humanize(String slug) {
        String words = Arrays.stream(slug.split("-")).collect(Collectors.joining(" "));
        return words.isEmpty() ? slug : Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    /** Caches shared rows for the duration of one import. */
    private final class Run {
        final List<String> warnings;
        final Map<String, Tag> tagsBySlug;
        final Map<String, Ingredient> ingredientsBySlug;
        final Map<String, Source> sourcesByKey = new HashMap<>();
        int recipesCreated;
        int recipesUpdated;
        int ingredientsCreated;
        int tagsCreated;
        int sourcesCreated;

        Run(List<String> parserWarnings) {
            this.warnings = new ArrayList<>(parserWarnings);
            this.tagsBySlug = tags.findAll().stream()
                    .collect(Collectors.toMap(Tag::getSlug, Function.identity()));
            this.ingredientsBySlug = ingredients.findAll().stream()
                    .collect(Collectors.toMap(Ingredient::getSlug, Function.identity()));
        }

        Ingredient ingredient(ParsedRecipe.Ingredient line) {
            String slug = Slugs.slugify(line.name());
            return ingredientsBySlug.computeIfAbsent(slug, s -> {
                ingredientsCreated++;
                return ingredients.save(new Ingredient(s, line.name(), line.category()));
            });
        }

        /** Known slugs keep their kind; an unknown tags[] value becomes a general tag, an unknown dietary value a dietary flag. */
        Tag tag(String slug, TagKind kindIfNew, String recipeSlug) {
            return tagsBySlug.computeIfAbsent(slug, s -> {
                tagsCreated++;
                warnings.add(recipeSlug + ": created new " + kindIfNew.code() + " tag \"" + s + "\"");
                return tags.save(new Tag(s, humanize(s), kindIfNew));
            });
        }

        Source source(ParsedRecipe.Source source) {
            String key = source.url() != null ? "url:" + source.url() : "title:" + source.title();
            return sourcesByKey.computeIfAbsent(key, k -> {
                var existing = source.url() != null
                        ? sources.findByUrl(source.url())
                        : sources.findFirstByTitleAndUrlIsNull(source.title());
                return existing.orElseGet(() -> {
                    sourcesCreated++;
                    return sources.save(new Source(source.title(), source.url()));
                });
            });
        }
    }
}
