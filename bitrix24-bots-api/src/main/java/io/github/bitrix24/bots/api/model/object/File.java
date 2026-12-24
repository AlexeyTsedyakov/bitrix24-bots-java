package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.json.BitrixObjectOrFalseDeserializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.Instant;

/**
 * Metadata of a file attached to a message or uploaded via {@code imbot.v2.File.upload}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class File {

    private Long id;
    private Long chatId;
    private Instant date;
    private FileType type;
    private String name;
    private String extension;
    private Long size;
    private Integer duration;

    @JsonDeserialize(using = BitrixObjectOrFalseDeserializer.class)
    private FileImage image;
    private Long authorId;
    private String authorName;
    private Boolean isTranscribable;
    private Boolean isVideoNote;
    private Boolean isVoiceNote;

    // Additional fields (returned by im.v2.File.upload)
    private String status;
    private Integer progress;
    private String urlPreview;
    private String urlShow;
    private String urlDownload;
    private JsonNode viewerAttrs;
    private JsonNode mediaUrl;
}
