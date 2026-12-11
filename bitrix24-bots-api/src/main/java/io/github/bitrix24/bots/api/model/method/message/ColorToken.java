package io.github.bitrix24.bots.api.model.method.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Color scheme tokens supported by Bitrix24 {@code ATTACH}, {@code GRID}, and {@code KEYBOARD} buttons.
 */
public enum ColorToken {

    /**
     * Primary accent color token ({@code "primary"}).
     */
    PRIMARY("primary"),

    /**
     * Secondary accent color token ({@code "secondary"}).
     */
    SECONDARY("secondary"),

    /**
     * Alert/warning color token ({@code "alert"}).
     */
    ALERT("alert"),

    /**
     * Default base color token ({@code "base"}).
     */
    BASE("base");

    private final String value;

    ColorToken(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * Safely parses a color token string into a {@link ColorToken}.
     *
     * @param value color token string
     * @return matching {@link ColorToken} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static ColorToken fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (ColorToken token : values()) {
            if (token.value.equals(normalized)) {
                return token;
            }
        }
        return null;
    }
}
