package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Participant role values used in Bitrix24 {@link Chat} and permissions models.
 */
public enum ChatRole {

    OWNER("owner"),
    MANAGER("manager"),
    MEMBER("member"),
    GUEST("guest"),
    NONE("none"),

    @JsonEnumDefaultValue
    UNKNOWN("unknown");

    private final String value;

    ChatRole(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ChatRole fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (ChatRole role : values()) {
            if (role.value.equals(normalized)) {
                return role;
            }
        }
        return UNKNOWN;
    }
}
