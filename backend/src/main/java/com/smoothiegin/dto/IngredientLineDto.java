package com.smoothiegin.dto;

import java.math.BigDecimal;

public record IngredientLineDto(String name, String slug, String category, BigDecimal quantity, String unit,
                                String notes) {
}
