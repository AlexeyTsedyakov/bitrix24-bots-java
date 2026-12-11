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
 * Single file entry inside a {@code FILE} block of a Bitrix24 {@link Attach} card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttachFile {

    @JsonProperty("LINK")
    private String link;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("SIZE")
    private Long size;

    public static AttachFile of(String name, String link) {
        return AttachFile.builder()
                .name(name)
                .link(link)
                .build();
    }

    public static AttachFile of(String name, String link, Long size) {
        return AttachFile.builder()
                .name(name)
                .link(link)
                .size(size)
                .build();
    }
}
