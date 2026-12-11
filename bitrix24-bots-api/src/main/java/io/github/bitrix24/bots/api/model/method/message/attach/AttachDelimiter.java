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
 * {@code DELIMITER} block payload inside a Bitrix24 {@link Attach} card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttachDelimiter {

    @JsonProperty("SIZE")
    private Integer size;

    @JsonProperty("COLOR")
    private String color;

    public static AttachDelimiter defaultDelimiter() {
        return AttachDelimiter.builder()
                .size(200)
                .build();
    }

    public static AttachDelimiter of(Integer size, String color) {
        return AttachDelimiter.builder()
                .size(size)
                .color(color)
                .build();
    }
}
