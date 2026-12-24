package io.github.bitrix24.bots.api.model.method.message.attach;

import com.fasterxml.jackson.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Single typed block element in {@link Attach#getBlocks()}.
 * Each permitted implementation serializes with exactly one uppercase key ({@code MESSAGE},
 * {@code LINK}, {@code USER}, {@code GRID}, {@code IMAGE}, {@code FILE}, or {@code DELIMITER}).
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.DEDUCTION, defaultImpl = AttachBlock.UnknownBlock.class)
@JsonSubTypes({
        @JsonSubTypes.Type(AttachBlock.MessageBlock.class),
        @JsonSubTypes.Type(AttachBlock.LinkBlock.class),
        @JsonSubTypes.Type(AttachBlock.UserBlock.class),
        @JsonSubTypes.Type(AttachBlock.GridBlock.class),
        @JsonSubTypes.Type(AttachBlock.ImageBlock.class),
        @JsonSubTypes.Type(AttachBlock.FileBlock.class),
        @JsonSubTypes.Type(AttachBlock.DelimiterBlock.class)
})
public sealed interface AttachBlock permits
        AttachBlock.MessageBlock,
        AttachBlock.LinkBlock,
        AttachBlock.UserBlock,
        AttachBlock.GridBlock,
        AttachBlock.ImageBlock,
        AttachBlock.FileBlock,
        AttachBlock.DelimiterBlock,
        AttachBlock.UnknownBlock {

    /**
     * {@code MESSAGE} text block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record MessageBlock(@JsonProperty("MESSAGE") String message) implements AttachBlock {
        public MessageBlock {
            Objects.requireNonNull(message, "message must not be null");
        }
    }

    /**
     * {@code LINK} block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record LinkBlock(@JsonProperty("LINK") List<AttachLink> link) implements AttachBlock {
        public LinkBlock {
            Objects.requireNonNull(link, "link must not be null");
            link = List.copyOf(link);
        }
    }

    /**
     * {@code USER} block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record UserBlock(@JsonProperty("USER") List<AttachUser> user) implements AttachBlock {
        public UserBlock {
            Objects.requireNonNull(user, "user must not be null");
            user = List.copyOf(user);
        }
    }

    /**
     * {@code GRID} block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record GridBlock(@JsonProperty("GRID") List<AttachGridItem> grid) implements AttachBlock {
        public GridBlock {
            Objects.requireNonNull(grid, "grid must not be null");
            grid = List.copyOf(grid);
        }
    }

    /**
     * {@code IMAGE} block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record ImageBlock(@JsonProperty("IMAGE") List<AttachImage> image) implements AttachBlock {
        public ImageBlock {
            Objects.requireNonNull(image, "image must not be null");
            image = List.copyOf(image);
        }
    }

    /**
     * {@code FILE} block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record FileBlock(@JsonProperty("FILE") List<AttachFile> file) implements AttachBlock {
        public FileBlock {
            Objects.requireNonNull(file, "file must not be null");
            file = List.copyOf(file);
        }
    }

    /**
     * {@code DELIMITER} block.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record DelimiterBlock(@JsonProperty("DELIMITER") AttachDelimiter delimiter) implements AttachBlock {
        public DelimiterBlock {
            Objects.requireNonNull(delimiter, "delimiter must not be null");
        }
    }

    /**
     * Fallback block preserving raw key-value pairs for unrecognized {@code ATTACH} block types.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record UnknownBlock(Map<String, JsonNode> properties) implements AttachBlock {
        @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
        public UnknownBlock(Map<String, JsonNode> properties) {
            this.properties = properties != null ? Map.copyOf(properties) : Map.of();
        }

        @JsonValue
        public Map<String, JsonNode> properties() {
            return properties;
        }
    }

    static MessageBlock message(String text) {
        return new MessageBlock(text);
    }

    static LinkBlock link(AttachLink link) {
        Objects.requireNonNull(link, "link must not be null");
        return new LinkBlock(List.of(link));
    }

    static LinkBlock links(List<AttachLink> links) {
        return new LinkBlock(links);
    }

    static UserBlock user(AttachUser user) {
        Objects.requireNonNull(user, "user must not be null");
        return new UserBlock(List.of(user));
    }

    static UserBlock users(List<AttachUser> users) {
        return new UserBlock(users);
    }

    static GridBlock grid(List<AttachGridItem> items) {
        return new GridBlock(items);
    }

    static GridBlock grid(AttachGridItem... items) {
        Objects.requireNonNull(items, "items must not be null");
        return new GridBlock(List.of(items));
    }

    static ImageBlock image(AttachImage image) {
        Objects.requireNonNull(image, "image must not be null");
        return new ImageBlock(List.of(image));
    }

    static ImageBlock images(List<AttachImage> images) {
        return new ImageBlock(images);
    }

    static FileBlock file(AttachFile file) {
        Objects.requireNonNull(file, "file must not be null");
        return new FileBlock(List.of(file));
    }

    static FileBlock files(List<AttachFile> files) {
        return new FileBlock(files);
    }

    static DelimiterBlock delimiter() {
        return new DelimiterBlock(AttachDelimiter.defaultDelimiter());
    }

    static DelimiterBlock delimiter(AttachDelimiter delimiter) {
        return new DelimiterBlock(delimiter);
    }
}
