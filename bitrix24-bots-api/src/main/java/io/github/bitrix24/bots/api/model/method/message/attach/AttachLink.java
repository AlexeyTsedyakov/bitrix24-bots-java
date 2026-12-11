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
 * {@code LINK} block payload inside a Bitrix24 {@link Attach} card.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AttachLink {

    @JsonProperty("LINK")
    private String link;

    @JsonProperty("NAME")
    private String name;

    @JsonProperty("DESC")
    private String desc;

    @JsonProperty("HTML")
    private String html;

    @JsonProperty("PREVIEW")
    private String preview;

    @JsonProperty("WIDTH")
    private Integer width;

    @JsonProperty("HEIGHT")
    private Integer height;

    @JsonProperty("USER_ID")
    private Long userId;

    @JsonProperty("CHAT_ID")
    private Long chatId;

    @JsonProperty("NETWORK_ID")
    private String networkId;

    public static AttachLink of(String name, String link) {
        return AttachLink.builder()
                .name(name)
                .link(link)
                .build();
    }

    public static AttachLink of(String name, String link, String desc, String preview) {
        return AttachLink.builder()
                .name(name)
                .link(link)
                .desc(desc)
                .preview(preview)
                .build();
    }
}
