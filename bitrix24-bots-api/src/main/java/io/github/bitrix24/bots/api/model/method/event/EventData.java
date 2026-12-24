package io.github.bitrix24.bots.api.model.method.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.model.method.message.Reaction;
import io.github.bitrix24.bots.api.model.object.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;
import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * Unified data payload structure for Bitrix24 {@code imbot.v2} and {@code im.v2} events.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class EventData {

    private Bot bot;
    private Message message;
    private Chat chat;
    private User user;
    private Command command;
    private String dialogId;
    private Long messageId;
    private Reaction reaction;
    private ReactionAction action;
    private JsonNode context;
    private String language;
    private List<Message> additionalMessages;
}
