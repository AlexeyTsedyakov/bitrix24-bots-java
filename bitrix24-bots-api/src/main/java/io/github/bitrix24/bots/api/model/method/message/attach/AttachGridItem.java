package io.github.bitrix24.bots.api.model.method.message.attach;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.bitrix24.bots.api.model.method.message.ColorToken;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Single item inside a {@code GRID} block of a Bitrix24 {@link Attach} card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttachGridItem {

    @JsonProperty("DISPLAY")
    private AttachGridDisplay display;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("VALUE")
    private String value;

    @JsonProperty("WIDTH")
    private Integer width;

    @JsonProperty("HEIGHT")
    private Integer height;

    @JsonProperty("COLOR_TOKEN")
    private ColorToken colorToken;

    @JsonProperty("COLOR")
    private String color;

    @JsonProperty("LINK")
    private String link;

    @JsonProperty("USER_ID")
    private Long userId;

    @JsonProperty("CHAT_ID")
    private Long chatId;

    public static AttachGridItem of(String name, String value) {
        return AttachGridItem.builder()
                .name(name)
                .value(value)
                .build();
    }

    public static AttachGridItem of(AttachGridDisplay display, String name, String value) {
        return AttachGridItem.builder()
                .display(display)
                .name(name)
                .value(value)
                .build();
    }
}
