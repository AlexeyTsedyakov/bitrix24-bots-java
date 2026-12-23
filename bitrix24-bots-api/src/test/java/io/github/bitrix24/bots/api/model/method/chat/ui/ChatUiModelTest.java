package io.github.bitrix24.bots.api.model.method.chat.ui;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChatUiModelTest {

    @Test
    @DisplayName("Tests method.chat.ui.SendTypingRequest serialization, factory methods, and botToken masking")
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
    @DisplayName("Tests method.chat.ui.StatusMessageCode fromString, serialization, and deserialization")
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
    @DisplayName("Tests method.chat.ui.ChatTextFieldEnabledRequest serialization, factory methods, and botToken masking")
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
