package io.github.bitrix24.bots.api.model.method.message.attach;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Display mode options for items in an {@code ATTACH} {@code GRID} block.
 */
public enum AttachGridDisplay {

    /**
     * Each item is rendered as a separate block on a new line.
     */
    BLOCK,

    /**
     * Items are rendered inline as cards and wrap when space is insufficient.
     */
    LINE,

    /**
     * Two-column layout: {@code NAME} on the left, {@code VALUE} on the right.
     */
    ROW,

    /**
     * Legacy table mode (treated as {@link #BLOCK} on mobile; prefer {@link #ROW}).
     */
    TABLE,

    /**
     * Legacy alias for {@link #LINE}.
     */
    @Deprecated
    CARD,

    /**
     * Legacy alias for {@link #ROW}.
     */
    @Deprecated
    COLUMN;

    /**
     * Safely parses a display mode string into an {@link AttachGridDisplay}.
     *
     * @param value display mode string
     * @return matching {@link AttachGridDisplay} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static AttachGridDisplay fromString(String value) {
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
