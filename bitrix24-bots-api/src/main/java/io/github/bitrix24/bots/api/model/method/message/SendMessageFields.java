package io.github.bitrix24.bots.api.model.method.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.json.KeyboardEmptyFilter;
import io.github.bitrix24.bots.api.model.method.message.attach.Attach;
import io.github.bitrix24.bots.api.model.method.message.keyboard.Keyboard;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Fields payload for {@code imbot.v2.Chat.Message.send}.
 */
@Data
@Builder
@NoArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SendMessageFields {

    public static final int MAX_FORWARD_IDS = 100;

    private String message;
    private Attach attach;

    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = KeyboardEmptyFilter.class)
    private Keyboard keyboard;

    private Boolean system;
    private Boolean urlPreview;
    private Long replyId;
    private String templateId;
    private Object forwardIds;

    public SendMessageFields(
            String message,
            Attach attach,
            Keyboard keyboard,
            Boolean system,
            Boolean urlPreview,
            Long replyId,
            String templateId,
            Object forwardIds
    ) {
        validateForwardIds(forwardIds);
        this.message = message;
        this.attach = attach;
        this.keyboard = keyboard;
        this.system = system;
        this.urlPreview = urlPreview;
        this.replyId = replyId;
        this.templateId = templateId;
        this.forwardIds = forwardIds;
    }

    public void setForwardIds(Object forwardIds) {
        validateForwardIds(forwardIds);
        this.forwardIds = forwardIds;
    }

    public SendMessageFields forwardIdMap(Map<String, Long> forwardIds) {
        setForwardIds(forwardIds);
        return this;
    }

    public SendMessageFields forwardIdList(List<Long> forwardIds) {
        setForwardIds(forwardIds);
        return this;
    }

    public static SendMessageFields of(String message) {
        return SendMessageFields.builder()
                .message(message)
                .build();
    }

    public static SendMessageFields of(String message, Keyboard keyboard) {
        return SendMessageFields.builder()
                .message(message)
                .keyboard(keyboard)
                .build();
    }

    private static void validateForwardIds(Object forwardIds) {
        if (forwardIds instanceof Map<?, ?> map) {
            validateForwardIdsCount(map.size());
        } else if (forwardIds instanceof Collection<?> collection) {
            validateForwardIdsCount(collection.size());
        }
    }

    private static void validateForwardIdsCount(int count) {
        if (count > MAX_FORWARD_IDS) {
            throw new IllegalArgumentException(
                    "forwardIds cannot contain more than " + MAX_FORWARD_IDS + " entries");
        }
    }

    public static class SendMessageFieldsBuilder {
        public SendMessageFieldsBuilder forwardIdMap(Map<String, Long> forwardIds) {
            this.forwardIds = forwardIds;
            return this;
        }

        public SendMessageFieldsBuilder forwardIdList(List<Long> forwardIds) {
            this.forwardIds = forwardIds;
            return this;
        }
    }
}
