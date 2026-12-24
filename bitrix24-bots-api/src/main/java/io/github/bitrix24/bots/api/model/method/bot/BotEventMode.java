package io.github.bitrix24.bots.api.model.method.bot;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Event delivery modes supported by {@code imbot.v2.Bot.*}.
 */
public enum BotEventMode {

    FETCH("fetch"),
    WEBHOOK("webhook"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    BotEventMode(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static BotEventMode fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (BotEventMode mode : values()) {
            if (mode.value.equals(normalized)) {
                return mode;
            }
        }
        return UNKNOWN;
    }
}
