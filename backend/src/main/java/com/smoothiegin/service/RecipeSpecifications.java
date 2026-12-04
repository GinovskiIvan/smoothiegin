package com.smoothiegin.service;

import com.smoothiegin.model.Ingredient;
import com.smoothiegin.model.Recipe;
import com.smoothiegin.model.RecipeIngredient;
import com.smoothiegin.model.Tag;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Translates {@link RecipeSearchCriteria} into a JPA predicate. Collection filters use EXISTS
 * subqueries rather than joins so the main query never returns duplicate rows and the count
 * query stays simple.
 */
final class RecipeSpecifications {

    private static final char ESCAPE = '\\';

    private RecipeSpecifications() {
    }

    static Specification<Recipe> matching(RecipeSearchCriteria c) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (c.type() != null) {
                predicates.add(cb.equal(root.get("type"), c.type()));
            }
            if (c.maxPrepMinutes() != null) {
                predicates.add(cb.le(root.get("prepMinutes"), c.maxPrepMinutes()));
            }
            Expression<Integer> calories = root.get("nutrition").get("calories");
            if (c.minCalories() != null) {
                predicates.add(cb.ge(calories, c.minCalories()));
            }
            if (c.maxCalories() != null) {
                predicates.add(cb.le(calories, c.maxCalories()));
            }

            for (String term : SearchTerms.split(c.query())) {
                predicates.add(matchesText(root, query, cb, term));
            }
            for (String slug : c.dietary()) {
                predicates.add(hasAnyTag(root, query, cb, List.of(slug)));
            }
            for (String slug : c.tags()) {
                predicates.add(hasAnyTag(root, query, cb, List.of(slug)));
            }
            if (!c.goals().isEmpty()) {
                predicates.add(hasAnyTag(root, query, cb, c.goals()));
            }
            for (String term : c.include()) {
                predicates.add(hasIngredient(root, query, cb, term));
            }
            for (String term : c.exclude()) {
                predicates.add(cb.not(hasIngredient(root, query, cb, term)));
            }

            // The count query runs through the same specification and must not be ordered.
            if (!Long.class.equals(query.getResultType()) && !long.class.equals(query.getResultType())) {
                query.orderBy(c.sort().orders(root, cb));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    /** A search word must appear in the name, description, an ingredient name or a tag label. */
    private static Predicate matchesText(Root<Recipe> root, CriteriaQuery<?> query, CriteriaBuilder cb, String term) {
        List<Predicate> anyOf = new ArrayList<>();
        for (String variant : SearchTerms.variants(term)) {
            String pattern = SearchTerms.containsPattern(variant);
            anyOf.add(cb.like(cb.lower(root.get("name")), pattern, ESCAPE));
            anyOf.add(cb.like(cb.lower(root.get("description")), pattern, ESCAPE));

            Subquery<Long> tagMatch = query.subquery(Long.class);
            Join<Recipe, Tag> tag = tagMatch.correlate(root).join("tags");
            tagMatch.select(tag.get("id")).where(cb.like(cb.lower(tag.get("label")), pattern, ESCAPE));
            anyOf.add(cb.exists(tagMatch));
        }
        anyOf.add(hasIngredient(root, query, cb, term));
        return cb.or(anyOf.toArray(Predicate[]::new));
    }

    private static Predicate hasAnyTag(Root<Recipe> root, CriteriaQuery<?> query, CriteriaBuilder cb,
                                       Collection<String> slugs) {
        Subquery<Long> sub = query.subquery(Long.class);
        Join<Recipe, Tag> tag = sub.correlate(root).join("tags");
        sub.select(tag.get("id")).where(tag.get("slug").in(slugs));
        return cb.exists(sub);
    }

    /** Case-insensitive substring match on ingredient names, so "banana" matches "Frozen banana". */
    private static Predicate hasIngredient(Root<Recipe> root, CriteriaQuery<?> query, CriteriaBuilder cb, String term) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root<RecipeIngredient> line = sub.from(RecipeIngredient.class);
        Join<RecipeIngredient, Ingredient> ingredient = line.join("ingredient");
        Expression<String> name = cb.lower(ingredient.get("name"));

        List<Predicate> nameMatches = new ArrayList<>();
        for (String variant : SearchTerms.variants(term)) {
            nameMatches.add(cb.like(name, SearchTerms.containsPattern(variant), ESCAPE));
        }
        sub.select(line.get("id")).where(
                cb.equal(line.get("recipe"), root),
                cb.or(nameMatches.toArray(Predicate[]::new)));
        return cb.exists(sub);
    }
}
