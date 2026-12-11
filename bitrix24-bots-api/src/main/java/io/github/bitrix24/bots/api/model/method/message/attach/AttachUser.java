package io.github.bitrix24.bots.api.model.method.message.attach;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * {@code USER} block payload inside a Bitrix24 {@link Attach} card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttachUser {

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("AVATAR")
    private String avatar;

    @JsonProperty("LINK")
    private String link;

    @JsonProperty("USER_ID")
    private Long userId;

    @JsonProperty("CHAT_ID")
    private Long chatId;

    @JsonProperty("BOT_ID")
    private Long botId;

    @JsonProperty("NETWORK_ID")
    private String networkId;

    @JsonProperty("AVATAR_TYPE")
    private AttachUserAvatarType avatarType;

    public static AttachUser of(String name) {
        return AttachUser.builder()
                .name(name)
                .build();
    }

    public static AttachUser of(String name, String avatar, String link) {
        return AttachUser.builder()
                .name(name)
                .avatar(avatar)
                .link(link)
                .build();
    }
}
