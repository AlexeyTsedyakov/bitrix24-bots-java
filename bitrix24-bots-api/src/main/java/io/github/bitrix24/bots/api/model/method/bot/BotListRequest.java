package io.github.bitrix24.bots.api.model.method.bot;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code imbot.v2.Bot.list}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BotListRequest {

    @ToString.Exclude
    private String botToken;
    private BotListFilter filter;
    private Integer limit;
    private Integer offset;

    public static BotListRequest ofFilter(BotListFilter filter) {
        return BotListRequest.builder().filter(filter).build();
    }

    public static BotListRequest ofType(BotType type) {
        return ofFilter(BotListFilter.ofType(type));
    }
}
