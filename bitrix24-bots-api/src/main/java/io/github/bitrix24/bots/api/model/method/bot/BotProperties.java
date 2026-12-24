package io.github.bitrix24.bots.api.model.method.bot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.github.bitrix24.bots.api.model.common.Gender;
import io.github.bitrix24.bots.api.model.method.chat.ChatColor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Profile properties of a Bitrix24 Bot (name, avatar, position, etc.).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonIgnoreProperties(ignoreUnknown = true)
public class BotProperties {

    private String name;
    private String lastName;
    private String workPosition;
    private ChatColor color;
    private Gender gender;
    private String avatar;
}
