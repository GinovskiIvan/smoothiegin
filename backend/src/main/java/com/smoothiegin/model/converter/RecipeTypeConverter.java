package com.smoothiegin.model.converter;

import com.smoothiegin.model.RecipeType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RecipeTypeConverter implements AttributeConverter<RecipeType, String> {

    @Override
    public String convertToDatabaseColumn(RecipeType type) {
        return type == null ? null : type.code();
    }

    @Override
    public RecipeType convertToEntityAttribute(String code) {
        return code == null ? null : RecipeType.fromCode(code)
                .orElseThrow(() -> new IllegalStateException("Unknown recipe type in database: " + code));
    }
}
