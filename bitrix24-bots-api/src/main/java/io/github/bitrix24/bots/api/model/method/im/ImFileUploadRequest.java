package io.github.bitrix24.bots.api.model.method.im;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.model.method.file.FileUploadFields;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Request payload for {@code im.v2.File.upload}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImFileUploadRequest {

    private String dialogId;
    private FileUploadFields fields;

    public static ImFileUploadRequest of(String dialogId, FileUploadFields fields) {
        return ImFileUploadRequest.builder()
                .dialogId(dialogId)
                .fields(fields)
                .build();
    }

    public static ImFileUploadRequest ofBase64(String dialogId, String name, String base64Content, String message) {
        return of(dialogId, FileUploadFields.ofBase64(name, base64Content, message));
    }

    public static ImFileUploadRequest ofBytes(String dialogId, String name, byte[] fileBytes, String message) {
        return of(dialogId, FileUploadFields.ofBytes(name, fileBytes, message));
    }

    public static ImFileUploadRequest ofPath(String dialogId, Path path, String message) throws IOException {
        return of(dialogId, FileUploadFields.ofPath(path, message));
    }
}
