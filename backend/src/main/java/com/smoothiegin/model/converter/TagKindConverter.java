package com.smoothiegin.model.converter;

import com.smoothiegin.model.TagKind;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class TagKindConverter implements AttributeConverter<TagKind, String> {

    @Override
    public String convertToDatabaseColumn(TagKind kind) {
        return kind == null ? null : kind.code();
    }

    @Override
    public TagKind convertToEntityAttribute(String code) {
        return code == null ? null : TagKind.fromCode(code)
                .orElseThrow(() -> new IllegalStateException("Unknown tag kind in database: " + code));
    }
}
