package io.github.bitrix24.bots.api.model.method.message;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import io.github.bitrix24.bots.api.model.common.BitrixFlag;
import io.github.bitrix24.bots.api.model.method.message.attach.*;
import io.github.bitrix24.bots.api.model.method.message.keyboard.Keyboard;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButton;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonAction;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonContext;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonDisplay;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessageModelTest {

    @Test
    @DisplayName("Tests method.message.SendMessageFields serialization, deserialization, empty keyboard filter, and factory method")
    void testSendMessageFieldsSerialization() {
        Attach attach = Attach.builder()
                .colorToken(ColorToken.PRIMARY)
                .build()
                .addMessage("Attached note");

        Keyboard keyboard = Keyboard.of(
                KeyboardButton.link("Open", "https://example.com")
        );

        SendMessageFields fields = SendMessageFields.builder()
                .message("Hello from bot!")
                .attach(attach)
                .keyboard(keyboard)
                .system(false)
                .urlPreview(true)
                .replyId(100L)
                .templateId("550e8400-e29b-41d4-a716-446655440000")
                .forwardIds(Map.of("uuid-1", 200L))
                .build();

        String json = BitrixJsonMapper.toJson(fields);
        assertThat(json)
                .contains("\"message\":\"Hello from bot!\"")
                .contains("\"attach\":{")
                .contains("\"COLOR_TOKEN\":\"primary\"")
                .contains("\"keyboard\":{")
                .contains("\"BUTTONS\":[")
                .contains("\"LINK\":\"https://example.com\"")
                .contains("\"system\":false")
                .contains("\"urlPreview\":true")
                .contains("\"replyId\":100")
                .contains("\"templateId\":\"550e8400-e29b-41d4-a716-446655440000\"")
                .contains("\"forwardIds\":{\"uuid-1\":200}");

        SendMessageFields deserialized = BitrixJsonMapper.fromJson(json, SendMessageFields.class);
        assertThat(deserialized.getMessage()).isEqualTo("Hello from bot!");
        assertThat(deserialized.getAttach()).isEqualTo(attach);
        assertThat(deserialized.getKeyboard()).isEqualTo(keyboard);
        assertThat(deserialized.getSystem()).isFalse();
        assertThat(deserialized.getUrlPreview()).isTrue();
        assertThat(deserialized.getReplyId()).isEqualTo(100L);
        assertThat(deserialized.getTemplateId()).isEqualTo("550e8400-e29b-41d4-a716-446655440000");
        assertThat(deserialized.getForwardIds()).isEqualTo(Map.of("uuid-1", 200));

        SendMessageFields withForwardArrayAndEmptyKeyboard = SendMessageFields.builder()
                .message("Forwarded")
                .keyboard(new Keyboard())
                .forwardIds(List.of(301L, 302L))
                .build();
        String arrayJson = BitrixJsonMapper.toJson(withForwardArrayAndEmptyKeyboard);
        assertThat(arrayJson)
                .contains("\"message\":\"Forwarded\"")
                .contains("\"forwardIds\":[301,302]")
                .doesNotContain("\"keyboard\"");

        SendMessageFields factoryFields = SendMessageFields.of("Quick message");
        assertThat(factoryFields.getMessage()).isEqualTo("Quick message");
        assertThat(factoryFields.getAttach()).isNull();
        assertThat(factoryFields.getKeyboard()).isNull();
        assertThat(factoryFields.getForwardIds()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.SendMessageRequest serialization, factory methods, and botToken masking")
    void testSendMessageRequestSerialization() {
        SendMessageFields fields = SendMessageFields.of("Hello from bot!");

        SendMessageRequest request = SendMessageRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .fields(fields)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"fields\":{")
                .contains("\"message\":\"Hello from bot!\"");

        SendMessageRequest deserialized = BitrixJsonMapper.fromJson(json, SendMessageRequest.class);
        assertThat(deserialized).isEqualTo(request);

        SendMessageRequest fromMessage = SendMessageRequest.of("chat5", "Hello");
        assertThat(fromMessage.getDialogId()).isEqualTo("chat5");
        assertThat(fromMessage.getFields()).isEqualTo(SendMessageFields.of("Hello"));
        assertThat(fromMessage.getBotId()).isNull();
        assertThat(fromMessage.getBotToken()).isNull();

        SendMessageRequest fromFields = SendMessageRequest.of("chat5", fields);
        assertThat(fromFields.getDialogId()).isEqualTo("chat5");
        assertThat(fromFields.getFields()).isEqualTo(fields);
        assertThat(fromFields.getBotId()).isNull();
        assertThat(fromFields.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.SendMessageResult deserialization against imbot.v2.Chat.Message.send examples")
    void testSendMessageResultDeserialization() {
        String simpleJson = """
                {
                    "id": 789,
                    "uuidMap": [],
                    "failureMap": []
                }
                """;

        SendMessageResult simpleResult = BitrixJsonMapper.fromJson(simpleJson, SendMessageResult.class);
        assertThat(simpleResult).isNotNull();
        assertThat(simpleResult.getId()).isEqualTo(789L);
        assertThat(simpleResult.getUuidMap()).isEqualTo(List.of());
        assertThat(simpleResult.getFailureMap()).isEqualTo(List.of());
        assertThat(simpleResult.getLegacyFailureMap()).isNull();

        String forwardJson = """
                {
                    "id": null,
                    "uuidMap": {
                        "uuid-1": 790
                    },
                    "failureMap": {
                        "uuid-2": "MESSAGE_NOT_FOUND"
                    },
                    "legacyFailureMap": {
                        "305": "ACCESS_DENIED"
                    }
                }
                """;

        SendMessageResult forwardResult = BitrixJsonMapper.fromJson(forwardJson, SendMessageResult.class);
        assertThat(forwardResult).isNotNull();
        assertThat(forwardResult.getId()).isNull();
        assertThat(forwardResult.getUuidMap()).isEqualTo(Map.of("uuid-1", 790));
        assertThat(forwardResult.getFailureMap()).isEqualTo(Map.of("uuid-2", "MESSAGE_NOT_FOUND"));
        assertThat(forwardResult.getLegacyFailureMap()).isEqualTo(Map.of("305", "ACCESS_DENIED"));
    }

    @Test
    @DisplayName("Tests method.message.UpdateMessageFields serialization, KeyboardUpdateSerializer, and factory method")
    void testUpdateMessageFieldsSerialization() {
        Attach attach = Attach.builder()
                .colorToken(ColorToken.SECONDARY)
                .build()
                .addMessage("Updated card");

        Keyboard keyboard = Keyboard.of(
                KeyboardButton.link("Open", "https://example.com")
        );

        UpdateMessageFields fields = UpdateMessageFields.builder()
                .message("Updated text")
                .attach(attach)
                .keyboard(keyboard)
                .urlPreview(BitrixFlag.N)
                .build();

        String json = BitrixJsonMapper.toJson(fields);
        assertThat(json)
                .contains("\"message\":\"Updated text\"")
                .contains("\"attach\":{")
                .contains("\"COLOR_TOKEN\":\"secondary\"")
                .contains("\"keyboard\":{")
                .contains("\"BUTTONS\":[")
                .contains("\"LINK\":\"https://example.com\"")
                .contains("\"urlPreview\":\"N\"");

        UpdateMessageFields deserialized = BitrixJsonMapper.fromJson(json, UpdateMessageFields.class);
        assertThat(deserialized).isEqualTo(fields);

        UpdateMessageFields removeKeyboard = UpdateMessageFields.builder()
                .message("Cleared keyboard")
                .keyboard(new Keyboard())
                .build();
        assertThat(BitrixJsonMapper.toJson(removeKeyboard))
                .contains("\"message\":\"Cleared keyboard\"")
                .contains("\"keyboard\":\"N\"");

        UpdateMessageFields factoryFields = UpdateMessageFields.of("Updated text");
        assertThat(factoryFields.getMessage()).isEqualTo("Updated text");
        assertThat(factoryFields.getAttach()).isNull();
        assertThat(factoryFields.getKeyboard()).isNull();
        assertThat(factoryFields.getUrlPreview()).isNull();
        assertThat(BitrixJsonMapper.toJson(factoryFields))
                .contains("\"message\":\"Updated text\"")
                .doesNotContain("\"keyboard\"");
    }

    @Test
    @DisplayName("Tests method.message.UpdateMessageRequest serialization, factory methods, and botToken masking")
    void testUpdateMessageRequestSerialization() {
        UpdateMessageFields fields = UpdateMessageFields.of("Updated text");

        UpdateMessageRequest request = UpdateMessageRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .messageId(789L)
                .fields(fields)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"fields\":{")
                .contains("\"message\":\"Updated text\"");

        UpdateMessageRequest deserialized = BitrixJsonMapper.fromJson(json, UpdateMessageRequest.class);
        assertThat(deserialized).isEqualTo(request);

        UpdateMessageRequest fromMessage = UpdateMessageRequest.of(789L, "Updated");
        assertThat(fromMessage.getMessageId()).isEqualTo(789L);
        assertThat(fromMessage.getFields()).isEqualTo(UpdateMessageFields.of("Updated"));
        assertThat(fromMessage.getBotId()).isNull();
        assertThat(fromMessage.getBotToken()).isNull();

        UpdateMessageRequest fromFields = UpdateMessageRequest.of(789L, fields);
        assertThat(fromFields.getMessageId()).isEqualTo(789L);
        assertThat(fromFields.getFields()).isEqualTo(fields);
        assertThat(fromFields.getBotId()).isNull();
        assertThat(fromFields.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.DeleteMessageRequest serialization, factory methods, and botToken masking")
    void testDeleteMessageRequestSerialization() {
        DeleteMessageRequest request = DeleteMessageRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .messageId(789L)
                .complete(true)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"complete\":true");

        DeleteMessageRequest deserialized = BitrixJsonMapper.fromJson(json, DeleteMessageRequest.class);
        assertThat(deserialized).isEqualTo(request);

        DeleteMessageRequest ofMessageId = DeleteMessageRequest.of(789L);
        assertThat(ofMessageId.getMessageId()).isEqualTo(789L);
        assertThat(ofMessageId.getComplete()).isNull();
        assertThat(ofMessageId.getBotId()).isNull();
        assertThat(ofMessageId.getBotToken()).isNull();

        DeleteMessageRequest ofComplete = DeleteMessageRequest.of(789L, true);
        assertThat(ofComplete.getMessageId()).isEqualTo(789L);
        assertThat(ofComplete.getComplete()).isTrue();
        assertThat(ofComplete.getBotId()).isNull();
        assertThat(ofComplete.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.ReadMessageRequest serialization, factory methods, and botToken masking")
    void testReadMessageRequestSerialization() {
        ReadMessageRequest request = ReadMessageRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .messageId(789L)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"messageId\":789");

        ReadMessageRequest deserialized = BitrixJsonMapper.fromJson(json, ReadMessageRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ReadMessageRequest ofDialogId = ReadMessageRequest.of("chat5");
        assertThat(ofDialogId.getDialogId()).isEqualTo("chat5");
        assertThat(ofDialogId.getMessageId()).isNull();
        assertThat(ofDialogId.getBotId()).isNull();
        assertThat(ofDialogId.getBotToken()).isNull();
        assertThat(BitrixJsonMapper.toJson(ofDialogId))
                .contains("\"dialogId\":\"chat5\"")
                .doesNotContain("\"messageId\"");

        ReadMessageRequest ofDialogAndMessage = ReadMessageRequest.of("chat5", 789L);
        assertThat(ofDialogAndMessage.getDialogId()).isEqualTo("chat5");
        assertThat(ofDialogAndMessage.getMessageId()).isEqualTo(789L);
        assertThat(ofDialogAndMessage.getBotId()).isNull();
        assertThat(ofDialogAndMessage.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.ReadMessageResult deserialization against imbot.v2.Chat.Message.read example")
    void testReadMessageResultDeserialization() {
        String json = """
                {
                    "chatId": 5,
                    "lastId": 789,
                    "counter": 0,
                    "viewedMessages": [785, 786, 789]
                }
                """;

        ReadMessageResult result = BitrixJsonMapper.fromJson(json, ReadMessageResult.class);
        assertThat(result).isNotNull();
        assertThat(result.getChatId()).isEqualTo(5L);
        assertThat(result.getLastId()).isEqualTo(789L);
        assertThat(result.getCounter()).isEqualTo(0);
        assertThat(result.getViewedMessages()).containsExactly(785L, 786L, 789L);
    }

    @Test
    @DisplayName("Tests method.message.SendTypingRequest serialization, factory methods, and botToken masking")
    void testSendTypingRequestSerialization() {
        SendTypingRequest request = SendTypingRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .statusMessageCode(StatusMessageCode.IMBOT_AGENT_ACTION_THINKING)
                .duration(30)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"statusMessageCode\":\"IMBOT_AGENT_ACTION_THINKING\"")
                .contains("\"duration\":30");

        SendTypingRequest deserialized = BitrixJsonMapper.fromJson(json, SendTypingRequest.class);
        assertThat(deserialized).isEqualTo(request);

        SendTypingRequest ofDialogId = SendTypingRequest.of("chat5");
        assertThat(ofDialogId.getDialogId()).isEqualTo("chat5");
        assertThat(ofDialogId.getStatusMessageCode()).isNull();
        assertThat(ofDialogId.getDuration()).isNull();
        assertThat(ofDialogId.getBotId()).isNull();
        assertThat(ofDialogId.getBotToken()).isNull();
        assertThat(BitrixJsonMapper.toJson(ofDialogId))
                .contains("\"dialogId\":\"chat5\"")
                .doesNotContain("\"statusMessageCode\"")
                .doesNotContain("\"duration\"");

        SendTypingRequest ofDuration = SendTypingRequest.of("chat5", 30);
        assertThat(ofDuration.getDialogId()).isEqualTo("chat5");
        assertThat(ofDuration.getDuration()).isEqualTo(30);
        assertThat(ofDuration.getStatusMessageCode()).isNull();
        assertThat(ofDuration.getBotId()).isNull();
        assertThat(ofDuration.getBotToken()).isNull();

        SendTypingRequest ofStatusCode = SendTypingRequest.of("chat5", StatusMessageCode.IMBOT_AGENT_ACTION_SEARCHING);
        assertThat(ofStatusCode.getDialogId()).isEqualTo("chat5");
        assertThat(ofStatusCode.getStatusMessageCode()).isEqualTo(StatusMessageCode.IMBOT_AGENT_ACTION_SEARCHING);
        assertThat(ofStatusCode.getDuration()).isNull();
        assertThat(ofStatusCode.getBotId()).isNull();
        assertThat(ofStatusCode.getBotToken()).isNull();

        SendTypingRequest ofStatusCodeAndDuration = SendTypingRequest.of(
                "chat5",
                StatusMessageCode.IMBOT_AGENT_ACTION_COMPOSING,
                45
        );
        assertThat(ofStatusCodeAndDuration.getDialogId()).isEqualTo("chat5");
        assertThat(ofStatusCodeAndDuration.getStatusMessageCode()).isEqualTo(StatusMessageCode.IMBOT_AGENT_ACTION_COMPOSING);
        assertThat(ofStatusCodeAndDuration.getDuration()).isEqualTo(45);
        assertThat(ofStatusCodeAndDuration.getBotId()).isNull();
        assertThat(ofStatusCodeAndDuration.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.StatusMessageCode fromString, serialization, and deserialization")
    void testStatusMessageCodeSerializationAndFromString() {
        assertThat(StatusMessageCode.values()).containsExactly(
                StatusMessageCode.IMBOT_AGENT_ACTION_THINKING,
                StatusMessageCode.IMBOT_AGENT_ACTION_SEARCHING,
                StatusMessageCode.IMBOT_AGENT_ACTION_GENERATING,
                StatusMessageCode.IMBOT_AGENT_ACTION_ANALYZING,
                StatusMessageCode.IMBOT_AGENT_ACTION_PROCESSING,
                StatusMessageCode.IMBOT_AGENT_ACTION_TRANSLATING,
                StatusMessageCode.IMBOT_AGENT_ACTION_CONNECTING,
                StatusMessageCode.IMBOT_AGENT_ACTION_CHECKING,
                StatusMessageCode.IMBOT_AGENT_ACTION_CALCULATING,
                StatusMessageCode.IMBOT_AGENT_ACTION_READING_DOCS,
                StatusMessageCode.IMBOT_AGENT_ACTION_COMPOSING
        );

        assertThat(StatusMessageCode.fromString("IMBOT_AGENT_ACTION_THINKING"))
                .isEqualTo(StatusMessageCode.IMBOT_AGENT_ACTION_THINKING);
        assertThat(StatusMessageCode.fromString("  imbot_agent_action_searching  "))
                .isEqualTo(StatusMessageCode.IMBOT_AGENT_ACTION_SEARCHING);
        assertThat(StatusMessageCode.fromString("UNKNOWN_CODE")).isNull();
        assertThat(StatusMessageCode.fromString("   ")).isNull();
        assertThat(StatusMessageCode.fromString(null)).isNull();

        String json = BitrixJsonMapper.toJson(StatusMessageCode.IMBOT_AGENT_ACTION_READING_DOCS);
        assertThat(json).isEqualTo("\"IMBOT_AGENT_ACTION_READING_DOCS\"");
        assertThat(BitrixJsonMapper.fromJson(json, StatusMessageCode.class))
                .isEqualTo(StatusMessageCode.IMBOT_AGENT_ACTION_READING_DOCS);

        SendTypingRequest unknownCodeRequest = BitrixJsonMapper.fromJson(
                "{\"dialogId\":\"chat5\",\"statusMessageCode\":\"FUTURE_UNKNOWN_CODE\"}",
                SendTypingRequest.class
        );
        assertThat(unknownCodeRequest).isNotNull();
        assertThat(unknownCodeRequest.getDialogId()).isEqualTo("chat5");
        assertThat(unknownCodeRequest.getStatusMessageCode()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.attach.Attach serialization, deserialization, and block DTOs")
    void testAttachSerializationAndDeserialization() {
        AttachLink linkBlock = AttachLink.builder()
                .link("https://example.com")
                .name("Открыть")
                .desc("Описание ссылки")
                .preview("https://example.com/preview.png")
                .width(1000)
                .height(638)
                .userId(10L)
                .chatId(20L)
                .networkId("b123")
                .build();

        AttachUser userBlock = AttachUser.builder()
                .name("Иван Иванов")
                .avatar("https://example.com/avatar.png")
                .link("/company/personal/user/1/")
                .userId(1L)
                .chatId(2L)
                .botId(456L)
                .networkId("u42")
                .avatarType(AttachUserAvatarType.BOT)
                .build();

        AttachGridItem gridItem = AttachGridItem.builder()
                .display(AttachGridDisplay.ROW)
                .name("Статус")
                .value("В работе")
                .width(250)
                .height(40)
                .colorToken(ColorToken.PRIMARY)
                .color("#29619b")
                .link("https://example.com/task")
                .userId(1L)
                .chatId(5L)
                .build();

        List<AttachImage> images = List.of(
                AttachImage.builder()
                        .link("https://example.com/img1.png")
                        .name("Схема 1")
                        .preview("https://example.com/img1-preview.png")
                        .width(800)
                        .height(600)
                        .build(),
                AttachImage.of("https://example.com/img2.png")
        );

        List<AttachFile> files = List.of(
                AttachFile.of("report.pdf", "https://example.com/report.pdf", 1500000L),
                AttachFile.of("price.xlsx", "https://example.com/price.xlsx")
        );

        Attach attach = Attach.builder()
                .id(1L)
                .colorToken(ColorToken.PRIMARY)
                .color("#29619b")
                .description("Заявка №142")
                .build()
                .addMessage("API будет доступно в обновлении [B]im 24.0.0[/B]")
                .addLink(linkBlock)
                .addUser(userBlock)
                .addImages(images)
                .addFiles(files)
                .addDelimiter(200, "#c6c6c6")
                .addGrid(gridItem);

        String json = BitrixJsonMapper.toJson(attach);
        assertThat(json)
                .contains("\"ID\":1")
                .contains("\"COLOR_TOKEN\":\"primary\"")
                .contains("\"COLOR\":\"#29619b\"")
                .contains("\"DESCRIPTION\":\"Заявка №142\"")
                .contains("\"BLOCKS\":[")
                .contains("\"MESSAGE\":\"API будет доступно в обновлении [B]im 24.0.0[/B]\"")
                .contains("\"LINK\":\"https://example.com\"")
                .contains("\"AVATAR_TYPE\":\"BOT\"")
                .contains("\"IMAGE\":[")
                .contains("\"FILE\":[")
                .contains("\"DELIMITER\":{")
                .contains("\"SIZE\":200")
                .contains("\"COLOR\":\"#c6c6c6\"")
                .contains("\"GRID\":[")
                .contains("\"DISPLAY\":\"ROW\"");

        Attach roundTrip = BitrixJsonMapper.fromJson(json, Attach.class);
        assertThat(roundTrip).isEqualTo(attach);
        assertThat(roundTrip.getBlocks()).hasSize(7);
        assertThat(roundTrip.getBlocks().get(0)).isInstanceOf(AttachBlock.MessageBlock.class);
        assertThat(roundTrip.getBlocks().get(1)).isInstanceOf(AttachBlock.LinkBlock.class);
        assertThat(roundTrip.getBlocks().get(2)).isInstanceOf(AttachBlock.UserBlock.class);
        assertThat(roundTrip.getBlocks().get(3)).isInstanceOf(AttachBlock.ImageBlock.class);
        assertThat(roundTrip.getBlocks().get(4)).isInstanceOf(AttachBlock.FileBlock.class);
        assertThat(roundTrip.getBlocks().get(5)).isInstanceOf(AttachBlock.DelimiterBlock.class);
        assertThat(roundTrip.getBlocks().get(6)).isInstanceOf(AttachBlock.GridBlock.class);

        String singleObjectLegacyJson = """
                {
                    "ID": 1,
                    "COLOR_TOKEN": "secondary",
                    "BLOCKS": [
                        {"IMAGE": {"NAME": "Single", "LINK": "https://example.com/single.png"}},
                        {"FILE": {"NAME": "doc.pdf", "LINK": "https://example.com/doc.pdf", "SIZE": 1024}}
                    ]
                }
                """;
        Attach legacyDeserialized = BitrixJsonMapper.fromJson(singleObjectLegacyJson, Attach.class);
        assertThat(legacyDeserialized).isNotNull();
        assertThat(legacyDeserialized.getColorToken()).isEqualTo(ColorToken.SECONDARY);
        assertThat(legacyDeserialized.getBlocks()).containsExactly(
                AttachBlock.image(AttachImage.of("Single", "https://example.com/single.png", null)),
                AttachBlock.file(AttachFile.of("doc.pdf", "https://example.com/doc.pdf", 1024L))
        );

        Attach quickAttach = Attach.ofMessage("Quick card");
        assertThat(quickAttach.getBlocks()).containsExactly(AttachBlock.message("Quick card"));

        assertThatThrownBy(() -> AttachBlock.message(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Tests ColorToken, AttachGridDisplay, and AttachUserAvatarType enums")
    void testAttachEnums() {
        assertThat(ColorToken.values()).containsExactly(
                ColorToken.PRIMARY,
                ColorToken.SECONDARY,
                ColorToken.ALERT,
                ColorToken.BASE
        );
        assertThat(ColorToken.fromString("primary")).isEqualTo(ColorToken.PRIMARY);
        assertThat(ColorToken.fromString("  SECONDARY  ")).isEqualTo(ColorToken.SECONDARY);
        assertThat(ColorToken.fromString("unknown")).isNull();
        assertThat(ColorToken.fromString(" ")).isNull();
        assertThat(ColorToken.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(ColorToken.ALERT)).isEqualTo("\"alert\"");
        assertThat(BitrixJsonMapper.fromJson("\"base\"", ColorToken.class)).isEqualTo(ColorToken.BASE);

        assertThat(AttachGridDisplay.values()).containsExactly(
                AttachGridDisplay.BLOCK,
                AttachGridDisplay.LINE,
                AttachGridDisplay.ROW,
                AttachGridDisplay.TABLE,
                AttachGridDisplay.CARD,
                AttachGridDisplay.COLUMN
        );
        assertThat(AttachGridDisplay.fromString("row")).isEqualTo(AttachGridDisplay.ROW);
        assertThat(AttachGridDisplay.fromString("  LINE ")).isEqualTo(AttachGridDisplay.LINE);
        assertThat(AttachGridDisplay.fromString("INVALID")).isNull();
        assertThat(AttachGridDisplay.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(AttachGridDisplay.BLOCK)).isEqualTo("\"BLOCK\"");
        assertThat(BitrixJsonMapper.fromJson("\"ROW\"", AttachGridDisplay.class)).isEqualTo(AttachGridDisplay.ROW);

        assertThat(AttachUserAvatarType.values()).containsExactly(
                AttachUserAvatarType.USER,
                AttachUserAvatarType.CHAT,
                AttachUserAvatarType.BOT
        );
        assertThat(AttachUserAvatarType.fromString("bot")).isEqualTo(AttachUserAvatarType.BOT);
        assertThat(AttachUserAvatarType.fromString("  chat ")).isEqualTo(AttachUserAvatarType.CHAT);
        assertThat(AttachUserAvatarType.fromString("OTHER")).isNull();
        assertThat(AttachUserAvatarType.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(AttachUserAvatarType.USER)).isEqualTo("\"USER\"");
        assertThat(BitrixJsonMapper.fromJson("\"BOT\"", AttachUserAvatarType.class)).isEqualTo(AttachUserAvatarType.BOT);
    }

    @Test
    @DisplayName("Tests method.message.keyboard.KeyboardButton serialization, deserialization, and factory methods")
    void testKeyboardButtonSerializationAndDeserialization() {
        KeyboardButton button = KeyboardButton.builder()
                .text("Open App")
                .type(KeyboardButtonType.BUTTON)
                .link("https://example.com")
                .appId(12L)
                .appParams("tab=1")
                .action(KeyboardButtonAction.PUT)
                .actionValue("/help")
                .command("help")
                .commandParams("full")
                .block(BitrixFlag.Y)
                .disabled(BitrixFlag.N)
                .context(KeyboardButtonContext.ALL)
                .display(KeyboardButtonDisplay.LINE)
                .width(180)
                .bgColor("#29619b")
                .bgColorToken(ColorToken.PRIMARY)
                .textColor("#ffffff")
                .offBgColor("#cccccc")
                .offTextColor("#666666")
                .build();

        String json = BitrixJsonMapper.toJson(button);
        assertThat(json)
                .contains("\"TEXT\":\"Open App\"")
                .contains("\"TYPE\":\"BUTTON\"")
                .contains("\"LINK\":\"https://example.com\"")
                .contains("\"APP_ID\":12")
                .contains("\"APP_PARAMS\":\"tab=1\"")
                .contains("\"ACTION\":\"PUT\"")
                .contains("\"ACTION_VALUE\":\"/help\"")
                .contains("\"COMMAND\":\"help\"")
                .contains("\"COMMAND_PARAMS\":\"full\"")
                .contains("\"BLOCK\":\"Y\"")
                .contains("\"DISABLED\":\"N\"")
                .contains("\"CONTEXT\":\"ALL\"")
                .contains("\"DISPLAY\":\"LINE\"")
                .contains("\"WIDTH\":180")
                .contains("\"BG_COLOR\":\"#29619b\"")
                .contains("\"BG_COLOR_TOKEN\":\"primary\"")
                .contains("\"TEXT_COLOR\":\"#ffffff\"")
                .contains("\"OFF_BG_COLOR\":\"#cccccc\"")
                .contains("\"OFF_TEXT_COLOR\":\"#666666\"");

        KeyboardButton deserialized = BitrixJsonMapper.fromJson(json, KeyboardButton.class);
        assertThat(deserialized).isEqualTo(button);

        assertThat(KeyboardButton.link("Site", "https://example.com"))
                .isEqualTo(KeyboardButton.builder().text("Site").link("https://example.com").build());
        assertThat(KeyboardButton.command("Help", "/help"))
                .isEqualTo(KeyboardButton.builder().text("Help").command("/help").build());
        assertThat(KeyboardButton.command("Help", "/help", "arg"))
                .isEqualTo(KeyboardButton.builder().text("Help").command("/help").commandParams("arg").build());
        assertThat(KeyboardButton.put("Put", "/start"))
                .isEqualTo(KeyboardButton.builder().text("Put").action(KeyboardButtonAction.PUT).actionValue("/start").build());
        assertThat(KeyboardButton.send("Send", "hi"))
                .isEqualTo(KeyboardButton.builder().text("Send").action(KeyboardButtonAction.SEND).actionValue("hi").build());
        assertThat(KeyboardButton.copy("Copy", "secret"))
                .isEqualTo(KeyboardButton.builder().text("Copy").action(KeyboardButtonAction.COPY).actionValue("secret").build());
        assertThat(KeyboardButton.call("Call", "+79991234567"))
                .isEqualTo(KeyboardButton.builder().text("Call").action(KeyboardButtonAction.CALL).actionValue("+79991234567").build());
        assertThat(KeyboardButton.dialog("Dialog", "chat5"))
                .isEqualTo(KeyboardButton.builder().text("Dialog").action(KeyboardButtonAction.DIALOG).actionValue("chat5").build());
        assertThat(KeyboardButton.newLine())
                .isEqualTo(KeyboardButton.builder().type(KeyboardButtonType.NEWLINE).build());
    }

    @Test
    @DisplayName("Tests KeyboardButtonType, KeyboardButtonAction, KeyboardButtonContext, and KeyboardButtonDisplay enums")
    void testKeyboardButtonEnums() {
        assertThat(KeyboardButtonType.values()).containsExactly(
                KeyboardButtonType.NEWLINE,
                KeyboardButtonType.BUTTON
        );
        assertThat(KeyboardButtonType.fromString("newline")).isEqualTo(KeyboardButtonType.NEWLINE);
        assertThat(KeyboardButtonType.fromString("  button ")).isEqualTo(KeyboardButtonType.BUTTON);
        assertThat(KeyboardButtonType.fromString("UNKNOWN")).isNull();
        assertThat(KeyboardButtonType.fromString(" ")).isNull();
        assertThat(KeyboardButtonType.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(KeyboardButtonType.NEWLINE)).isEqualTo("\"NEWLINE\"");
        assertThat(BitrixJsonMapper.fromJson("\"BUTTON\"", KeyboardButtonType.class)).isEqualTo(KeyboardButtonType.BUTTON);

        assertThat(KeyboardButtonAction.values()).containsExactly(
                KeyboardButtonAction.PUT,
                KeyboardButtonAction.SEND,
                KeyboardButtonAction.COPY,
                KeyboardButtonAction.CALL,
                KeyboardButtonAction.DIALOG,
                KeyboardButtonAction.LIVECHAT,
                KeyboardButtonAction.HELP
        );
        assertThat(KeyboardButtonAction.fromString("copy")).isEqualTo(KeyboardButtonAction.COPY);
        assertThat(KeyboardButtonAction.fromString("  dialog ")).isEqualTo(KeyboardButtonAction.DIALOG);
        assertThat(KeyboardButtonAction.fromString("OTHER")).isNull();
        assertThat(KeyboardButtonAction.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(KeyboardButtonAction.CALL)).isEqualTo("\"CALL\"");
        assertThat(BitrixJsonMapper.fromJson("\"SEND\"", KeyboardButtonAction.class)).isEqualTo(KeyboardButtonAction.SEND);

        assertThat(KeyboardButtonContext.values()).containsExactly(
                KeyboardButtonContext.MOBILE,
                KeyboardButtonContext.DESKTOP,
                KeyboardButtonContext.ALL
        );
        assertThat(KeyboardButtonContext.fromString("mobile")).isEqualTo(KeyboardButtonContext.MOBILE);
        assertThat(KeyboardButtonContext.fromString(" desktop ")).isEqualTo(KeyboardButtonContext.DESKTOP);
        assertThat(KeyboardButtonContext.fromString("WEB")).isNull();
        assertThat(KeyboardButtonContext.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(KeyboardButtonContext.ALL)).isEqualTo("\"ALL\"");
        assertThat(BitrixJsonMapper.fromJson("\"MOBILE\"", KeyboardButtonContext.class)).isEqualTo(KeyboardButtonContext.MOBILE);

        assertThat(KeyboardButtonDisplay.values()).containsExactly(
                KeyboardButtonDisplay.LINE,
                KeyboardButtonDisplay.BLOCK
        );
        assertThat(KeyboardButtonDisplay.fromString("line")).isEqualTo(KeyboardButtonDisplay.LINE);
        assertThat(KeyboardButtonDisplay.fromString("  block ")).isEqualTo(KeyboardButtonDisplay.BLOCK);
        assertThat(KeyboardButtonDisplay.fromString("ROW")).isNull();
        assertThat(KeyboardButtonDisplay.fromString(null)).isNull();
        assertThat(BitrixJsonMapper.toJson(KeyboardButtonDisplay.LINE)).isEqualTo("\"LINE\"");
        assertThat(BitrixJsonMapper.fromJson("\"BLOCK\"", KeyboardButtonDisplay.class)).isEqualTo(KeyboardButtonDisplay.BLOCK);
    }

    @Test
    @DisplayName("Tests common.BitrixFlag enum, conversion helpers, serialization, and deserialization")
    void testBitrixFlagEnum() {
        assertThat(BitrixFlag.values()).containsExactly(BitrixFlag.Y, BitrixFlag.N);
        assertThat(BitrixFlag.of(true)).isEqualTo(BitrixFlag.Y);
        assertThat(BitrixFlag.of(false)).isEqualTo(BitrixFlag.N);
        assertThat(BitrixFlag.Y.toBoolean()).isTrue();
        assertThat(BitrixFlag.N.toBoolean()).isFalse();

        assertThat(BitrixFlag.fromString("Y")).isEqualTo(BitrixFlag.Y);
        assertThat(BitrixFlag.fromString("  y ")).isEqualTo(BitrixFlag.Y);
        assertThat(BitrixFlag.fromString("n")).isEqualTo(BitrixFlag.N);
        assertThat(BitrixFlag.fromString("YES")).isNull();
        assertThat(BitrixFlag.fromString(" ")).isNull();
        assertThat(BitrixFlag.fromString(null)).isNull();

        assertThat(BitrixJsonMapper.toJson(BitrixFlag.Y)).isEqualTo("\"Y\"");
        assertThat(BitrixJsonMapper.fromJson("\"N\"", BitrixFlag.class)).isEqualTo(BitrixFlag.N);
    }

    @Test
    @DisplayName("Tests method.message.keyboard.Keyboard serialization, deserialization, BOT_ID, isEmpty, and factory methods")
    void testKeyboardSerializationAndDeserialization() {
        Keyboard keyboard = Keyboard.builder()
                .botId(456L)
                .buttons(List.of(
                        KeyboardButton.link("Открыть сайт", "https://www.example.ru/"),
                        KeyboardButton.newLine(),
                        KeyboardButton.put("Подставить команду", "/help")
                ))
                .build();

        assertThat(keyboard.isEmpty()).isFalse();

        String json = BitrixJsonMapper.toJson(keyboard);
        assertThat(json)
                .contains("\"BOT_ID\":456")
                .contains("\"BUTTONS\":[");

        Keyboard roundTrip = BitrixJsonMapper.fromJson(json, Keyboard.class);
        assertThat(roundTrip).isEqualTo(keyboard);

        String docJson = """
                {
                    "BOT_ID": 456,
                    "BUTTONS": [
                        {"TEXT": "Открыть сайт", "LINK": "https://www.example.ru/"},
                        {"TYPE": "NEWLINE"},
                        {"TEXT": "Подставить команду", "ACTION": "PUT", "ACTION_VALUE": "/help"}
                    ]
                }
                """;
        Keyboard docDeserialized = BitrixJsonMapper.fromJson(docJson, Keyboard.class);
        assertThat(docDeserialized).isEqualTo(keyboard);
        assertThat(docDeserialized.getBotId()).isEqualTo(456L);
        assertThat(docDeserialized.getButtons()).hasSize(3);
        assertThat(docDeserialized.getButtons().get(1).getType()).isEqualTo(KeyboardButtonType.NEWLINE);
        assertThat(docDeserialized.getButtons().get(2).getAction()).isEqualTo(KeyboardButtonAction.PUT);

        Keyboard withoutBotId = Keyboard.of(KeyboardButton.link("Open", "https://example.com"));
        assertThat(withoutBotId.getBotId()).isNull();
        assertThat(BitrixJsonMapper.toJson(withoutBotId))
                .contains("\"BUTTONS\":[")
                .doesNotContain("\"BOT_ID\"");

        Keyboard fromList = Keyboard.of(List.of(KeyboardButton.send("Send", "hi")));
        assertThat(fromList.getBotId()).isNull();
        assertThat(fromList.getButtons()).containsExactly(KeyboardButton.send("Send", "hi"));

        Keyboard built = new Keyboard().addButton(KeyboardButton.newLine());
        assertThat(built.isEmpty()).isFalse();
        assertThat(new Keyboard().isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Tests method.message.GetMessageRequest serialization, factory method, and botToken masking")
    void testGetMessageRequestSerialization() {
        GetMessageRequest request = GetMessageRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .messageId(789L)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"messageId\":789");

        GetMessageRequest deserialized = BitrixJsonMapper.fromJson(json, GetMessageRequest.class);
        assertThat(deserialized).isEqualTo(request);

        GetMessageRequest byFactory = GetMessageRequest.of(789L);
        assertThat(byFactory.getMessageId()).isEqualTo(789L);
        assertThat(byFactory.getBotId()).isNull();
        assertThat(byFactory.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.GetMessageResult deserialization against imbot.v2.Chat.Message.get example")
    void testGetMessageResultDeserialization() {
        String json = """
                {
                    "message": {
                        "id": 789,
                        "chatId": 5,
                        "authorId": 1,
                        "date": "2026-03-19T14:30:00+03:00",
                        "text": "Привет! Как дела?",
                        "isSystem": false,
                        "uuid": null,
                        "forward": null,
                        "params": [],
                        "viewedByOthers": true
                    },
                    "user": {
                        "id": 1,
                        "active": true,
                        "name": "John Smith",
                        "bot": false,
                        "type": "user"
                    }
                }
                """;

        GetMessageResult result = BitrixJsonMapper.fromJson(json, GetMessageResult.class);
        assertThat(result).isNotNull();
        assertThat(result.getMessage()).isNotNull();
        assertThat(result.getMessage().getId()).isEqualTo(789L);
        assertThat(result.getMessage().getChatId()).isEqualTo(5L);
        assertThat(result.getMessage().getAuthorId()).isEqualTo(1L);
        assertThat(result.getMessage().getDate()).isNotNull();
        assertThat(result.getMessage().getText()).isEqualTo("Привет! Как дела?");
        assertThat(result.getMessage().getIsSystem()).isFalse();
        assertThat(result.getMessage().getUuid()).isNull();
        assertThat(result.getMessage().getForward().isNull()).isTrue();
        assertThat(result.getMessage().getParams()).isNotNull();
        assertThat(result.getMessage().getViewedByOthers()).isTrue();
        assertThat(result.getUser()).isNotNull();
        assertThat(result.getUser().getId()).isEqualTo(1L);
        assertThat(result.getUser().getActive()).isTrue();
        assertThat(result.getUser().getName()).isEqualTo("John Smith");
        assertThat(result.getUser().getBot()).isFalse();
        assertThat(result.getUser().getType()).isEqualTo("user");
    }

    @Test
    @DisplayName("Tests method.message.GetMessageContextRequest serialization, factory methods, and botToken masking")
    void testGetMessageContextRequestSerialization() {
        GetMessageContextRequest request = GetMessageContextRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .messageId(789L)
                .range(20)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"range\":20");

        GetMessageContextRequest deserialized = BitrixJsonMapper.fromJson(json, GetMessageContextRequest.class);
        assertThat(deserialized).isEqualTo(request);

        GetMessageContextRequest byMessageId = GetMessageContextRequest.of(789L);
        assertThat(byMessageId.getMessageId()).isEqualTo(789L);
        assertThat(byMessageId.getRange()).isNull();
        assertThat(byMessageId.getBotId()).isNull();
        assertThat(byMessageId.getBotToken()).isNull();

        GetMessageContextRequest byMessageIdAndRange = GetMessageContextRequest.of(789L, 20);
        assertThat(byMessageIdAndRange.getMessageId()).isEqualTo(789L);
        assertThat(byMessageIdAndRange.getRange()).isEqualTo(20);
        assertThat(byMessageIdAndRange.getBotId()).isNull();
        assertThat(byMessageIdAndRange.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.GetMessageContextResult deserialization against imbot.v2.Chat.Message.getContext example")
    void testGetMessageContextResultDeserialization() {
        String json = """
                {
                    "messages": [
                        {
                            "id": 785,
                            "chatId": 5,
                            "authorId": 1,
                            "date": "2026-03-19T14:25:00+03:00",
                            "text": "Добрый день!",
                            "isSystem": false,
                            "uuid": null,
                            "forward": null,
                            "params": [],
                            "viewedByOthers": true
                        },
                        {
                            "id": 789,
                            "chatId": 5,
                            "authorId": 2,
                            "date": "2026-03-19T14:30:00+03:00",
                            "text": "Привет! Как дела?",
                            "isSystem": false,
                            "uuid": null,
                            "forward": null,
                            "params": [],
                            "viewedByOthers": true
                        }
                    ],
                    "users": [
                        {
                            "id": 1,
                            "active": true,
                            "name": "John Smith",
                            "bot": false,
                            "type": "user"
                        },
                        {
                            "id": 2,
                            "active": true,
                            "name": "Anna Davis",
                            "bot": false,
                            "type": "user"
                        }
                    ],
                    "hasPrevPage": false,
                    "hasNextPage": false
                }
                """;

        GetMessageContextResult result = BitrixJsonMapper.fromJson(json, GetMessageContextResult.class);
        assertThat(result).isNotNull();
        assertThat(result.getMessages()).hasSize(2);
        assertThat(result.getMessages().get(0).getId()).isEqualTo(785L);
        assertThat(result.getMessages().get(0).getText()).isEqualTo("Добрый день!");
        assertThat(result.getMessages().get(0).getForward().isNull()).isTrue();
        assertThat(result.getMessages().get(1).getId()).isEqualTo(789L);
        assertThat(result.getMessages().get(1).getText()).isEqualTo("Привет! Как дела?");
        assertThat(result.getUsers()).hasSize(2);
        assertThat(result.getUsers().get(0).getId()).isEqualTo(1L);
        assertThat(result.getUsers().get(0).getName()).isEqualTo("John Smith");
        assertThat(result.getUsers().get(1).getId()).isEqualTo(2L);
        assertThat(result.getUsers().get(1).getName()).isEqualTo("Anna Davis");
        assertThat(result.getHasPrevPage()).isFalse();
        assertThat(result.getHasNextPage()).isFalse();
    }

    @Test
    @DisplayName("Tests method.message.Reaction enum serialization and deserialization")
    void testReactionEnumSerializationAndDeserialization() {
        assertThat(Reaction.values()).hasSize(48);
        assertThat(BitrixJsonMapper.toJson(Reaction.LIKE)).isEqualTo("\"like\"");
        assertThat(BitrixJsonMapper.toJson(Reaction.FACE_WITH_TEARS_OF_JOY)).isEqualTo("\"faceWithTearsOfJoy\"");
        assertThat(BitrixJsonMapper.toJson(Reaction.WHITE_HEAVY_CHECK_MARK)).isEqualTo("\"whiteHeavyCheckMark\"");
        assertThat(BitrixJsonMapper.toJson(Reaction.HUNDRED_POINTS)).isEqualTo("\"hundredPoints\"");

        assertThat(BitrixJsonMapper.fromJson("\"like\"", Reaction.class)).isEqualTo(Reaction.LIKE);
        assertThat(Reaction.fromString("facewithtearsofjoy")).isEqualTo(Reaction.FACE_WITH_TEARS_OF_JOY);
        assertThat(Reaction.fromString("WHITE_HEAVY_CHECK_MARK")).isEqualTo(Reaction.WHITE_HEAVY_CHECK_MARK);
        assertThat(Reaction.fromString(" ")).isNull();
        assertThat(Reaction.fromString(null)).isNull();
        assertThat(Reaction.fromString("unknown")).isNull();
    }

    @Test
    @DisplayName("Tests method.message.AddMessageReactionRequest serialization, factory method, and botToken masking")
    void testAddMessageReactionRequestSerialization() {
        AddMessageReactionRequest request = AddMessageReactionRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .messageId(789L)
                .reaction(Reaction.LIKE)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"reaction\":\"like\"");

        AddMessageReactionRequest deserialized = BitrixJsonMapper.fromJson(json, AddMessageReactionRequest.class);
        assertThat(deserialized).isEqualTo(request);

        AddMessageReactionRequest byFactory = AddMessageReactionRequest.of(789L, Reaction.FIRE);
        assertThat(byFactory.getMessageId()).isEqualTo(789L);
        assertThat(byFactory.getReaction()).isEqualTo(Reaction.FIRE);
        assertThat(byFactory.getBotId()).isNull();
        assertThat(byFactory.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.DeleteMessageReactionRequest serialization, factory method, and botToken masking")
    void testDeleteMessageReactionRequestSerialization() {
        DeleteMessageReactionRequest request = DeleteMessageReactionRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .messageId(789L)
                .reaction(Reaction.LIKE)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"reaction\":\"like\"");

        DeleteMessageReactionRequest deserialized = BitrixJsonMapper.fromJson(json, DeleteMessageReactionRequest.class);
        assertThat(deserialized).isEqualTo(request);

        DeleteMessageReactionRequest byFactory = DeleteMessageReactionRequest.of(789L, Reaction.FIRE);
        assertThat(byFactory.getMessageId()).isEqualTo(789L);
        assertThat(byFactory.getReaction()).isEqualTo(Reaction.FIRE);
        assertThat(byFactory.getBotId()).isNull();
        assertThat(byFactory.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.message.ChatTextFieldEnabledRequest serialization, factory methods, and botToken masking")
    void testChatTextFieldEnabledRequestSerialization() {
        ChatTextFieldEnabledRequest request = ChatTextFieldEnabledRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .enabled(false)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"enabled\":false");

        ChatTextFieldEnabledRequest deserialized = BitrixJsonMapper.fromJson(json, ChatTextFieldEnabledRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatTextFieldEnabledRequest byDialog = ChatTextFieldEnabledRequest.of("chat5");
        assertThat(byDialog.getDialogId()).isEqualTo("chat5");
        assertThat(byDialog.getEnabled()).isNull();
        assertThat(byDialog.getBotId()).isNull();
        assertThat(byDialog.getBotToken()).isNull();

        ChatTextFieldEnabledRequest byDialogAndEnabled = ChatTextFieldEnabledRequest.of("chat5", false);
        assertThat(byDialogAndEnabled.getDialogId()).isEqualTo("chat5");
        assertThat(byDialogAndEnabled.getEnabled()).isFalse();
        assertThat(byDialogAndEnabled.getBotId()).isNull();
        assertThat(byDialogAndEnabled.getBotToken()).isNull();
    }
}
