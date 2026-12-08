package com.smoothiegin.service;

import com.smoothiegin.dto.IngredientLineDto;
import com.smoothiegin.dto.IngredientOptionDto;
import com.smoothiegin.dto.NutritionDto;
import com.smoothiegin.dto.PageResponse;
import com.smoothiegin.dto.RecipeDetailDto;
import com.smoothiegin.dto.RecipeSummaryDto;
import com.smoothiegin.dto.SourceDto;
import com.smoothiegin.dto.TagDto;
import com.smoothiegin.dto.TagOptionDto;
import com.smoothiegin.model.Nutrition;
import com.smoothiegin.model.Recipe;
import com.smoothiegin.model.RecipeIngredient;
import com.smoothiegin.model.Tag;
import com.smoothiegin.model.TagKind;
import com.smoothiegin.repository.IngredientRepository;
import com.smoothiegin.repository.RecipeRepository;
import com.smoothiegin.repository.TagRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class RecipeService {

    static final int MAIN_INGREDIENT_COUNT = 4;

    private static final Comparator<Tag> TAG_ORDER = Comparator
            .comparing(Tag::getKind)
            .thenComparingInt(Tag::getSortOrder)
            .thenComparing(Tag::getLabel);

    private final RecipeRepository recipeRepository;
    private final TagRepository tagRepository;
    private final IngredientRepository ingredientRepository;

    public RecipeService(RecipeRepository recipeRepository, TagRepository tagRepository,
                         IngredientRepository ingredientRepository) {
        this.recipeRepository = recipeRepository;
        this.tagRepository = tagRepository;
        this.ingredientRepository = ingredientRepository;
    }

    public PageResponse<RecipeSummaryDto> search(RecipeSearchCriteria criteria) {
        PageRequest pageable = PageRequest.of(criteria.page() - 1, criteria.size());
        Page<Recipe> page = recipeRepository.findAll(RecipeSpecifications.matching(criteria), pageable);
        List<RecipeSummaryDto> items = page.getContent().stream().map(RecipeService::toSummary).toList();
        return new PageResponse<>(items, criteria.page(), criteria.size(), page.getTotalElements(), page.getTotalPages());
    }

    public Optional<RecipeDetailDto> findBySlug(String slug) {
        return recipeRepository.findBySlug(slug).map(RecipeService::toDetail);
    }

    public List<TagOptionDto> tags(TagKind kind) {
        return tagRepository.findUsage().stream()
                .map(row -> new TagOptionDto(row.getSlug(), row.getLabel(),
                        TagKind.fromCode(row.getKind()).orElse(TagKind.GENERAL), row.getRecipeCount()))
                .filter(tag -> kind == null || tag.kind() == kind)
                .toList();
    }

    public List<IngredientOptionDto> ingredients() {
        return ingredientRepository.findUsage().stream()
                .map(u -> new IngredientOptionDto(u.slug(), u.name(), u.category(), u.recipeCount()))
                .toList();
    }

    public RecipeSummaryDto toSummaryDto(Recipe r) {
        return toSummary(r);
    }

    private static RecipeSummaryDto toSummary(Recipe r) {
        Nutrition n = r.getNutrition();
        List<String> mainIngredients = r.getIngredients().stream()
                .limit(MAIN_INGREDIENT_COUNT)
                .map(line -> line.getIngredient().getName())
                .distinct()
                .toList();
        return new RecipeSummaryDto(r.getSlug(), r.getName(), r.getType(), r.getDescription(), r.getEmoji(),
                accent(r), r.getPrepMinutes(), r.getServings(),
                n == null ? null : n.getCalories(),
                n == null ? null : n.getProteinG(),
                n == null ? null : n.getSugarG(),
                mainIngredients, tags(r));
    }

    private static RecipeDetailDto toDetail(Recipe r) {
        Nutrition n = r.getNutrition();
        NutritionDto nutrition = n == null ? null : new NutritionDto(n.getCalories(), n.getProteinG(),
                n.getCarbsG(), n.getFatG(), n.getFiberG(), n.getSugarG(), n.isEstimate());
        List<IngredientLineDto> ingredients = r.getIngredients().stream().map(RecipeService::toLine).toList();
        List<SourceDto> sources = r.getSources().stream()
                .map(s -> new SourceDto(s.getTitle(), s.getUrl()))
                .sorted(Comparator.comparing(SourceDto::title, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return new RecipeDetailDto(r.getSlug(), r.getName(), r.getType(), r.getDescription(), r.getEmoji(),
                accent(r), r.getPrepMinutes(), r.getServings(), r.getHealthNote(), ingredients,
                List.copyOf(r.getSteps()), nutrition, tags(r), sources, r.getCreatedAt(), r.getUpdatedAt());
    }

    private static IngredientLineDto toLine(RecipeIngredient line) {
        return new IngredientLineDto(line.getIngredient().getName(), line.getIngredient().getSlug(),
                line.getIngredient().getCategory(),
                line.getQuantity() == null ? null : line.getQuantity().stripTrailingZeros(),
                line.getUnit(), line.getNotes());
    }

    private static List<TagDto> tags(Recipe r) {
        return r.getTags().stream().sorted(TAG_ORDER).map(TagDto::from).toList();
    }

    private static List<String> accent(Recipe r) {
        return r.getAccentFrom() == null || r.getAccentTo() == null
                ? null
                : List.of(r.getAccentFrom(), r.getAccentTo());
    }
}
