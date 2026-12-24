package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * File types reported in Bitrix24 {@link File} objects.
 */
public enum FileType {

    FILE("file"),
    IMAGE("image"),
    VIDEO("video"),
    AUDIO("audio"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    FileType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static FileType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (FileType type : values()) {
            if (type.value.equals(normalized)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
