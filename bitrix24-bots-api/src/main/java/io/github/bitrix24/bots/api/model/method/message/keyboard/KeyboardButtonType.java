package io.github.bitrix24.bots.api.model.method.message.keyboard;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Type of a {@link KeyboardButton} element in a Bitrix24 keyboard.
 */
public enum KeyboardButtonType {

    /**
     * Line break separator button ({@code "NEWLINE"}).
     */
    NEWLINE,

    /**
     * Standard interactive button ({@code "BUTTON"}, returned in server responses).
     */
    BUTTON;

    /**
     * Safely parses a button type string into a {@link KeyboardButtonType}.
     *
     * @param value button type string
     * @return matching {@link KeyboardButtonType} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static KeyboardButtonType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        try {
            return valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
