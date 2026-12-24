package io.github.bitrix24.bots.api.model.method.event;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Bitrix24 portal license status values reported in event {@link Auth#getStatus()}.
 */
public enum AuthStatus {

    LOCAL("L"),
    FREE("F"),
    SUBSCRIPTION("S"),

    @JsonEnumDefaultValue
    UNKNOWN("UNKNOWN");

    private final String value;

    AuthStatus(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static AuthStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        for (AuthStatus status : values()) {
            if (status.value.toUpperCase(Locale.ROOT).equals(normalized)
                    || status.name().equals(normalized)) {
                return status;
            }
        }
        return UNKNOWN;
    }
}
