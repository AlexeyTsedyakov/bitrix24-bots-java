package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Execution context values for Bitrix24 {@link Command} invocations.
 */
public enum CommandContext {

    TEXTAREA("textarea"),
    KEYBOARD("keyboard"),
    MENU("menu"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    CommandContext(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CommandContext fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (CommandContext context : values()) {
            if (context.value.equals(normalized)) {
                return context;
            }
        }
        return UNKNOWN;
    }
}
