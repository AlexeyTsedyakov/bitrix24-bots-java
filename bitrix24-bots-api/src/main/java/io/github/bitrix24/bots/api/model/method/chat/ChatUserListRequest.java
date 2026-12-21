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
 * Request payload for {@code imbot.v2.Chat.User.list}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatUserListRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private String dialogId;
    private ChatUserListOrder order;
    private Integer limit;

    public static ChatUserListRequest of(String dialogId) {
        return ChatUserListRequest.builder()
                .dialogId(dialogId)
                .build();
    }

    public static ChatUserListRequest of(String dialogId, Integer limit) {
        return ChatUserListRequest.builder()
                .dialogId(dialogId)
                .limit(limit)
                .build();
    }

    public static ChatUserListRequest of(String dialogId, ChatUserListOrder order, Integer limit) {
        return ChatUserListRequest.builder()
                .dialogId(dialogId)
                .order(order)
                .limit(limit)
                .build();
    }
}
