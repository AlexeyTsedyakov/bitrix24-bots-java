package io.github.bitrix24.bots.api.model.method.command;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code imbot.v2.Command.update}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommandUpdateRequest {

    private Long botId;
    @ToString.Exclude
    private String botToken;
    private Long commandId;
    private CommandUpdateFields fields;

    public static CommandUpdateRequest of(Long commandId, CommandUpdateFields fields) {
        return CommandUpdateRequest.builder()
                .commandId(commandId)
                .fields(fields)
                .build();
    }
}
