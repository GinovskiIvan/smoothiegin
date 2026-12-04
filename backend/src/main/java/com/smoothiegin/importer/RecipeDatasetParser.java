package com.smoothiegin.importer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smoothiegin.model.RecipeType;
import com.smoothiegin.support.Slugs;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses and validates the recipe dataset format of {@code data/recipes.json} (see data/README.md):
 * a JSON array (or {@code {"recipes": [...]}}) of objects with slug, name, type, description,
 * prepMinutes, servings, ingredients[{name, quantity, unit, notes, category}], steps[],
 * nutrition{calories, proteinG, carbsG, fatG, fiberG, sugarG, isEstimate}, healthNote, tags[],
 * dietary[] and sources[]. Optional extras: emoji and accent (two hex colours).
 *
 * <p>Errors make the whole file unimportable; warnings are reported but do not block the import.
 */
public class RecipeDatasetParser {

    public static final Set<String> INGREDIENT_CATEGORIES = Set.of(
            "fruit", "vegetable", "leafy-green", "liquid", "protein", "healthy-fat",
            "grain", "sweetener", "spice-herb", "booster");

    static final BigDecimal LOW_SUGAR_MAX_G = BigDecimal.TEN;
    static final BigDecimal HIGH_PROTEIN_MIN_G = BigDecimal.valueOf(15);

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");
    private static final Pattern FRACTION = Pattern.compile("^(?:(\\d+)\\s+)?(\\d+)/(\\d+)$");
    private static final BigDecimal MAX_QUANTITY = new BigDecimal("99999.999");
    private static final Set<String> KNOWN_FIELDS = Set.of(
            "slug", "name", "type", "description", "prepMinutes", "servings", "ingredients", "steps",
            "nutrition", "healthNote", "tags", "dietary", "sources", "emoji", "accent");

    private final ObjectMapper objectMapper;

    public RecipeDatasetParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public DatasetValidationResult parse(String json) {
        JsonNode root;
        try {
            root = objectMapper.readTree(json);
        } catch (JsonProcessingException e) {
            return new DatasetValidationResult(List.of(),
                    List.of("File is not valid JSON: " + e.getOriginalMessage()), List.of());
        }
        return parse(root);
    }

    public DatasetValidationResult parse(JsonNode root) {
        Context ctx = new Context();
        JsonNode array = root != null && root.isObject() && root.has("recipes") ? root.get("recipes") : root;
        if (array == null || !array.isArray()) {
            ctx.errors.add("Expected a JSON array of recipes (or an object with a \"recipes\" array)");
            return ctx.result();
        }
        if (array.isEmpty()) {
            ctx.errors.add("The dataset contains no recipes");
        }

        Map<String, Integer> slugs = new HashMap<>();
        Map<String, Integer> names = new HashMap<>();
        Map<String, String> categoryByIngredient = new HashMap<>();
        for (int i = 0; i < array.size(); i++) {
            JsonNode node = array.get(i);
            String where = "recipes[" + i + "]";
            if (!node.isObject()) {
                ctx.errors.add(where + ": must be an object");
                continue;
            }
            String slug = text(node, "slug");
            if (slug != null) {
                where += " (" + slug + ")";
            }
            ParsedRecipe recipe = parseRecipe(node, where, ctx);
            if (recipe == null) {
                continue;
            }
            Integer firstSlug = slugs.putIfAbsent(recipe.slug(), i);
            if (firstSlug != null) {
                ctx.errors.add(where + ".slug: duplicate of recipes[" + firstSlug + "]");
            }
            Integer firstName = names.putIfAbsent(recipe.name().toLowerCase(Locale.ROOT), i);
            if (firstName != null) {
                ctx.warnings.add(where + ".name: \"" + recipe.name() + "\" is also used by recipes[" + firstName + "]");
            }
            for (ParsedRecipe.Ingredient ingredient : recipe.ingredients()) {
                String key = Slugs.slugify(ingredient.name());
                String previous = categoryByIngredient.putIfAbsent(key, String.valueOf(ingredient.category()));
                if (previous != null && !previous.equals(String.valueOf(ingredient.category()))) {
                    ctx.warnings.add(where + ": ingredient \"" + ingredient.name() + "\" has category "
                            + ingredient.category() + " here but " + previous + " elsewhere; the first one is kept");
                }
            }
            ctx.recipes.add(recipe);
        }
        return ctx.result();
    }

