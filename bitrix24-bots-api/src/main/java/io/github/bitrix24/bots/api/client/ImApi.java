package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.method.event.EventGetResult;
import io.github.bitrix24.bots.api.model.method.im.ImEventGetRequest;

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

    /**
     * Retrieves pending user messenger events via {@code im.v2.Event.get}.
     */
    BitrixResponse<EventGetResult> getEvents(ImEventGetRequest request);

    default BitrixResponse<EventGetResult> getEvents() {
        return getEvents(ImEventGetRequest.builder().build());
    }

    default BitrixResponse<EventGetResult> getEvents(Long offset) {
        return getEvents(ImEventGetRequest.ofOffset(offset));
    }

    default BitrixResponse<EventGetResult> getEvents(Long offset, int limit) {
        return getEvents(ImEventGetRequest.builder().offset(offset).limit(limit).build());
    }
}
