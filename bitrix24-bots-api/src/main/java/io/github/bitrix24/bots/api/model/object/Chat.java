package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.bitrix24.bots.api.json.BitrixObjectOrFalseDeserializer;
import io.github.bitrix24.bots.api.model.common.ChatBackgroundId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.Instant;
import java.util.List;

/**
 * Chat details provided in Bitrix24 bot events and {@code imbot.v2} / {@code im.v2} responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Chat {

    private Long id;
    private String dialogId;
    private String name;
    private String type;
    private String messageType;
    private Long owner;
    private String color;
    private String avatar;
    private String description;
    private Boolean extranet;
    private ChatRole role;
    private Boolean containsCollaber;
    private List<Long> muteList;
    private String entityType;
    private String entityId;
    private String entityData1;
    private String entityData2;
    private String entityData3;
    private ChatEntityLink entityLink;
    private Long diskFolderId;
    private ChatPermissions permissions;
    private Long parentChatId;
    private Long parentMessageId;
    private Boolean isNew;
    private Boolean textFieldEnabled;
    private ChatBackgroundId backgroundId;
    private Boolean hasManageCapability;
    private Boolean canHaveThreads;

    // Additional fields (only in method responses, e.g., imbot.v2.Chat.get, imbot.v2.Chat.add)
    private Instant dateCreate;
    private Long lastMessageId;
    private Long lastId;
    private List<Long> managerList;
    private Integer messageCount;
    private Integer userCounter;
    private Long unreadId;
    private ChatLastMessageViews lastMessageViews;
    private Long markedId;

    @JsonProperty("public")
    @JsonDeserialize(using = BitrixObjectOrFalseDeserializer.class)
    private ChatPublicLink publicSettings;
}
