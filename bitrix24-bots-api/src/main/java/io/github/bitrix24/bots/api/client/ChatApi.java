package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.common.BooleanResult;
import io.github.bitrix24.bots.api.model.method.chat.*;
import io.github.bitrix24.bots.api.model.method.chat.ui.*;
import io.github.bitrix24.bots.api.model.object.User;

import java.util.List;

/**
 * Client interface for {@code imbot.v2.Chat.*} management and chat UI methods.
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

    /**
     * Gets chat information via {@code imbot.v2.Chat.get}.
     */
    BitrixResponse<ChatGetResult> get(ChatGetRequest request);

    default BitrixResponse<ChatGetResult> get(String dialogId) {
        return get(ChatGetRequest.of(dialogId));
    }

    /**
     * Updates group chat properties via {@code imbot.v2.Chat.update}.
     */
    BitrixResponse<BooleanResult> update(ChatUpdateRequest request);

    default BitrixResponse<BooleanResult> update(String dialogId, ChatUpdateFields fields) {
        return update(ChatUpdateRequest.of(dialogId, fields));
    }

    default BitrixResponse<BooleanResult> update(String dialogId, String title) {
        return update(ChatUpdateRequest.of(dialogId, title));
    }

    /**
     * Transfers group chat ownership to another user via {@code imbot.v2.Chat.setOwner}.
     */
    BitrixResponse<BooleanResult> setOwner(ChatSetOwnerRequest request);

    default BitrixResponse<BooleanResult> setOwner(String dialogId, Long userId) {
        return setOwner(ChatSetOwnerRequest.of(dialogId, userId));
    }

    /**
     * Removes the bot from a group chat via {@code imbot.v2.Chat.leave}.
     */
    BitrixResponse<BooleanResult> leave(ChatLeaveRequest request);

    default BitrixResponse<BooleanResult> leave(String dialogId) {
        return leave(ChatLeaveRequest.of(dialogId));
    }

    /**
     * Adds users to a group chat via {@code imbot.v2.Chat.User.add}.
     */
    BitrixResponse<BooleanResult> addUsers(ChatUserAddRequest request);

    default BitrixResponse<BooleanResult> addUsers(String dialogId, List<Long> userIds) {
        return addUsers(ChatUserAddRequest.of(dialogId, userIds));
    }

    default BitrixResponse<BooleanResult> addUsers(String dialogId, Long... userIds) {
        return addUsers(ChatUserAddRequest.of(dialogId, userIds));
    }

    /**
     * Lists chat participants via {@code imbot.v2.Chat.User.list}.
     */
    BitrixResponse<List<User>> listUsers(ChatUserListRequest request);

    default BitrixResponse<List<User>> listUsers(String dialogId) {
        return listUsers(ChatUserListRequest.of(dialogId));
    }

    default BitrixResponse<List<User>> listUsers(String dialogId, Integer limit) {
        return listUsers(ChatUserListRequest.of(dialogId, limit));
    }

    default BitrixResponse<List<User>> listUsers(String dialogId, ChatUserListOrder order, Integer limit) {
        return listUsers(ChatUserListRequest.of(dialogId, order, limit));
    }

    /**
     * Removes a user from a group chat via {@code imbot.v2.Chat.User.delete}.
     */
    BitrixResponse<BooleanResult> deleteUser(ChatUserDeleteRequest request);

    default BitrixResponse<BooleanResult> deleteUser(String dialogId, Long userId) {
        return deleteUser(ChatUserDeleteRequest.of(dialogId, userId));
    }

    /**
     * Adds users to the chat manager list via {@code imbot.v2.Chat.Manager.add}.
     */
    BitrixResponse<BooleanResult> addManagers(ChatManagerAddRequest request);

    default BitrixResponse<BooleanResult> addManagers(String dialogId, List<Long> userIds) {
        return addManagers(ChatManagerAddRequest.of(dialogId, userIds));
    }

    default BitrixResponse<BooleanResult> addManagers(String dialogId, Long... userIds) {
        return addManagers(ChatManagerAddRequest.of(dialogId, userIds));
    }

    /**
     * Removes users from the chat manager list via {@code imbot.v2.Chat.Manager.delete}.
     */
    BitrixResponse<BooleanResult> deleteManagers(ChatManagerDeleteRequest request);

    default BitrixResponse<BooleanResult> deleteManagers(String dialogId, List<Long> userIds) {
        return deleteManagers(ChatManagerDeleteRequest.of(dialogId, userIds));
    }

    default BitrixResponse<BooleanResult> deleteManagers(String dialogId, Long... userIds) {
        return deleteManagers(ChatManagerDeleteRequest.of(dialogId, userIds));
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
