package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Sort direction used in Bitrix24 REST API {@code order} parameters.
 */
public enum SortOrder {

    /**
     * Ascending sort order ({@code "ASC"}).
     */
    ASC,

    /**
     * Descending sort order ({@code "DESC"}).
     */
    DESC;

    /**
     * Safely parses a sort direction string into a {@link SortOrder}.
     *
     * @param value sort direction string
     * @return matching {@link SortOrder} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static SortOrder fromString(String value) {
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
