package io.github.bitrix24.bots.api.model.method.im;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ImModelTest {

    @Test
    @DisplayName("Tests method.im.ImEventGetRequest serialization, empty payload, and factory method")
    void testImEventGetRequestSerialization() {
        ImEventGetRequest request = ImEventGetRequest.builder()
                .offset(2000L)
                .limit(50)
                .build();

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"offset\":2000")
                .contains("\"limit\":50");

        ImEventGetRequest deserialized = BitrixJsonMapper.fromJson(json, ImEventGetRequest.class);
        assertThat(deserialized).isEqualTo(request);

        assertThat(BitrixJsonMapper.toJson(ImEventGetRequest.builder().build())).isEqualTo("{}");

        ImEventGetRequest factoryRequest = ImEventGetRequest.ofOffset(2000L);
        assertThat(factoryRequest.getOffset()).isEqualTo(2000L);
        assertThat(factoryRequest.getLimit()).isNull();
    }

    @Test
    @DisplayName("Tests method.im.ImFileUploadRequest serialization and factory methods")
    void testImFileUploadRequestSerialization(@TempDir Path tempDir) throws IOException {
        ImFileUploadRequest request = ImFileUploadRequest.ofBytes(
                "chat5",
                "report.txt",
                "Hello World!".getBytes(StandardCharsets.UTF_8),
                "Here is the report"
        );

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"name\":\"report.txt\"")
                .contains("\"content\":\"SGVsbG8gV29ybGQh\"")
                .contains("\"message\":\"Here is the report\"");

        ImFileUploadRequest deserialized = BitrixJsonMapper.fromJson(json, ImFileUploadRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ImFileUploadRequest base64Request = ImFileUploadRequest.ofBase64("chat5", "report.txt", "SGVsbG8gV29ybGQh", null);
        assertThat(base64Request.getFields().getMessage()).isNull();

        Path filePath = tempDir.resolve("report.txt");
        Files.writeString(filePath, "Hello World!", StandardCharsets.UTF_8);
        ImFileUploadRequest pathRequest = ImFileUploadRequest.ofPath("chat5", filePath, "From disk");
        assertThat(pathRequest.getDialogId()).isEqualTo("chat5");
        assertThat(pathRequest.getFields().getName()).isEqualTo("report.txt");
        assertThat(pathRequest.getFields().getContent()).isEqualTo("SGVsbG8gV29ybGQh");
        assertThat(pathRequest.getFields().getMessage()).isEqualTo("From disk");
    }

    @Test
    @DisplayName("Tests method.im.ImFileDownloadRequest serialization and factory method")
    void testImFileDownloadRequestSerialization() {
        ImFileDownloadRequest request = ImFileDownloadRequest.of("chat5", 138L);

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"fileId\":138");

        ImFileDownloadRequest deserialized = BitrixJsonMapper.fromJson(json, ImFileDownloadRequest.class);
        assertThat(deserialized).isEqualTo(request);
    }
}
