package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

/**
 * Request payload for {@code imbot.v2.Chat.add}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatAddRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private ChatAddFields fields;

    public static ChatAddRequest of(ChatAddFields fields) {
        return ChatAddRequest.builder()
                .fields(fields)
                .build();
    }

    public static ChatAddRequest of(String title) {
        return ChatAddRequest.builder()
                .fields(ChatAddFields.of(title))
                .build();
    }

    public static ChatAddRequest of(String title, List<Long> userIds) {
        return ChatAddRequest.builder()
                .fields(ChatAddFields.of(title, userIds))
                .build();
    }
}
