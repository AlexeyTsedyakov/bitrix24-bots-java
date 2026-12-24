package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.method.revision.RevisionGetResult;

/**
 * Client interface for {@code imbot.v2.Revision.*} methods.
 */
public interface RevisionApi {

    /**
     * Retrieves REST API and messenger client protocol revision numbers via {@code imbot.v2.Revision.get}.
     */
    BitrixResponse<RevisionGetResult> get();
}
