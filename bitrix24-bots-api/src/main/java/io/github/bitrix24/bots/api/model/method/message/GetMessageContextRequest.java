package io.github.bitrix24.bots.api.model.method.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code imbot.v2.Chat.Message.getContext}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetMessageContextRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private Long messageId;
    private Integer range;

    public static GetMessageContextRequest of(Long messageId) {
        return GetMessageContextRequest.builder()
                .messageId(messageId)
                .build();
    }

    public static GetMessageContextRequest of(Long messageId, Integer range) {
        return GetMessageContextRequest.builder()
                .messageId(messageId)
                .range(range)
                .build();
    }
}
