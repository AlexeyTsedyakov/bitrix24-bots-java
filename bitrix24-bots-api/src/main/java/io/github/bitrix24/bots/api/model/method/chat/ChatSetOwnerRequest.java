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
 * Request payload for {@code imbot.v2.Chat.setOwner}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatSetOwnerRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private String dialogId;
    private Long userId;

    public static ChatSetOwnerRequest of(String dialogId, Long userId) {
        return ChatSetOwnerRequest.builder()
                .dialogId(dialogId)
                .userId(userId)
                .build();
    }
}
