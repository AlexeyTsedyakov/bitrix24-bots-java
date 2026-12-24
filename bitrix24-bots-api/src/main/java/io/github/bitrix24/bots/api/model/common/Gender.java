package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

import java.util.Locale;

/**
 * Gender values used in Bitrix24 user and bot profiles.
 */
public enum Gender {

    M,
    F,

    @JsonEnumDefaultValue
    UNKNOWN;

    @JsonCreator
    public static Gender fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "M" -> M;
            case "F" -> F;
            default -> UNKNOWN;
        };
    }
}
