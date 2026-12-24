package io.github.bitrix24.bots.api.model.method.im;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Request payload for {@code im.v2.Event.get}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImEventGetRequest {

    private Long offset;
    private Integer limit;

    public static ImEventGetRequest ofOffset(Long offset) {
        return ImEventGetRequest.builder().offset(offset).build();
    }
}
