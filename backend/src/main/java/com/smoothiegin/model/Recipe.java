package com.smoothiegin.model;

import java.util.List;

public class Recipe {

    private Long id;
    private String slug;
    private String name;
    private String tagline;
    private int calories;
    private int proteinG;
    private List<String> ingredients;
    private List<String> steps;

    public Recipe() {
    }

    public Recipe(Long id, String slug, String name, String tagline, int calories, int proteinG,
                  List<String> ingredients, List<String> steps) {
        this.id = id;
        this.slug = slug;
        this.name = name;
        this.tagline = tagline;
        this.calories = calories;
        this.proteinG = proteinG;
        this.ingredients = ingredients;
        this.steps = steps;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public int getProteinG() {
        return proteinG;
    }

    public void setProteinG(int proteinG) {
        this.proteinG = proteinG;
    }

    public List<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
    }

    public List<String> getSteps() {
        return steps;
    }

    public void setSteps(List<String> steps) {
        this.steps = steps;
    }
}
