package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Request payload for {@code imbot.v2.Chat.Manager.add}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatManagerAddRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private String dialogId;
    private List<Long> userIds;

    public static ChatManagerAddRequest of(String dialogId, List<Long> userIds) {
        return ChatManagerAddRequest.builder()
                .dialogId(dialogId)
                .userIds(userIds)
                .build();
    }

    public static ChatManagerAddRequest of(String dialogId, Long... userIds) {
        return of(dialogId, userIds == null ? Collections.emptyList() : Arrays.asList(userIds));
    }
}
