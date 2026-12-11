package io.github.bitrix24.bots.api.model.method.message.keyboard;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.bitrix24.bots.api.model.common.BitrixFlag;
import io.github.bitrix24.bots.api.model.method.message.ColorToken;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Representation of a single button in a Bitrix24 interactive keyboard.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class KeyboardButton {

    @JsonProperty("TEXT")
    private String text;

    @JsonProperty("TYPE")
    private KeyboardButtonType type;

    @JsonProperty("LINK")
    private String link;

    @JsonProperty("APP_ID")
    private Long appId;

    @JsonProperty("APP_PARAMS")
    private String appParams;

    @JsonProperty("ACTION")
    private KeyboardButtonAction action;

    @JsonProperty("ACTION_VALUE")
    private String actionValue;

    @JsonProperty("COMMAND")
    private String command;

    @JsonProperty("COMMAND_PARAMS")
    private String commandParams;

    @JsonProperty("BLOCK")
    private BitrixFlag block;

    @JsonProperty("DISABLED")
    private BitrixFlag disabled;

    @JsonProperty("CONTEXT")
    private KeyboardButtonContext context;

    @JsonProperty("DISPLAY")
    private KeyboardButtonDisplay display;

    @JsonProperty("WIDTH")
    private Integer width;

    @JsonProperty("BG_COLOR")
    private String bgColor;

    @JsonProperty("BG_COLOR_TOKEN")
    private ColorToken bgColorToken;

    @JsonProperty("TEXT_COLOR")
    private String textColor;

    @JsonProperty("OFF_BG_COLOR")
    private String offBgColor;

    @JsonProperty("OFF_TEXT_COLOR")
    private String offTextColor;

    public static KeyboardButton link(String text, String url) {
        return KeyboardButton.builder()
                .text(text)
                .link(url)
                .build();
    }

    public static KeyboardButton command(String text, String command) {
        return KeyboardButton.builder()
                .text(text)
                .command(command)
                .build();
    }

    public static KeyboardButton command(String text, String command, String params) {
        return KeyboardButton.builder()
                .text(text)
                .command(command)
                .commandParams(params)
                .build();
    }

    public static KeyboardButton action(String text, KeyboardButtonAction action, String actionValue) {
        return KeyboardButton.builder()
                .text(text)
                .action(action)
                .actionValue(actionValue)
                .build();
    }

    public static KeyboardButton put(String text, String textToPut) {
        return action(text, KeyboardButtonAction.PUT, textToPut);
    }

    public static KeyboardButton send(String text, String textToSend) {
        return action(text, KeyboardButtonAction.SEND, textToSend);
    }

    public static KeyboardButton copy(String text, String textToCopy) {
        return action(text, KeyboardButtonAction.COPY, textToCopy);
    }

    public static KeyboardButton call(String text, String phoneNumber) {
        return action(text, KeyboardButtonAction.CALL, phoneNumber);
    }

    public static KeyboardButton dialog(String text, String dialogId) {
        return action(text, KeyboardButtonAction.DIALOG, dialogId);
    }

    public static KeyboardButton newLine() {
        return KeyboardButton.builder()
                .type(KeyboardButtonType.NEWLINE)
                .build();
    }
}
