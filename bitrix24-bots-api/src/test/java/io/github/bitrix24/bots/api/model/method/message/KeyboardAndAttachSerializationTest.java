package io.github.bitrix24.bots.api.model.method.message;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import io.github.bitrix24.bots.api.model.common.BitrixFlag;
import io.github.bitrix24.bots.api.model.method.message.attach.Attach;
import io.github.bitrix24.bots.api.model.method.message.keyboard.Keyboard;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButton;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonContext;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonDisplay;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButtonType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KeyboardAndAttachSerializationTest {

    @Test
    @DisplayName("Should serialize Keyboard and Buttons with uppercase property names")
    void testKeyboardSerialization() {
        Keyboard keyboard = Keyboard.of(
                KeyboardButton.link("Bitrix24 Docs", "https://apidocs.bitrix24.ru"),
                KeyboardButton.newLine(),
                KeyboardButton.builder()
                        .text("Trigger Command")
                        .type(KeyboardButtonType.BUTTON)
                        .command("help")
                        .commandParams("full")
                        .block(BitrixFlag.Y)
                        .disabled(BitrixFlag.N)
                        .context(KeyboardButtonContext.ALL)
                        .display(KeyboardButtonDisplay.LINE)
                        .width(200)
                        .bgColor("#29619b")
                        .bgColorToken(ColorToken.PRIMARY)
                        .textColor("#ffffff")
                        .offBgColor("#cccccc")
                        .offTextColor("#666666")
                        .build(),
                KeyboardButton.put("Put Text", "/help"),
                KeyboardButton.send("Send Text", "I need assistance")
        );

        String json = BitrixJsonMapper.toJson(keyboard);

        assertThat(json).contains("\"BUTTONS\":[");
        assertThat(json).contains("\"TEXT\":\"Bitrix24 Docs\"");
        assertThat(json).contains("\"LINK\":\"https://apidocs.bitrix24.ru\"");
        assertThat(json).contains("\"TYPE\":\"NEWLINE\"");
        assertThat(json).contains("\"TYPE\":\"BUTTON\"");
        assertThat(json).contains("\"COMMAND\":\"help\"");
        assertThat(json).contains("\"COMMAND_PARAMS\":\"full\"");
        assertThat(json).contains("\"BLOCK\":\"Y\"");
        assertThat(json).contains("\"DISABLED\":\"N\"");
        assertThat(json).contains("\"CONTEXT\":\"ALL\"");
        assertThat(json).contains("\"DISPLAY\":\"LINE\"");
        assertThat(json).contains("\"WIDTH\":200");
        assertThat(json).contains("\"BG_COLOR\":\"#29619b\"");
        assertThat(json).contains("\"BG_COLOR_TOKEN\":\"primary\"");
        assertThat(json).contains("\"TEXT_COLOR\":\"#ffffff\"");
        assertThat(json).contains("\"OFF_BG_COLOR\":\"#cccccc\"");
        assertThat(json).contains("\"OFF_TEXT_COLOR\":\"#666666\"");
        assertThat(json).contains("\"ACTION\":\"PUT\"");
        assertThat(json).contains("\"ACTION_VALUE\":\"/help\"");
        assertThat(json).contains("\"ACTION\":\"SEND\"");

        Keyboard deserializedKeyboard = BitrixJsonMapper.fromJson(json, Keyboard.class);
        assertThat(deserializedKeyboard).isEqualTo(keyboard);

        KeyboardButton button = keyboard.getButtons().get(2);
        String buttonJson = BitrixJsonMapper.toJson(button);
        KeyboardButton deserializedButton = BitrixJsonMapper.fromJson(buttonJson, KeyboardButton.class);
        assertThat(deserializedButton).isEqualTo(button);
    }

    @Test
    @DisplayName("Should serialize Attach card with uppercase properties and various blocks")
    void testAttachSerialization() {
        Attach attach = Attach.builder()
                .id(1L)
                .color("#29619b")
                .colorToken(ColorToken.PRIMARY)
                .description("Card summary")
                .build()
                .addMessage("Notice title")
                .addLink("Details", "https://example.com", "Description text", "https://example.com/preview.png")
                .addImage("Diagram", "https://example.com/img.png", null)
                .addDelimiter();

        String json = BitrixJsonMapper.toJson(attach);

        assertThat(json).contains("\"ID\":1");
        assertThat(json).contains("\"COLOR\":\"#29619b\"");
        assertThat(json).contains("\"COLOR_TOKEN\":\"primary\"");
        assertThat(json).contains("\"DESCRIPTION\":\"Card summary\"");
        assertThat(json).contains("\"BLOCKS\":[");
        assertThat(json).contains("\"MESSAGE\":\"Notice title\"");
        assertThat(json).contains("\"LINK\":[{");
        assertThat(json).contains("\"NAME\":\"Details\"");
        assertThat(json).contains("\"LINK\":\"https://example.com\"");
        assertThat(json).contains("\"IMAGE\":[{");
        assertThat(json).contains("\"NAME\":\"Diagram\"");
        assertThat(json).contains("\"DELIMITER\":{\"SIZE\":200}");

        Attach deserialized = BitrixJsonMapper.fromJson(json, Attach.class);
        assertThat(deserialized).isEqualTo(attach);
    }
}
