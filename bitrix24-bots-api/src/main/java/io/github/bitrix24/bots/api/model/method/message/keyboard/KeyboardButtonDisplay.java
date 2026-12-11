package io.github.bitrix24.bots.api.model.method.message.keyboard;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Layout display modes for {@link KeyboardButton#getDisplay()}.
 */
public enum KeyboardButtonDisplay {

    /**
     * Display buttons inline in a row.
     */
    LINE,

    /**
     * Display button as a full-width block (default).
     */
    BLOCK;

    /**
     * Safely parses a display mode string into a {@link KeyboardButtonDisplay}.
     *
     * @param value display mode string
     * @return matching {@link KeyboardButtonDisplay} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static KeyboardButtonDisplay fromString(String value) {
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
