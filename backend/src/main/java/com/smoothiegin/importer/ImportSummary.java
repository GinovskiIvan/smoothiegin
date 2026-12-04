package com.smoothiegin.importer;

import java.util.List;

public record ImportSummary(int recipesCreated, int recipesUpdated, int ingredientsCreated, int tagsCreated,
                            int sourcesCreated, List<String> warnings) {

    public int recipesImported() {
        return recipesCreated + recipesUpdated;
    }
}
