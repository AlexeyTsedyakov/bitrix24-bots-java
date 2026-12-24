package io.github.bitrix24.bots.api.model.method.message.attach;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.github.bitrix24.bots.api.model.method.message.ColorToken;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Representation of a structured ATTACH card in Bitrix24 messages.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Attach {

    @JsonProperty("ID")
    private Long id;

    @JsonProperty("COLOR_TOKEN")
    private ColorToken colorToken;

    @JsonProperty("COLOR")
    private String color;

    @JsonProperty("DESCRIPTION")
    private String description;

    @JsonProperty("BLOCKS")
    @Builder.Default
    private List<AttachBlock> blocks = new ArrayList<>();

    public Attach addBlock(AttachBlock block) {
        Objects.requireNonNull(block, "block must not be null");
        if (blocks == null) {
            blocks = new ArrayList<>();
        }
        blocks.add(block);
        return this;
    }

    public Attach addMessage(String text) {
        return addBlock(AttachBlock.message(text));
    }

    public Attach addLink(AttachLink link) {
        return addBlock(AttachBlock.link(link));
    }

    public Attach addLinks(List<AttachLink> links) {
        return addBlock(AttachBlock.links(links));
    }

    public Attach addLink(String name, String link, String desc, String preview) {
        return addLink(AttachLink.of(name, link, desc, preview));
    }

    public Attach addUser(AttachUser user) {
        return addBlock(AttachBlock.user(user));
    }

    public Attach addUsers(List<AttachUser> users) {
        return addBlock(AttachBlock.users(users));
    }

    public Attach addUser(String name, String avatar, String link) {
        return addUser(AttachUser.of(name, avatar, link));
    }

    public Attach addGrid(List<AttachGridItem> gridItems) {
        return addBlock(AttachBlock.grid(gridItems));
    }

    public Attach addGrid(AttachGridItem... gridItems) {
        return addBlock(AttachBlock.grid(gridItems));
    }

    public Attach addImage(AttachImage image) {
        return addBlock(AttachBlock.image(image));
    }

    public Attach addImages(List<AttachImage> images) {
        return addBlock(AttachBlock.images(images));
    }

    public Attach addImage(String name, String link, String preview) {
        return addImage(AttachImage.of(name, link, preview));
    }

    public Attach addFile(AttachFile file) {
        return addBlock(AttachBlock.file(file));
    }

    public Attach addFiles(List<AttachFile> files) {
        return addBlock(AttachBlock.files(files));
    }

    public Attach addFile(String name, String link) {
        return addFile(AttachFile.of(name, link));
    }

    public Attach addFile(String name, String link, Long size) {
        return addFile(AttachFile.of(name, link, size));
    }

    public Attach addDelimiter() {
        return addBlock(AttachBlock.delimiter());
    }

    public Attach addDelimiter(AttachDelimiter delimiter) {
        return addBlock(AttachBlock.delimiter(delimiter));
    }

    public Attach addDelimiter(Integer size, String color) {
        return addDelimiter(AttachDelimiter.of(size, color));
    }

    @JsonIgnore
    public boolean isEmpty() {
        return id == null
                && colorToken == null
                && color == null
                && description == null
                && (blocks == null || blocks.isEmpty());
    }

    public static Attach empty() {
        return new Attach();
    }

    public static Attach ofMessage(String message) {
        return Attach.builder().build().addMessage(message);
    }
}