    private ParsedRecipe parseRecipe(JsonNode node, String where, Context ctx) {
        int errorsBefore = ctx.errors.size();

        node.fieldNames().forEachRemaining(field -> {
            if (!KNOWN_FIELDS.contains(field)) {
                ctx.warnings.add(where + "." + field + ": unknown field is ignored");
            }
        });

        String slug = requiredText(node, "slug", 120, where, ctx);
        if (slug != null && !Slugs.isValid(slug)) {
            ctx.errors.add(where + ".slug: must be lowercase kebab-case (a-z, 0-9 and single hyphens)");
        }
        String name = requiredText(node, "name", 200, where, ctx);
        String typeText = requiredText(node, "type", 16, where, ctx);
        RecipeType type = typeText == null ? null : RecipeType.fromCode(typeText).orElse(null);
        if (typeText != null && type == null) {
            ctx.errors.add(where + ".type: must be \"juice\" or \"smoothie\", got \"" + typeText + "\"");
        }
        String description = requiredText(node, "description", 2000, where, ctx);
        Integer prepMinutes = positiveInt(node, "prepMinutes", where, ctx);
        Integer servings = positiveInt(node, "servings", where, ctx);
        String healthNote = optionalText(node, "healthNote", 4000, where, ctx);

        List<ParsedRecipe.Ingredient> ingredients = parseIngredients(node.get("ingredients"), where, ctx);
        List<String> steps = parseSteps(node.get("steps"), where, ctx);
        ParsedRecipe.Nutrition nutrition = parseNutrition(node.get("nutrition"), where, ctx);
        List<String> tags = parseSlugList(node, "tags", where, ctx);
        List<String> dietary = parseSlugList(node, "dietary", where, ctx);
        List<ParsedRecipe.Source> sources = parseSources(node.get("sources"), where, ctx);
        String emoji = optionalText(node, "emoji", 16, where, ctx);
        List<String> accent = parseAccent(node.get("accent"), where, ctx);

        if (ctx.errors.size() > errorsBefore) {
            return null;
        }
        checkDietaryConsistency(where, dietary, ingredients, nutrition, ctx);
        return new ParsedRecipe(slug, name, type, description, prepMinutes, servings, ingredients, steps,
                nutrition, healthNote, tags, dietary, sources, emoji, accent);
    }

    private List<ParsedRecipe.Ingredient> parseIngredients(JsonNode array, String where, Context ctx) {
        List<ParsedRecipe.Ingredient> result = new ArrayList<>();
        if (array == null || !array.isArray() || array.isEmpty()) {
            ctx.errors.add(where + ".ingredients: must be a non-empty array");
            return result;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonNode item = array.get(i);
            String at = where + ".ingredients[" + i + "]";
            if (!item.isObject()) {
                ctx.errors.add(at + ": must be an object");
                continue;
            }
            String name = requiredText(item, "name", 120, at, ctx);
            BigDecimal quantity = parseQuantity(item.get("quantity"), at, ctx);
            String unit = optionalText(item, "unit", 32, at, ctx);
            String notes = optionalText(item, "notes", 255, at, ctx);
            String category = optionalText(item, "category", 40, at, ctx);
            if (category != null) {
                category = category.toLowerCase(Locale.ROOT);
                if (!INGREDIENT_CATEGORIES.contains(category)) {
                    ctx.warnings.add(at + ".category: \"" + category + "\" is not one of " + INGREDIENT_CATEGORIES);
                }
            }
            if (name != null) {
                result.add(new ParsedRecipe.Ingredient(name, quantity, unit, notes, category));
            }
        }
        return result;
    }

    /** Accepts numbers and strings such as "0.5", "1/2" or "1 1/2"; null or "" means "to taste". */
    static BigDecimal parseQuantity(JsonNode node, String at, Context ctx) {
        if (node == null || node.isNull() || (node.isTextual() && node.asText().isBlank())) {
            return null;
        }
        BigDecimal value = null;
        if (node.isNumber()) {
            value = node.decimalValue();
        } else if (node.isTextual()) {
            value = parseQuantityText(node.asText().trim());
        }
        if (value == null) {
            ctx.errors.add(at + ".quantity: must be a number or a fraction like \"1/2\", got " + node);
            return null;
        }
        if (value.signum() <= 0 || value.compareTo(MAX_QUANTITY) > 0) {
            ctx.errors.add(at + ".quantity: must be greater than 0 and at most " + MAX_QUANTITY + ", got " + node);
            return null;
        }
        return value.setScale(3, RoundingMode.HALF_UP);
    }

