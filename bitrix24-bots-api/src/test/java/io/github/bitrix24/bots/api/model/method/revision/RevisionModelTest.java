package io.github.bitrix24.bots.api.model.method.revision;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RevisionModelTest {

    @Test
    @DisplayName("Tests method.revision.RevisionGetResult deserialization and round-trip serialization")
    void testRevisionGetResultDeserialization() {
        String json = """
                {
                    "rest": 35,
                    "web": 131,
                    "mobile": 34,
                    "desktop": 6
                }
                """;

        RevisionGetResult result = BitrixJsonMapper.fromJson(json, RevisionGetResult.class);
        assertThat(result).isNotNull();
        assertThat(result.getRest()).isEqualTo(35);
        assertThat(result.getWeb()).isEqualTo(131);
        assertThat(result.getMobile()).isEqualTo(34);
        assertThat(result.getDesktop()).isEqualTo(6);

        String serialized = BitrixJsonMapper.toJson(result);
        assertThat(BitrixJsonMapper.fromJson(serialized, RevisionGetResult.class)).isEqualTo(result);
    }
}
