package com.smoothiegin.model;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;
import java.util.Optional;

public enum RecipeType {
    JUICE, SMOOTHIE;

    @JsonValue
    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Optional<RecipeType> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        for (RecipeType type : values()) {
            if (type.code().equalsIgnoreCase(code.trim())) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
