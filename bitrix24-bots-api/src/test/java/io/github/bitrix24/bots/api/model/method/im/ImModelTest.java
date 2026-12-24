package io.github.bitrix24.bots.api.model.method.im;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
