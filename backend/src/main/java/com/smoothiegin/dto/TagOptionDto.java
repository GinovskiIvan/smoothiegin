package com.smoothiegin.dto;

import com.smoothiegin.model.TagKind;

public record TagOptionDto(String slug, String label, TagKind kind, long recipeCount) {
}
