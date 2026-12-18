package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.method.chat.ChatAddFields;
import io.github.bitrix24.bots.api.model.method.chat.ChatAddRequest;
import io.github.bitrix24.bots.api.model.method.chat.ChatAddResult;

import java.util.List;

/**
 * Client interface for {@code imbot.v2.Chat.*} management methods.
 */
public interface ChatApi {

    /**
     * Creates a new group chat via {@code imbot.v2.Chat.add}.
     */
    BitrixResponse<ChatAddResult> add(ChatAddRequest request);

    default BitrixResponse<ChatAddResult> add(ChatAddFields fields) {
        return add(ChatAddRequest.of(fields));
    }

    default BitrixResponse<ChatAddResult> add(String title) {
        return add(ChatAddRequest.of(title));
    }

    default BitrixResponse<ChatAddResult> add(String title, List<Long> userIds) {
        return add(ChatAddRequest.of(title, userIds));
    }
}
