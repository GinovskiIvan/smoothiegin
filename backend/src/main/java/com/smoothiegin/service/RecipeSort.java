package com.smoothiegin.service;

import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

/** Sort orders offered by the list endpoint. Every order ends with name and id so paging is stable. */
public enum RecipeSort {
    NEWEST("newest", Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))),
    PREP_TIME("prepTime", Sort.by(Sort.Order.asc("prepMinutes"), Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id"))),
    CALORIES("calories", Sort.by(Sort.Order.asc("nutrition.calories"), Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id"))),
    NAME("name", Sort.by(Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id")));

    private final String code;
    private final Sort sort;

    RecipeSort(String code, Sort sort) {
        this.code = code;
        this.sort = sort;
    }

    public String code() {
        return code;
    }

    public Sort toSort() {
        return sort;
    }

    /** Accepts "prepTime", "prep-time", "prep_time" and so on. */
    public static Optional<RecipeSort> fromCode(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String wanted = value.replaceAll("[-_\\s]", "").toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(s -> s.code.toLowerCase(Locale.ROOT).equals(wanted))
                .findFirst();
    }

    public static String allowedValues() {
        return Arrays.stream(values()).map(RecipeSort::code).collect(Collectors.joining(", "));
    }
}
