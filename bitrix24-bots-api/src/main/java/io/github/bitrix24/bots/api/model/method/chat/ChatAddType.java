package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Chat types accepted by {@code imbot.v2.Chat.add} ({@code fields.type}).
 */
public enum ChatAddType {

    /**
     * Private group chat (default).
     */
    CHAT("chat"),

    /**
     * Open group chat that any employee can join.
     */
    OPEN("open");

    private final String value;

    ChatAddType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * Safely parses a chat type string into a {@link ChatAddType}.
     *
     * @param value chat type string
     * @return matching {@link ChatAddType} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static ChatAddType fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (ChatAddType type : values()) {
            if (type.value.equals(normalized)) {
                return type;
            }
        }
        return null;
    }
}
