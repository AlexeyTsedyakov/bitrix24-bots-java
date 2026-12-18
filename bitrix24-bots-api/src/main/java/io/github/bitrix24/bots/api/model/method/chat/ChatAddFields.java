package io.github.bitrix24.bots.api.model.method.chat;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

import java.util.List;

/**
 * Fields used in {@link ChatAddRequest} for {@code imbot.v2.Chat.add}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatAddFields {

    private ChatAddType type;
    private String title;
    private String description;
    private ChatColor color;
    private String avatar;
    private List<Long> userIds;
    private Long ownerId;

    public static ChatAddFields of(String title) {
        return ChatAddFields.builder()
                .title(title)
                .build();
    }

    public static ChatAddFields of(String title, List<Long> userIds) {
        return ChatAddFields.builder()
                .title(title)
                .userIds(userIds)
                .build();
    }
}
