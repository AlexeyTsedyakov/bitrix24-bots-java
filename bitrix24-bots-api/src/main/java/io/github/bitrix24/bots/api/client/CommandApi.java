package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.common.BooleanResult;
import io.github.bitrix24.bots.api.model.method.command.*;

/**
 * Client interface for {@code imbot.v2.Command.*} methods.
 */
public interface CommandApi {

    /**
     * Registers a bot slash command via {@code imbot.v2.Command.register}.
     */
    BitrixResponse<CommandRegisterResult> register(CommandRegisterRequest request);

    default BitrixResponse<CommandRegisterResult> register(CommandRegisterFields fields) {
        return register(CommandRegisterRequest.of(fields));
    }

    default BitrixResponse<CommandRegisterResult> register(String command, String title) {
        return register(CommandRegisterFields.of(command, title));
    }

    /**
     * Updates an existing bot slash command via {@code imbot.v2.Command.update}.
     */
    BitrixResponse<CommandUpdateResult> update(CommandUpdateRequest request);

    default BitrixResponse<CommandUpdateResult> update(Long commandId, CommandUpdateFields fields) {
        return update(CommandUpdateRequest.of(commandId, fields));
    }

    /**
     * Lists all slash commands registered for the bot via {@code imbot.v2.Command.list}.
     */
    BitrixResponse<CommandListResult> list(CommandListRequest request);

    default BitrixResponse<CommandListResult> list() {
        return list(CommandListRequest.builder().build());
    }

    /**
     * Unregisters/deletes a slash command via {@code imbot.v2.Command.unregister}.
     */
    BitrixResponse<BooleanResult> unregister(CommandUnregisterRequest request);

    default BitrixResponse<BooleanResult> unregister(Long commandId) {
        return unregister(CommandUnregisterRequest.of(commandId));
    }

    /**
     * Answers a slash command execution via {@code imbot.v2.Command.answer}.
     */
    BitrixResponse<BooleanResult> answer(CommandAnswerRequest request);

    default BitrixResponse<BooleanResult> answer(Long commandId, Long messageId, String dialogId, String message) {
        return answer(CommandAnswerRequest.of(commandId, messageId, dialogId, message));
    }

    default BitrixResponse<BooleanResult> answer(Long commandId, Long messageId, String dialogId, CommandAnswerFields fields) {
        return answer(CommandAnswerRequest.builder()
                .commandId(commandId)
                .messageId(messageId)
                .dialogId(dialogId)
                .fields(fields)
                .build());
    }
}
