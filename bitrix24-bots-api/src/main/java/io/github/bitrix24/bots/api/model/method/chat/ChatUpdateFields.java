package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Fields used in {@link ChatUpdateRequest} for {@code imbot.v2.Chat.update}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatUpdateFields {

    private String title;
    private String description;
    private ChatColor color;
    private String avatar;

    public static ChatUpdateFields of(String title) {
        return ChatUpdateFields.builder()
                .title(title)
                .build();
    }
}
