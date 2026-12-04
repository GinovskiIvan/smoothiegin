package com.smoothiegin.repository;

import com.smoothiegin.model.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    Optional<Ingredient> findBySlug(String slug);

    /** Ingredients used by at least one recipe, most used first. */
    @Query("""
            select new com.smoothiegin.repository.IngredientUsage(i.slug, i.name, i.category, count(distinct ri.recipe.id))
            from RecipeIngredient ri join ri.ingredient i
            group by i.id, i.slug, i.name, i.category
            order by count(distinct ri.recipe.id) desc, i.name asc
            """)
    List<IngredientUsage> findUsage();
}
