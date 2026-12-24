package io.github.bitrix24.bots.api.model.method.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Reaction change actions reported in {@code ONIMBOTV2REACTIONCHANGE} and {@code ONIMV2REACTIONCHANGE} events.
 */
public enum ReactionAction {

    ADD("add"),
    DELETE("delete"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    ReactionAction(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ReactionAction fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (ReactionAction action : values()) {
            if (action.value.equals(normalized)) {
                return action;
            }
        }
        return UNKNOWN;
    }
}
