package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.exception.BitrixApiException;
import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import io.github.bitrix24.bots.api.model.method.bot.*;
import io.github.bitrix24.bots.api.model.method.chat.*;
import io.github.bitrix24.bots.api.model.method.chat.ui.*;
import io.github.bitrix24.bots.api.model.method.command.*;
import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.common.BitrixTime;
import io.github.bitrix24.bots.api.model.common.BooleanResult;
import io.github.bitrix24.bots.api.model.common.batch.BatchRequest;
import io.github.bitrix24.bots.api.model.common.batch.BatchResult;
import io.github.bitrix24.bots.api.model.method.event.EventGetRequest;
import io.github.bitrix24.bots.api.model.method.event.EventGetResult;
import io.github.bitrix24.bots.api.model.method.file.FileDownloadRequest;
import io.github.bitrix24.bots.api.model.method.file.FileDownloadResult;
import io.github.bitrix24.bots.api.model.method.file.FileUploadRequest;
import io.github.bitrix24.bots.api.model.method.file.FileUploadResult;
import io.github.bitrix24.bots.api.model.method.im.*;
import io.github.bitrix24.bots.api.model.method.message.*;
import io.github.bitrix24.bots.api.model.method.revision.RevisionGetResult;
import io.github.bitrix24.bots.api.model.object.User;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Default implementation of {@link BitrixApiClient}.
 */
@Slf4j
public class DefaultBitrixApiClient implements BitrixApiClient {

    private final BitrixApiConfig config;
    private final BitrixHttpClient httpClient;

    private final BotApi botApi;
    private final ChatApi chatApi;
    private final MessageApi messageApi;
    private final CommandApi commandApi;
    private final EventApi eventApi;
    private final FileApi fileApi;
    private final RevisionApi revisionApi;
    private final ImApi imApi;

    public DefaultBitrixApiClient(BitrixApiConfig config) {
        this(config, new OkHttpBitrixHttpClient());
    }

    public DefaultBitrixApiClient(BitrixApiConfig config, BitrixHttpClient httpClient) {
        this.config = Objects.requireNonNull(config, "config cannot be null");
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient cannot be null");

        this.botApi = new DefaultBotApi();
        this.chatApi = new DefaultChatApi();
        this.messageApi = new DefaultMessageApi();
        this.commandApi = new DefaultCommandApi();
        this.eventApi = new DefaultEventApi();
        this.fileApi = new DefaultFileApi();
        this.revisionApi = new DefaultRevisionApi();
        this.imApi = new DefaultImApi();
    }

    @Override
    public BitrixApiConfig getConfig() {
        return config;
    }

    @Override
    public BitrixHttpClient getHttpClient() {
        return httpClient;
    }

    @Override
    public BotApi bot() {
        return botApi;
    }

    @Override
    public ChatApi chat() {
        return chatApi;
    }

    @Override
    public MessageApi message() {
        return messageApi;
    }

    @Override
    public CommandApi command() {
        return commandApi;
    }

    @Override
    public EventApi event() {
        return eventApi;
    }

    @Override
    public FileApi file() {
        return fileApi;
    }

    @Override
    public RevisionApi revision() {
        return revisionApi;
    }

    @Override
    public ImApi im() {
        return imApi;
    }

    @Override
    public <T> BitrixResponse<T> callMethod(String method, Object params, Class<T> responseType) {
        JavaType javaType = BitrixJsonMapper.getMapper().getTypeFactory().constructType(responseType);
        return callMethod(method, params, javaType);
    }

    @Override
    public <T> BitrixResponse<T> callMethod(String method, Object params, TypeReference<T> responseType) {
        JavaType javaType = BitrixJsonMapper.getMapper().getTypeFactory().constructType(responseType);
        return callMethod(method, params, javaType);
    }