    static BigDecimal parseQuantityText(String text) {
        Matcher fraction = FRACTION.matcher(text);
        if (fraction.matches()) {
            BigDecimal denominator = new BigDecimal(fraction.group(3));
            if (denominator.signum() == 0) {
                return null;
            }
            BigDecimal whole = fraction.group(1) == null ? BigDecimal.ZERO : new BigDecimal(fraction.group(1));
            return whole.add(new BigDecimal(fraction.group(2)).divide(denominator, 3, RoundingMode.HALF_UP));
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private List<String> parseSteps(JsonNode array, String where, Context ctx) {
        List<String> steps = new ArrayList<>();
        if (array == null || !array.isArray() || array.isEmpty()) {
            ctx.errors.add(where + ".steps: must be a non-empty array of strings");
            return steps;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonNode step = array.get(i);
            if (!step.isTextual() || step.asText().isBlank()) {
                ctx.errors.add(where + ".steps[" + i + "]: must be a non-empty string");
            } else if (step.asText().length() > 2000) {
                ctx.errors.add(where + ".steps[" + i + "]: must be at most 2000 characters");
            } else {
                steps.add(step.asText().trim());
            }
        }
        return steps;
    }

    private ParsedRecipe.Nutrition parseNutrition(JsonNode node, String where, Context ctx) {
        String at = where + ".nutrition";
        if (node == null || !node.isObject()) {
            ctx.errors.add(at + ": must be an object with at least calories");
            return null;
        }
        JsonNode calories = node.get("calories");
        Integer kcal = null;
        if (calories == null || !calories.isNumber() || calories.asDouble() < 0) {
            ctx.errors.add(at + ".calories: must be a non-negative number");
        } else {
            kcal = (int) Math.round(calories.asDouble());
        }
        BigDecimal protein = grams(node, "proteinG", at, ctx);
        BigDecimal carbs = grams(node, "carbsG", at, ctx);
        BigDecimal fat = grams(node, "fatG", at, ctx);
        BigDecimal fiber = grams(node, "fiberG", at, ctx);
        BigDecimal sugar = grams(node, "sugarG", at, ctx);
        boolean isEstimate = true;
        JsonNode estimate = node.get("isEstimate");
        if (estimate != null && !estimate.isNull()) {
            if (estimate.isBoolean()) {
                isEstimate = estimate.asBoolean();
            } else {
                ctx.errors.add(at + ".isEstimate: must be true or false");
            }
        }
        return kcal == null ? null : new ParsedRecipe.Nutrition(kcal, protein, carbs, fat, fiber, sugar, isEstimate);
    }

    private BigDecimal grams(JsonNode nutrition, String field, String at, Context ctx) {
        JsonNode value = nutrition.get(field);
        if (value == null || value.isNull()) {
            ctx.warnings.add(at + "." + field + ": missing");
            return null;
        }
        if (!value.isNumber() || value.decimalValue().signum() < 0) {
            ctx.errors.add(at + "." + field + ": must be a non-negative number");
            return null;
        }
        return value.decimalValue().setScale(1, RoundingMode.HALF_UP);
    }

    private List<String> parseSlugList(JsonNode recipe, String field, String where, Context ctx) {
        List<String> result = new ArrayList<>();
        JsonNode array = recipe.get(field);
        if (array == null || array.isNull()) {
            return result;
        }
        if (!array.isArray()) {
            ctx.errors.add(where + "." + field + ": must be an array of strings");
            return result;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonNode value = array.get(i);
            String slug = value.isTextual() ? Slugs.slugify(value.asText()) : "";
            if (slug.isEmpty() || slug.length() > 60) {
                ctx.errors.add(where + "." + field + "[" + i + "]: must be a non-empty string of at most 60 characters");
            } else if (!result.contains(slug)) {
                result.add(slug);
            }
        }
        return result;
    }

    /** Sources are URL strings (the dataset's format) or {title, url} objects. */
    private List<ParsedRecipe.Source> parseSources(JsonNode array, String where, Context ctx) {
        List<ParsedRecipe.Source> result = new ArrayList<>();
        if (array == null || array.isNull()) {
            return result;
        }
        if (!array.isArray()) {
            ctx.errors.add(where + ".sources: must be an array");
            return result;
        }
        for (int i = 0; i < array.size(); i++) {
            JsonNode item = array.get(i);
            String at = where + ".sources[" + i + "]";
            String title = null;
            String url = null;
            if (item.isTextual()) {
                url = item.asText().trim();
            } else if (item.isObject()) {
                title = text(item, "title");
                url = text(item, "url");
            }
            if (url != null && url.isBlank()) {
                url = null;
            }
            if (url != null && !isHttpUrl(url)) {
                ctx.errors.add(at + ": \"" + url + "\" is not an http(s) URL");
                continue;
            }
            if (url != null && url.length() > 1000) {
                ctx.errors.add(at + ": URL must be at most 1000 characters");
                continue;
            }
            if (title == null || title.isBlank()) {
                title = url == null ? null : titleFromUrl(url);
            }
            if (title == null) {
                ctx.errors.add(at + ": must be a URL string or an object with a title and/or url");
                continue;
            }
            result.add(new ParsedRecipe.Source(title.length() > 300 ? title.substring(0, 300) : title, url));
        }
        return result;
    }

    private List<String> parseAccent(JsonNode node, String where, Context ctx) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (!node.isArray() || node.size() != 2
                || !HEX_COLOR.matcher(node.get(0).asText()).matches()
                || !HEX_COLOR.matcher(node.get(1).asText()).matches()) {
            ctx.errors.add(where + ".accent: must be two hex colours like [\"#2f9e44\", \"#a9e34b\"]");
            return null;
        }
        return List.of(node.get(0).asText(), node.get(1).asText());
    }

    /** Dietary flags are curated in the dataset; flag the ones its own rules (data/README.md) contradict. */
    private void checkDietaryConsistency(String where, List<String> dietary, List<ParsedRecipe.Ingredient> ingredients,
                                         ParsedRecipe.Nutrition nutrition, Context ctx) {
        if (dietary.contains("vegan") && !dietary.contains("dairy-free")) {
            ctx.warnings.add(where + ".dietary: vegan recipes should also be dairy-free");
        }
        if (dietary.contains("low-sugar") && nutrition.sugarG() != null
                && nutrition.sugarG().compareTo(LOW_SUGAR_MAX_G) > 0) {
            ctx.warnings.add(where + ".dietary: low-sugar but sugarG is " + nutrition.sugarG()
                    + " (> " + LOW_SUGAR_MAX_G + ")");
        }
        if (dietary.contains("high-protein") && nutrition.proteinG() != null
                && nutrition.proteinG().compareTo(HIGH_PROTEIN_MIN_G) < 0) {
            ctx.warnings.add(where + ".dietary: high-protein but proteinG is " + nutrition.proteinG()
                    + " (< " + HIGH_PROTEIN_MIN_G + ")");
        }
        if (dietary.contains("no-added-sugar")) {
            ingredients.stream()
                    .filter(i -> "sweetener".equals(i.category()))
                    .forEach(i -> ctx.warnings.add(where + ".dietary: no-added-sugar but contains sweetener \""
                            + i.name() + "\""));
        }
    }

    static String titleFromUrl(String url) {
        String host = URI.create(url).getHost();
        return host == null ? url : host.replaceFirst("^www\\.", "");
    }

    private static boolean isHttpUrl(String url) {
        try {
            URI uri = URI.create(url);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null && value.isTextual() ? value.asText().trim() : null;
    }

    private static String requiredText(JsonNode node, String field, int maxLength, String where, Context ctx) {
        JsonNode value = node.get(field);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            ctx.errors.add(where + "." + field + ": is required and must be a non-empty string");
            return null;
        }
        String text = value.asText().trim();
        if (text.length() > maxLength) {
            ctx.errors.add(where + "." + field + ": must be at most " + maxLength + " characters");
            return null;
        }
        return text;
    }

    /** Missing, null and "" all become null. */
    private static String optionalText(JsonNode node, String field, int maxLength, String where, Context ctx) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        if (!value.isTextual()) {
            ctx.errors.add(where + "." + field + ": must be a string");
            return null;
        }
        String text = value.asText().trim();
        if (text.length() > maxLength) {
            ctx.errors.add(where + "." + field + ": must be at most " + maxLength + " characters");
            return null;
        }
        return text.isEmpty() ? null : text;
    }

    private static Integer positiveInt(JsonNode node, String field, String where, Context ctx) {
        JsonNode value = node.get(field);
        if (value == null || !value.canConvertToExactIntegral() || !value.canConvertToInt() || value.asInt() < 1) {
            ctx.errors.add(where + "." + field + ": must be a whole number of at least 1");
            return null;
        }
        return value.asInt();
    }

    static final class Context {
        final List<ParsedRecipe> recipes = new ArrayList<>();
        final List<String> errors = new ArrayList<>();
        final List<String> warnings = new ArrayList<>();

        DatasetValidationResult result() {
            return new DatasetValidationResult(List.copyOf(recipes), List.copyOf(errors), List.copyOf(warnings));
        }
    }
}
