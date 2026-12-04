package com.smoothiegin.dto;

import com.smoothiegin.model.Tag;
import com.smoothiegin.model.TagKind;

public record TagDto(String slug, String label, TagKind kind) {

    public static TagDto from(Tag tag) {
        return new TagDto(tag.getSlug(), tag.getLabel(), tag.getKind());
    }
}
