package io.github.bitrix24.bots.api.model.method.bot;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.bitrix24.bots.api.model.common.ChatBackgroundId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

import java.util.Optional;

/**
 * Fields used in {@link BotUpdateRequest} for {@code imbot.v2.Bot.update}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BotUpdateFields {

    private BotProperties properties;
    private Boolean isHidden;
    private Boolean isReactionsEnabled;
    private Boolean isSupportOpenline;

    @JsonInclude(value = JsonInclude.Include.NON_NULL, content = JsonInclude.Include.ALWAYS)
    private Optional<ChatBackgroundId> backgroundId;

    private BotEventMode eventMode;
    private String webhookUrl;
    @ToString.Exclude
    private String botToken;

    public BotUpdateFields clearBackground() {
        this.backgroundId = Optional.empty();
        return this;
    }

    public static class BotUpdateFieldsBuilder {

        @JsonProperty("backgroundId")
        public BotUpdateFieldsBuilder backgroundId(Optional<ChatBackgroundId> backgroundId) {
            this.backgroundId = backgroundId;
            return this;
        }

        @JsonIgnore
        public BotUpdateFieldsBuilder backgroundId(ChatBackgroundId backgroundId) {
            this.backgroundId = Optional.ofNullable(backgroundId);
            return this;
        }

        @JsonIgnore
        public BotUpdateFieldsBuilder clearBackground() {
            this.backgroundId = Optional.empty();
            return this;
        }
    }
}
