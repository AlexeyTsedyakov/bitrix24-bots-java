package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Standard Bitrix24 boolean string flag ({@code "Y"} / {@code "N"}).
 */
public enum BitrixFlag {

    /**
     * Affirmative / enabled flag ({@code "Y"}).
     */
    Y,

    /**
     * Negative / disabled flag ({@code "N"}).
     */
    N;

    /**
     * Converts this flag to a primitive boolean.
     *
     * @return {@code true} for {@link #Y}, {@code false} for {@link #N}
     */
    public boolean toBoolean() {
        return this == Y;
    }

    /**
     * Converts a boolean value to a {@link BitrixFlag}.
     *
     * @param value boolean flag
     * @return {@link #Y} if {@code true}, {@link #N} if {@code false}
     */
    public static BitrixFlag of(boolean value) {
        return value ? Y : N;
    }

    /**
     * Safely parses a {@code "Y"}/{@code "N"} flag string into a {@link BitrixFlag}.
     *
     * @param value flag string
     * @return matching {@link BitrixFlag} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static BitrixFlag fromString(String value) {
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
