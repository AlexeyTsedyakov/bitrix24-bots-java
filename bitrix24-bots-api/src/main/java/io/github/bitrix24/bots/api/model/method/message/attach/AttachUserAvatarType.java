package io.github.bitrix24.bots.api.model.method.message.attach;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Fallback avatar placeholder types for an {@code ATTACH} {@code USER} block when {@code AVATAR} is omitted.
 */
public enum AttachUserAvatarType {

    /**
     * User placeholder avatar.
     */
    USER,

    /**
     * Chat placeholder avatar.
     */
    CHAT,

    /**
     * Bot placeholder avatar.
     */
    BOT;

    /**
     * Safely parses an avatar type string into an {@link AttachUserAvatarType}.
     *
     * @param value avatar type string
     * @return matching {@link AttachUserAvatarType} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static AttachUserAvatarType fromString(String value) {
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
