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
 * Single image entry inside an {@code IMAGE} block of a Bitrix24 {@link Attach} card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttachImage {

    @JsonProperty("LINK")
    private String link;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("PREVIEW")
    private String preview;

    @JsonProperty("WIDTH")
    private Integer width;

    @JsonProperty("HEIGHT")
    private Integer height;

    public static AttachImage of(String link) {
        return AttachImage.builder()
                .link(link)
                .build();
    }

    public static AttachImage of(String name, String link, String preview) {
        return AttachImage.builder()
                .name(name)
                .link(link)
                .preview(preview)
                .build();
    }
}