    @Override
    public <T> BitrixResponse<T> callMethod(String method, Object params, JavaType responseType) {
        Objects.requireNonNull(method, "method cannot be null");
        Objects.requireNonNull(responseType, "responseType cannot be null");

        String url = config.getMethodUrl(method);
        JsonNode requestNode = prepareParamsNode(method, params);
        String jsonPayload = BitrixJsonMapper.toJson(requestNode);

        Map<String, String> headers = new HashMap<>();
        if (config.getOauthToken() != null && !config.getOauthToken().isBlank()) {
            headers.put("Authorization", "Bearer " + config.getOauthToken());
        }

        BitrixHttpResponse httpResponse;
        try {
            httpResponse = httpClient.executePost(url, jsonPayload, headers);
        } catch (IOException e) {
            throw new BitrixApiException("NETWORK_ERROR", "Failed to communicate with Bitrix24 REST API: " + e.getMessage(), 0, e);
        }

        String responseBody = httpResponse.getBody();
        if (responseBody == null || responseBody.isBlank()) {
            throw new BitrixApiException("EMPTY_RESPONSE", "Received empty response from Bitrix24", httpResponse.getStatusCode());
        }

        JsonNode root;
        try {
            root = BitrixJsonMapper.readTree(responseBody);
        } catch (Exception e) {
            throw new BitrixApiException("JSON_PARSE_ERROR", "Failed to parse Bitrix24 response as JSON: " + responseBody, httpResponse.getStatusCode(), e);
        }

        // TODO: Может стоит сразу прокидывать исключение?
        if (root.has("error")) {
            String error = root.path("error").asString(null);
            String errorDesc = root.path("error_description").asString(null);
            BitrixTime time = root.has("time")
                    ? BitrixJsonMapper.convertValue(root.get("time"), BitrixTime.class)
                    : null;

            return BitrixResponse.<T>builder()
                    .error(error)
                    .errorDescription(errorDesc)
                    .time(time)
                    .build();
        }

        if (!httpResponse.isSuccessful()) {
            throw new BitrixApiException("HTTP_" + httpResponse.getStatusCode(),
                    "HTTP call failed with code " + httpResponse.getStatusCode() + ": " + responseBody,
                    httpResponse.getStatusCode());
        }

        JsonNode resultNode = root.get("result");
        T resultPayload = null;

        if (resultNode != null && !resultNode.isNull()) {
            try {
                resultPayload = BitrixJsonMapper.getMapper().readValue(
                        BitrixJsonMapper.getMapper().treeAsTokens(resultNode), responseType);
            } catch (Exception e) {
                throw new BitrixApiException("DESERIALIZATION_ERROR",
                        "Failed to deserialize Bitrix24 result payload into " + responseType + ": " + e.getMessage(),
                        httpResponse.getStatusCode(), e);
            }
        }

        BitrixTime time = root.has("time")
                ? BitrixJsonMapper.convertValue(root.get("time"), BitrixTime.class)
                : null;
        Integer total = root.has("total") ? root.get("total").asInt() : null;
        Integer next = root.has("next") ? root.get("next").asInt() : null;

        return BitrixResponse.<T>builder()
                .result(resultPayload)
                .time(time)
                .total(total)
                .next(next)
                .build();
    }

    @Override
    public BitrixResponse<BatchResult> batch(BatchRequest request) {
        return callMethod("batch", request, BatchResult.class);
    }

