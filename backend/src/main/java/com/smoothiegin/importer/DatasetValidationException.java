package com.smoothiegin.importer;

import java.util.List;

public class DatasetValidationException extends RuntimeException {

    private final List<String> errors;

    public DatasetValidationException(String source, List<String> errors) {
        super("Recipe dataset " + source + " is invalid (" + errors.size() + " error(s)):\n  - "
                + String.join("\n  - ", errors.stream().limit(50).toList())
                + (errors.size() > 50 ? "\n  ... and " + (errors.size() - 50) + " more" : ""));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
