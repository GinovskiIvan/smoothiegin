package com.smoothiegin.service;

import com.smoothiegin.model.Recipe;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Sort orders offered by the list endpoint. {@link #PROTEIN} is the default.
 *
 * <p>Every order is total, so paging is stable: ties fall through to the next key and always end
 * with name and id. Recipes without nutrition data sort after the rest, on both PostgreSQL and H2
 * (the null handling is spelled out with a CASE expression rather than {@code NULLS LAST}).
 */
public enum RecipeSort {
    PROTEIN("protein", "Most protein first, then fewest calories, then name") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(
                    nullsLast(cb, protein(root)), cb.desc(protein(root)),
                    nullsLast(cb, calories(root)), cb.asc(calories(root)),
                    cb.asc(cb.lower(root.get("name"))), cb.asc(root.get("id")));
        }
    },
    PROTEIN_ASC("protein-asc", "Least protein first, then fewest calories, then name") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(
                    nullsLast(cb, protein(root)), cb.asc(protein(root)),
                    nullsLast(cb, calories(root)), cb.asc(calories(root)),
                    cb.asc(cb.lower(root.get("name"))), cb.asc(root.get("id")));
        }
    },
    CALORIES("calories", "Fewest calories first, then most protein, then name") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(
                    nullsLast(cb, calories(root)), cb.asc(calories(root)),
                    nullsLast(cb, protein(root)), cb.desc(protein(root)),
                    cb.asc(cb.lower(root.get("name"))), cb.asc(root.get("id")));
        }
    },
    CALORIES_DESC("calories-desc", "Most calories first, then most protein, then name") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(
                    nullsLast(cb, calories(root)), cb.desc(calories(root)),
                    nullsLast(cb, protein(root)), cb.desc(protein(root)),
                    cb.asc(cb.lower(root.get("name"))), cb.asc(root.get("id")));
        }
    },
    PREP_TIME("prep-time", "Shortest prep first, then most protein, then name") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(
                    cb.asc(root.get("prepMinutes")),
                    nullsLast(cb, protein(root)), cb.desc(protein(root)),
                    cb.asc(cb.lower(root.get("name"))), cb.asc(root.get("id")));
        }
    },
    NEWEST("newest", "Most recently added first") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(cb.desc(root.get("createdAt")), cb.desc(root.get("id")));
        }
    },
    NAME("name", "Name A to Z") {
        @Override
        List<Order> orders(Root<Recipe> root, CriteriaBuilder cb) {
            return List.of(cb.asc(cb.lower(root.get("name"))), cb.asc(root.get("id")));
        }
    };

    public static final RecipeSort DEFAULT = PROTEIN;

    private final String code;
    private final String description;

    RecipeSort(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String code() {
        return code;
    }

    public String description() {
        return description;
    }

    /** The ORDER BY clause for a query over {@code root}. */
    abstract List<Order> orders(Root<Recipe> root, CriteriaBuilder cb);

    /**
     * Accepts "prep-time", "prepTime", "prep_time", "protein-asc" and so on: case, hyphens,
     * underscores and spaces are ignored.
     */
    public static Optional<RecipeSort> fromCode(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = squash(value);
        return Arrays.stream(values())
                .filter(s -> squash(s.code).equals(wanted))
                .findFirst();
    }

    public static String allowedValues() {
        return Arrays.stream(values()).map(RecipeSort::code).collect(Collectors.joining(", "));
    }

    private static String squash(String value) {
        return value.replaceAll("[-_\\s]", "").toLowerCase(Locale.ROOT);
    }

    private static Expression<?> protein(Root<Recipe> root) {
        return root.get("nutrition").get("proteinG");
    }

    private static Expression<?> calories(Root<Recipe> root) {
        return root.get("nutrition").get("calories");
    }

    /** Sorts rows where {@code value} is null after the rest. */
    private static Order nullsLast(CriteriaBuilder cb, Expression<?> value) {
        return cb.asc(cb.<Integer>selectCase().when(cb.isNull(value), 1).otherwise(0));
    }
}
