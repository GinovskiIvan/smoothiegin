package com.smoothiegin.dto;

import java.math.BigDecimal;

/** Approximate values per serving. */
public record NutritionDto(Integer calories, BigDecimal proteinG, BigDecimal carbsG, BigDecimal fatG,
                           BigDecimal fiberG, BigDecimal sugarG) {
}
