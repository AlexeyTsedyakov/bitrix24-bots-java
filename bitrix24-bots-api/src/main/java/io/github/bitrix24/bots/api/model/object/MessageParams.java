package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.bitrix24.bots.api.model.common.BitrixFlag;
import io.github.bitrix24.bots.api.model.method.message.attach.Attach;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButton;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hybrid representation of {@link Message#getParams()} with typed documented keys
 * and {@link #getAdditionalParams()} preserving any extra or custom keys returned by Bitrix24.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MessageParams {

    @JsonProperty("ATTACH")
    private List<Attach> attach;

    @JsonProperty("KEYBOARD")
    private List<KeyboardButton> keyboard;

    @JsonProperty("FILE_ID")
    private List<Long> fileId;

    @JsonProperty("REPLY_ID")
    private Long replyId;

    @JsonProperty("LIKE")
    private List<Long> like;

    @JsonProperty("IS_EDITED")
    private BitrixFlag isEdited;

    @JsonProperty("IS_DELETED")
    private BitrixFlag isDeleted;

    @Builder.Default
    private Map<String, JsonNode> additionalParams = new LinkedHashMap<>();

    @JsonAnyGetter
    public Map<String, JsonNode> getAdditionalParams() {
        return additionalParams;
    }

    @JsonAnySetter
    public void setAdditionalParam(String key, JsonNode value) {
        if (additionalParams == null) {
            additionalParams = new LinkedHashMap<>();
        }
        additionalParams.put(key, value);
    }

    @JsonIgnore
    public void setAdditionalParams(Map<String, JsonNode> additionalParams) {
        this.additionalParams = additionalParams != null
                ? new LinkedHashMap<>(additionalParams)
                : new LinkedHashMap<>();
    }

    @JsonIgnore
    public JsonNode getParam(String key) {
        return additionalParams != null ? additionalParams.get(key) : null;
    }

    @JsonIgnore
    public boolean isEdited() {
        return isEdited == BitrixFlag.Y;
    }

    @JsonIgnore
    public boolean isDeleted() {
        return isDeleted == BitrixFlag.Y;
    }
}
