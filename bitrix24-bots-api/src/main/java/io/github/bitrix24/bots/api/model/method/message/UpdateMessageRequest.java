package io.github.bitrix24.bots.api.model.method.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.model.method.message.keyboard.Keyboard;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code imbot.v2.Chat.Message.update}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UpdateMessageRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private Long messageId;
    private UpdateMessageFields fields;

    public static UpdateMessageRequest of(Long messageId, UpdateMessageFields fields) {
        return UpdateMessageRequest.builder()
                .messageId(messageId)
                .fields(fields)
                .build();
    }

    public static UpdateMessageRequest of(Long messageId, String message) {
        return UpdateMessageRequest.builder()
                .messageId(messageId)
                .fields(UpdateMessageFields.of(message))
                .build();
    }

    public static UpdateMessageRequest of(Long messageId, String message, Keyboard keyboard) {
        return UpdateMessageRequest.builder()
                .messageId(messageId)
                .fields(UpdateMessageFields.of(message, keyboard))
                .build();
    }
}
