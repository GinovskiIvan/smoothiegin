package com.smoothiegin.service;

import com.smoothiegin.dto.RecipeSummaryDto;
import com.smoothiegin.model.Recipe;
import com.smoothiegin.model.UserFavorite;
import com.smoothiegin.repository.RecipeRepository;
import com.smoothiegin.repository.UserFavoriteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteService {

    private final UserFavoriteRepository userFavoriteRepository;
    private final RecipeRepository recipeRepository;
    private final RecipeService recipeService;

    public FavoriteService(UserFavoriteRepository userFavoriteRepository, RecipeRepository recipeRepository,
                           RecipeService recipeService) {
        this.userFavoriteRepository = userFavoriteRepository;
        this.recipeRepository = recipeRepository;
        this.recipeService = recipeService;
    }

    @Transactional(readOnly = true)
    public List<RecipeSummaryDto> list(Long userId) {
        // Deduplicate recipes if Hibernate cartesian-product joins appear; order is newest first.
        Map<Long, Recipe> recipes = new LinkedHashMap<>();
        for (UserFavorite favorite : userFavoriteRepository.findByUserIdWithRecipe(userId)) {
            recipes.putIfAbsent(favorite.getRecipeId(), favorite.getRecipe());
        }
        return recipes.values().stream().map(recipeService::toSummaryDto).toList();
    }

    @Transactional
    public void add(Long userId, String slug) {
        Recipe recipe = recipeRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        if (userFavoriteRepository.existsByUserIdAndRecipeId(userId, recipe.getId())) {
            return;
        }
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setRecipeId(recipe.getId());
        favorite.setCreatedAt(Instant.now());
        userFavoriteRepository.save(favorite);
    }

    @Transactional
    public void remove(Long userId, String slug) {
        Recipe recipe = recipeRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipe not found"));
        if (!userFavoriteRepository.existsByUserIdAndRecipeId(userId, recipe.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found");
        }
        userFavoriteRepository.deleteByUserIdAndRecipeId(userId, recipe.getId());
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(Long userId, String slug) {
        return recipeRepository.findBySlug(slug)
                .map(recipe -> userFavoriteRepository.existsByUserIdAndRecipeId(userId, recipe.getId()))
                .orElse(false);
    }
}
