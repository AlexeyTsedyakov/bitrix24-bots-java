package io.github.bitrix24.bots.api.model.method.message.keyboard;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Client-side action types supported by {@link KeyboardButton#getAction()}.
 */
public enum KeyboardButtonAction {

    /**
     * Insert text into the chat input field.
     */
    PUT,

    /**
     * Send text to the chat.
     */
    SEND,

    /**
     * Copy text to the clipboard.
     */
    COPY,

    /**
     * Initiate a phone call.
     */
    CALL,

    /**
     * Open a specified dialog or user chat.
     */
    DIALOG,

    /**
     * Internal service action ({@code "LIVECHAT"}).
     */
    LIVECHAT,

    /**
     * Internal service action ({@code "HELP"}).
     */
    HELP;

    /**
     * Safely parses an action string into a {@link KeyboardButtonAction}.
     *
     * @param value action string
     * @return matching {@link KeyboardButtonAction} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static KeyboardButtonAction fromString(String value) {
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
