package io.github.bitrix24.bots.api.model.common.batch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Request payload for Bitrix24 batch method ({@code batch} / {@code rest.batch}).
 */
@Data
@Builder
@NoArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BatchRequest {

    public static final int MAX_COMMANDS = 50;

    @Builder.Default
    private Map<String, Object> cmd = new LinkedHashMap<>();

    @Builder.Default
    private Boolean halt = false;

    public BatchRequest(Map<String, Object> cmd, Boolean halt) {
        validateCmd(cmd);
        this.cmd = cmd;
        this.halt = halt;
    }

    public void setCmd(Map<String, Object> cmd) {
        validateCmd(cmd);
        this.cmd = cmd;
    }

    public BatchRequest addCommand(String name, String query) {
        if (cmd == null) {
            cmd = new LinkedHashMap<>();
        }
        if (!cmd.containsKey(name)) {
            validateCommandCount(cmd.size() + 1);
        }
        cmd.put(name, query);
        return this;
    }

    public static BatchRequest of(Map<String, Object> cmd) {
        return BatchRequest.builder()
                .cmd(cmd)
                .build();
    }

    public static BatchRequest of(Map<String, Object> cmd, boolean halt) {
        return BatchRequest.builder()
                .cmd(cmd)
                .halt(halt)
                .build();
    }

    private static void validateCmd(Map<String, Object> cmd) {
        if (cmd != null) {
            validateCommandCount(cmd.size());
        }
    }

    private static void validateCommandCount(int count) {
        if (count > MAX_COMMANDS) {
            throw new IllegalArgumentException(
                    "Batch request cannot contain more than " + MAX_COMMANDS + " commands");
        }
    }
}
