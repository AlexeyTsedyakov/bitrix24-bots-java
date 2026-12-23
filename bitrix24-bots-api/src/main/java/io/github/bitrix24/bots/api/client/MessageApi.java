package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.common.BooleanResult;
import io.github.bitrix24.bots.api.model.method.message.*;

/**
 * Client interface for {@code imbot.v2.Chat.Message.*} and related chat UI methods.
 */
public interface MessageApi {

    /**
     * Sends a message to a chat via {@code imbot.v2.Chat.Message.send}.
     */
    BitrixResponse<SendMessageResult> send(SendMessageRequest request);

    default BitrixResponse<SendMessageResult> send(String dialogId, String message) {
        return send(SendMessageRequest.of(dialogId, message));
    }

    default BitrixResponse<SendMessageResult> send(String dialogId, SendMessageFields fields) {
        return send(SendMessageRequest.of(dialogId, fields));
    }

    /**
     * Updates an existing message via {@code imbot.v2.Chat.Message.update}.
     */
    BitrixResponse<BooleanResult> update(UpdateMessageRequest request);

    default BitrixResponse<BooleanResult> update(Long messageId, String newMessage) {
        return update(UpdateMessageRequest.of(messageId, newMessage));
    }

    default BitrixResponse<BooleanResult> update(Long messageId, UpdateMessageFields fields) {
        return update(UpdateMessageRequest.of(messageId, fields));
    }

    /**
     * Deletes a message via {@code imbot.v2.Chat.Message.delete}.
     */
    BitrixResponse<BooleanResult> delete(DeleteMessageRequest request);

    default BitrixResponse<BooleanResult> delete(Long messageId) {
        return delete(DeleteMessageRequest.of(messageId));
    }

    default BitrixResponse<BooleanResult> delete(Long messageId, boolean complete) {
        return delete(DeleteMessageRequest.of(messageId, complete));
    }

    /**
     * Marks messages as read via {@code imbot.v2.Chat.Message.read}.
     */
    BitrixResponse<ReadMessageResult> read(ReadMessageRequest request);

    default BitrixResponse<ReadMessageResult> read(String dialogId) {
        return read(ReadMessageRequest.of(dialogId));
    }

    default BitrixResponse<ReadMessageResult> read(String dialogId, Long messageId) {
        return read(ReadMessageRequest.of(dialogId, messageId));
    }

    /**
     * Gets a message by ID via {@code imbot.v2.Chat.Message.get}.
     */
    BitrixResponse<GetMessageResult> get(GetMessageRequest request);

    default BitrixResponse<GetMessageResult> get(Long messageId) {
        return get(GetMessageRequest.of(messageId));
    }

    /**
     * Gets a message together with surrounding context messages via {@code imbot.v2.Chat.Message.getContext}.
     */
    BitrixResponse<GetMessageContextResult> getContext(GetMessageContextRequest request);

    default BitrixResponse<GetMessageContextResult> getContext(Long messageId) {
        return getContext(GetMessageContextRequest.of(messageId));
    }

    default BitrixResponse<GetMessageContextResult> getContext(Long messageId, Integer range) {
        return getContext(GetMessageContextRequest.of(messageId, range));
    }

    /**
     * Adds a bot reaction to a message via {@code imbot.v2.Chat.Message.Reaction.add}.
     */
    BitrixResponse<BooleanResult> addReaction(AddMessageReactionRequest request);

    default BitrixResponse<BooleanResult> addReaction(Long messageId, Reaction reaction) {
        return addReaction(AddMessageReactionRequest.of(messageId, reaction));
    }

    /**
     * Removes a bot reaction from a message via {@code imbot.v2.Chat.Message.Reaction.delete}.
     */
    BitrixResponse<BooleanResult> deleteReaction(DeleteMessageReactionRequest request);

    default BitrixResponse<BooleanResult> deleteReaction(Long messageId, Reaction reaction) {
        return deleteReaction(DeleteMessageReactionRequest.of(messageId, reaction));
    }

    /**
     * Sends typing/input action notification via {@code imbot.v2.Chat.InputAction.notify}.
     */
    BitrixResponse<BooleanResult> sendTyping(SendTypingRequest request);

    default BitrixResponse<BooleanResult> sendTyping(String dialogId) {
        return sendTyping(SendTypingRequest.of(dialogId));
    }

    default BitrixResponse<BooleanResult> sendTyping(String dialogId, int durationSeconds) {
        return sendTyping(SendTypingRequest.of(dialogId, durationSeconds));
    }

    default BitrixResponse<BooleanResult> sendTyping(String dialogId, StatusMessageCode statusMessageCode) {
        return sendTyping(SendTypingRequest.of(dialogId, statusMessageCode));
    }

    default BitrixResponse<BooleanResult> sendTyping(String dialogId, StatusMessageCode statusMessageCode, int durationSeconds) {
        return sendTyping(SendTypingRequest.of(dialogId, statusMessageCode, durationSeconds));
    }

    /**
     * Enables or disables the chat text input field via {@code imbot.v2.Chat.TextField.enabled}.
     */
    BitrixResponse<BooleanResult> setTextFieldEnabled(ChatTextFieldEnabledRequest request);

    default BitrixResponse<BooleanResult> setTextFieldEnabled(String dialogId, boolean enabled) {
        return setTextFieldEnabled(ChatTextFieldEnabledRequest.of(dialogId, enabled));
    }
}
