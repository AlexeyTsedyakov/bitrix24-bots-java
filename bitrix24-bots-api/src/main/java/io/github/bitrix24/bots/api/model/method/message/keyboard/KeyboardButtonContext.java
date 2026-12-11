package io.github.bitrix24.bots.api.model.method.message.keyboard;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Display context options for {@link KeyboardButton#getContext()}.
 */
public enum KeyboardButtonContext {

    /**
     * Show button only on mobile devices.
     */
    MOBILE,

    /**
     * Show button only on desktop clients.
     */
    DESKTOP,

    /**
     * Show button on all platforms (default).
     */
    ALL;

    /**
     * Safely parses a context string into a {@link KeyboardButtonContext}.
     *
     * @param value context string
     * @return matching {@link KeyboardButtonContext} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static KeyboardButtonContext fromString(String value) {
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
