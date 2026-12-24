package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;

/**
 * Client interface for user-scoped {@code im.v2.*} chat methods (scope {@code im}).
 */
public interface ImApi {

    /**
     * Subscribes the current user to chat event recording via {@code im.v2.Event.subscribe}.
     */
    BitrixResponse<Boolean> subscribeEvents();

    /**
     * Unsubscribes the current user from chat event recording and clears queued events via {@code im.v2.Event.unsubscribe}.
     */
    BitrixResponse<Boolean> unsubscribeEvents();
}
