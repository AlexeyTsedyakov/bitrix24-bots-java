package io.github.bitrix24.bots.api.model.method.bot;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Bot types supported by {@code imbot.v2.Bot.*}.
 */
public enum BotType {

    BOT("bot"),
    NETWORK("network"),
    OPENLINE("openline"),
    SUPERVISOR("supervisor"),
    PERSONAL("personal"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    BotType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static BotType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (BotType type : values()) {
            if (type.value.equals(normalized)) {
                return type;
            }
        }
        return UNKNOWN;
    }
}
