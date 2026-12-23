package io.github.bitrix24.bots.api.model.method.chat.ui;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code imbot.v2.Chat.TextField.enabled}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatTextFieldEnabledRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private String dialogId;
    private Boolean enabled;

    public static ChatTextFieldEnabledRequest of(String dialogId) {
        return ChatTextFieldEnabledRequest.builder()
                .dialogId(dialogId)
                .build();
    }

    public static ChatTextFieldEnabledRequest of(String dialogId, boolean enabled) {
        return ChatTextFieldEnabledRequest.builder()
                .dialogId(dialogId)
                .enabled(enabled)
                .build();
    }
}