    private JsonNode prepareParamsNode(String method, Object params) {
        ObjectNode objNode;
        if (params == null) {
            objNode = BitrixJsonMapper.getMapper().createObjectNode();
        } else if (params instanceof ObjectNode on) {
            objNode = on.deepCopy();
        } else if (params instanceof JsonNode jn && jn.isObject()) {
            objNode = ((ObjectNode) jn).deepCopy();
        } else {
            JsonNode converted = BitrixJsonMapper.getMapper().valueToTree(params);
            if (converted instanceof ObjectNode on) {
                objNode = on;
            } else {
                return converted;
            }
        }

        boolean injectBotCredentials = method.startsWith("imbot.v2.")
                && !"imbot.v2.Revision.get".equals(method);

        // Inject botId if configured and not explicitly provided
        if (config.getBotId() != null && injectBotCredentials) {
            if (!objNode.has("botId") && !"imbot.v2.Bot.register".equals(method)) {
                objNode.put("botId", config.getBotId());
            }
            JsonNode fieldsNode = objNode.get("fields");
            if (fieldsNode instanceof ObjectNode fn) {
                JsonNode keyboardNode = fn.get("keyboard");
                if (keyboardNode instanceof ObjectNode kn && !kn.has("BOT_ID")) {
                    kn.put("BOT_ID", config.getBotId());
                }
            }
        }

        // Inject botToken if configured and not explicitly provided
        if (config.getBotToken() != null && injectBotCredentials) {
            if ("imbot.v2.Bot.register".equals(method)) {
                JsonNode fieldsNode = objNode.get("fields");
                if (fieldsNode instanceof ObjectNode fn && !fn.has("botToken")) {
                    fn.put("botToken", config.getBotToken());
                }
            } else if (!objNode.has("botToken")) {
                objNode.put("botToken", config.getBotToken());
            }
        }

        // Inject auth OAuth token if configured and not present
        if (config.getOauthToken() != null && !config.getOauthToken().isBlank() && !objNode.has("auth")) {
            objNode.put("auth", config.getOauthToken());
        }

        return objNode;
    }

    private class DefaultBotApi implements BotApi {
        @Override
        public BitrixResponse<BotRegisterResult> register(BotRegisterRequest request) {
            return callMethod("imbot.v2.Bot.register", request, BotRegisterResult.class);
        }

        @Override
        public BitrixResponse<BotUpdateResult> update(BotUpdateRequest request) {
            return callMethod("imbot.v2.Bot.update", request, BotUpdateResult.class);
        }

        @Override
        public BitrixResponse<BotGetResult> get(BotGetRequest request) {
            return callMethod("imbot.v2.Bot.get", request, BotGetResult.class);
        }

