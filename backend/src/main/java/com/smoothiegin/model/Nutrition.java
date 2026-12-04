package com.smoothiegin.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/** Approximate values per serving, stored in the recipe_nutrition table. */
@Embeddable
public class Nutrition {

    @Column(table = Recipe.NUTRITION_TABLE, name = "calories")
    private Integer calories;

    @Column(table = Recipe.NUTRITION_TABLE, name = "protein_g", precision = 6, scale = 1)
    private BigDecimal proteinG;

    @Column(table = Recipe.NUTRITION_TABLE, name = "carbs_g", precision = 6, scale = 1)
    private BigDecimal carbsG;

    @Column(table = Recipe.NUTRITION_TABLE, name = "fat_g", precision = 6, scale = 1)
    private BigDecimal fatG;

    @Column(table = Recipe.NUTRITION_TABLE, name = "fiber_g", precision = 6, scale = 1)
    private BigDecimal fiberG;

    @Column(table = Recipe.NUTRITION_TABLE, name = "sugar_g", precision = 6, scale = 1)
    private BigDecimal sugarG;

    @Column(table = Recipe.NUTRITION_TABLE, name = "is_estimate")
    private Boolean estimate;

    protected Nutrition() {
    }

    public Nutrition(Integer calories, BigDecimal proteinG, BigDecimal carbsG,
                     BigDecimal fatG, BigDecimal fiberG, BigDecimal sugarG, boolean estimate) {
        this.calories = calories;
        this.proteinG = proteinG;
        this.carbsG = carbsG;
        this.fatG = fatG;
        this.fiberG = fiberG;
        this.sugarG = sugarG;
        this.estimate = estimate;
    }

    public boolean isEstimate() {
        return estimate == null || estimate;
    }

    public Integer getCalories() {
        return calories;
    }

    public BigDecimal getProteinG() {
        return proteinG;
    }

    public BigDecimal getCarbsG() {
        return carbsG;
    }

    public BigDecimal getFatG() {
        return fatG;
    }

    public BigDecimal getFiberG() {
        return fiberG;
    }

    public BigDecimal getSugarG() {
        return sugarG;
    }
}
