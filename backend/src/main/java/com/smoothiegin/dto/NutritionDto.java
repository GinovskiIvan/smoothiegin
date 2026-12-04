package com.smoothiegin.dto;

import java.math.BigDecimal;

/** Values per serving; {@code isEstimate} is true for approximations. */
public record NutritionDto(Integer calories, BigDecimal proteinG, BigDecimal carbsG, BigDecimal fatG,
                           BigDecimal fiberG, BigDecimal sugarG, boolean isEstimate) {
}