        @Override
        public BitrixResponse<BotListResult> list(BotListRequest request) {
            return callMethod("imbot.v2.Bot.list", request, BotListResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> unregister(BotUnregisterRequest request) {
            return callMethod("imbot.v2.Bot.unregister", request, BooleanResult.class);
        }
    }

    private class DefaultChatApi implements ChatApi {
        @Override
        public BitrixResponse<ChatAddResult> add(ChatAddRequest request) {
            return callMethod("imbot.v2.Chat.add", request, ChatAddResult.class);
        }

        @Override
        public BitrixResponse<ChatGetResult> get(ChatGetRequest request) {
            return callMethod("imbot.v2.Chat.get", request, ChatGetResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> update(ChatUpdateRequest request) {
            return callMethod("imbot.v2.Chat.update", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> setOwner(ChatSetOwnerRequest request) {
            return callMethod("imbot.v2.Chat.setOwner", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> leave(ChatLeaveRequest request) {
            return callMethod("imbot.v2.Chat.leave", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> addUsers(ChatUserAddRequest request) {
            return callMethod("imbot.v2.Chat.User.add", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<List<User>> listUsers(ChatUserListRequest request) {
            return callMethod("imbot.v2.Chat.User.list", request, new TypeReference<List<User>>() {});
        }

        @Override
        public BitrixResponse<BooleanResult> deleteUser(ChatUserDeleteRequest request) {
            return callMethod("imbot.v2.Chat.User.delete", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> addManagers(ChatManagerAddRequest request) {
            return callMethod("imbot.v2.Chat.Manager.add", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> deleteManagers(ChatManagerDeleteRequest request) {
            return callMethod("imbot.v2.Chat.Manager.delete", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> sendTyping(SendTypingRequest request) {
            return callMethod("imbot.v2.Chat.InputAction.notify", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> setTextFieldEnabled(ChatTextFieldEnabledRequest request) {
            return callMethod("imbot.v2.Chat.TextField.enabled", request, BooleanResult.class);
        }
    }

    private class DefaultMessageApi implements MessageApi {
        @Override
        public BitrixResponse<SendMessageResult> send(SendMessageRequest request) {
            return callMethod("imbot.v2.Chat.Message.send", request, SendMessageResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> update(UpdateMessageRequest request) {
            return callMethod("imbot.v2.Chat.Message.update", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> delete(DeleteMessageRequest request) {
            return callMethod("imbot.v2.Chat.Message.delete", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<ReadMessageResult> read(ReadMessageRequest request) {
            return callMethod("imbot.v2.Chat.Message.read", request, ReadMessageResult.class);
        }

        @Override
        public BitrixResponse<GetMessageResult> get(GetMessageRequest request) {
            return callMethod("imbot.v2.Chat.Message.get", request, GetMessageResult.class);
        }

        @Override
        public BitrixResponse<GetMessageContextResult> getContext(GetMessageContextRequest request) {
            return callMethod("imbot.v2.Chat.Message.getContext", request, GetMessageContextResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> addReaction(AddMessageReactionRequest request) {
            return callMethod("imbot.v2.Chat.Message.Reaction.add", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> deleteReaction(DeleteMessageReactionRequest request) {
            return callMethod("imbot.v2.Chat.Message.Reaction.delete", request, BooleanResult.class);
        }
    }

    private class DefaultCommandApi implements CommandApi {
        @Override
        public BitrixResponse<CommandRegisterResult> register(CommandRegisterRequest request) {
            return callMethod("imbot.v2.Command.register", request, CommandRegisterResult.class);
        }

        @Override
        public BitrixResponse<CommandUpdateResult> update(CommandUpdateRequest request) {
            return callMethod("imbot.v2.Command.update", request, CommandUpdateResult.class);
        }

        @Override
        public BitrixResponse<CommandListResult> list(CommandListRequest request) {
            return callMethod("imbot.v2.Command.list", request, CommandListResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> unregister(CommandUnregisterRequest request) {
            return callMethod("imbot.v2.Command.unregister", request, BooleanResult.class);
        }

        @Override
        public BitrixResponse<BooleanResult> answer(CommandAnswerRequest request) {
            return callMethod("imbot.v2.Command.answer", request, BooleanResult.class);
        }
    }

    private class DefaultEventApi implements EventApi {
        @Override
        public BitrixResponse<EventGetResult> get(EventGetRequest request) {
            return callMethod("imbot.v2.Event.get", request, EventGetResult.class);
        }
    }

    private class DefaultFileApi implements FileApi {
        @Override
        public BitrixResponse<FileUploadResult> upload(FileUploadRequest request) {
            return callMethod("imbot.v2.File.upload", request, FileUploadResult.class);
        }

        @Override
        public BitrixResponse<FileDownloadResult> download(FileDownloadRequest request) {
            return callMethod("imbot.v2.File.download", request, FileDownloadResult.class);
        }
    }

    private class DefaultRevisionApi implements RevisionApi {
        @Override
        public BitrixResponse<RevisionGetResult> get() {
            return callMethod("imbot.v2.Revision.get", null, RevisionGetResult.class);
        }
    }

    private class DefaultImApi implements ImApi {
        @Override
        public BitrixResponse<Boolean> subscribeEvents() {
            return callMethod("im.v2.Event.subscribe", null, Boolean.class);
        }

        @Override
        public BitrixResponse<Boolean> unsubscribeEvents() {
            return callMethod("im.v2.Event.unsubscribe", null, Boolean.class);
        }

        @Override
        public BitrixResponse<EventGetResult> getEvents(ImEventGetRequest request) {
            return callMethod("im.v2.Event.get", request, EventGetResult.class);
        }

        @Override
        public BitrixResponse<FileUploadResult> uploadFile(ImFileUploadRequest request) {
            return callMethod("im.v2.File.upload", request, FileUploadResult.class);
        }

        @Override
        public BitrixResponse<FileDownloadResult> downloadFile(ImFileDownloadRequest request) {
            return callMethod("im.v2.File.download", request, FileDownloadResult.class);
        }
    }
}
