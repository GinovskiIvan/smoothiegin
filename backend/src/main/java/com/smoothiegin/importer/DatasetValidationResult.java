package com.smoothiegin.importer;

import java.util.List;

/** Outcome of parsing a dataset file. Nothing is imported unless {@link #errors()} is empty. */
public record DatasetValidationResult(List<ParsedRecipe> recipes, List<String> errors, List<String> warnings) {

    public boolean isValid() {
        return errors.isEmpty();
    }
}
