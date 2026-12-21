package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.model.common.SortOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Sort order specification for {@code imbot.v2.Chat.User.list}.
 * If multiple fields are set, Bitrix24 applies only the highest-priority one in declaration order.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatUserListOrder {

    private SortOrder id;
    private SortOrder lastSendMessageId;
    private SortOrder userId;

    public static ChatUserListOrder byId(SortOrder direction) {
        return ChatUserListOrder.builder()
                .id(direction)
                .build();
    }

    public static ChatUserListOrder byLastSendMessageId(SortOrder direction) {
        return ChatUserListOrder.builder()
                .lastSendMessageId(direction)
                .build();
    }

    public static ChatUserListOrder byUserId(SortOrder direction) {
        return ChatUserListOrder.builder()
                .userId(direction)
                .build();
    }
}
