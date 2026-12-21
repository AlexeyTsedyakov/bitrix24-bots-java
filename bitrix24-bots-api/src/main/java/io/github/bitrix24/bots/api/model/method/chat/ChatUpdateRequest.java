package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code imbot.v2.Chat.update}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatUpdateRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private String dialogId;
    private ChatUpdateFields fields;

    public static ChatUpdateRequest of(String dialogId, ChatUpdateFields fields) {
        return ChatUpdateRequest.builder()
                .dialogId(dialogId)
                .fields(fields)
                .build();
    }

    public static ChatUpdateRequest of(String dialogId, String title) {
        return ChatUpdateRequest.builder()
                .dialogId(dialogId)
                .fields(ChatUpdateFields.of(title))
                .build();
    }
}
