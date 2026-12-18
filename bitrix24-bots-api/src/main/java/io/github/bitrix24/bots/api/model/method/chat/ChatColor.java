package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Locale;

/**
 * Chat color codes supported by {@code imbot.v2.Chat.add} and {@code imbot.v2.Chat.update}.
 */
public enum ChatColor {

    RED("red", "#df532d"),
    GREEN("green", "#64a513"),
    MINT("mint", "#4ba984"),
    LIGHT_BLUE("lightBlue", "#4ba5c3"),
    DARK_BLUE("darkBlue", "#3e99ce"),
    PURPLE("purple", "#8474c8"),
    AQUA("aqua", "#1eb4aa"),
    PINK("pink", "#f76187"),
    LIME("lime", "#58cc47"),
    BROWN("brown", "#ab7761"),
    AZURE("azure", "#29619b"),
    KHAKI("khaki", "#728f7a"),
    SAND("sand", "#ba9c7b"),
    MARENGO("marengo", "#556574"),
    GRAY("gray", "#909090"),
    GRAPHITE("graphite", "#5e5f5e");

    private final String value;
    private final String hex;

    ChatColor(String value, String hex) {
        this.value = value;
        this.hex = hex;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public String getHex() {
        return hex;
    }

    /**
     * Safely parses a color code or HEX string into a {@link ChatColor}.
     *
     * @param value color code (e.g. {@code "mint"}, {@code "lightBlue"}) or HEX string (e.g. {@code "#4ba984"})
     * @return matching {@link ChatColor} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static ChatColor fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        for (ChatColor color : values()) {
            if (color.value.toLowerCase(Locale.ROOT).equals(normalized)
                    || color.hex.equals(normalized)) {
                return color;
            }
        }
        return null;
    }
}
