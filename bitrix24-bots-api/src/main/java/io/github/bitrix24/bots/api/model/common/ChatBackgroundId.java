package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Background theme identifiers supported for bot and chat dialogs.
 */
public enum ChatBackgroundId {

    AZURE("azure"),
    MINT("mint"),
    STEEL("steel"),
    SLATE("slate"),
    TEAL("teal"),
    CORNFLOWER("cornflower"),
    SKY("sky"),
    PEACH("peach"),
    FROST("frost"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    ChatBackgroundId(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ChatBackgroundId fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (ChatBackgroundId id : values()) {
            if (id.value.equals(normalized)) {
                return id;
            }
        }
        return UNKNOWN;
    }
}
