package io.github.bitrix24.bots.api.model.common;

import io.github.bitrix24.bots.api.exception.BitrixApiException;
import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import io.github.bitrix24.bots.api.model.common.batch.BatchRequest;
import io.github.bitrix24.bots.api.model.common.batch.BatchResult;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommonModelTest {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class ListItem {
        private Long id;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class ItemsResult {
        private List<ListItem> items;
    }

    @Test
    @DisplayName("Tests common.BitrixResponse deserialization, empty error string handling, and serialization")
    void testBitrixResponseDeserializationAndSerialization() {
        String listJson = """
                {
                    "result": {
                        "items": [
                            {"id": 101},
                            {"id": 102}
                        ]
                    },
                    "total": 73,
                    "next": 50,
                    "time": {
                        "start": 1728626400.123,
                        "finish": 1728626400.234,
                        "duration": 0.111,
                        "processing": 0.045,
                        "date_start": "2024-10-11T10:00:00+03:00",
                        "date_finish": "2024-10-11T10:00:00+03:00"
                    }
                }
                """;

        BitrixResponse<ItemsResult> listResponse = BitrixJsonMapper.parseResponse(listJson, ItemsResult.class);
        assertThat(listResponse).isNotNull();
        assertThat(listResponse.isSuccess()).isTrue();
        assertThat(listResponse.isError()).isFalse();
        assertThat(listResponse.getTotal()).isEqualTo(73);
        assertThat(listResponse.getNext()).isEqualTo(50);
        assertThat(listResponse.getTime()).isNotNull();
        assertThat(listResponse.getTime().getDuration()).isEqualTo(0.111);
        assertThat(listResponse.getResultOrThrow().getItems())
                .containsExactly(new ListItem(101L), new ListItem(102L));

        String errorJson = """
                {
                    "error": "ACCESS_DENIED",
                    "error_description": "Access denied"
                }
                """;

        BitrixResponse<ItemsResult> errorResponse = BitrixJsonMapper.parseResponse(errorJson, ItemsResult.class);
        assertThat(errorResponse).isNotNull();
        assertThat(errorResponse.isError()).isTrue();
        assertThat(errorResponse.isSuccess()).isFalse();
        assertThat(errorResponse.getError()).isEqualTo("ACCESS_DENIED");
        assertThat(errorResponse.getErrorDescription()).isEqualTo("Access denied");
        assertThatThrownBy(errorResponse::getResultOrThrow)
                .isInstanceOf(BitrixApiException.class)
                .satisfies(ex -> {
                    BitrixApiException apiEx = (BitrixApiException) ex;
                    assertThat(apiEx.getError()).isEqualTo("ACCESS_DENIED");
                    assertThat(apiEx.getErrorDescription()).isEqualTo("Access denied");
                });

        String emptyCodeErrorJson = """
                {
                    "error": "",
                    "error_description": "Not found"
                }
                """;

        BitrixResponse<ItemsResult> emptyCodeError = BitrixJsonMapper.parseResponse(emptyCodeErrorJson, ItemsResult.class);
        assertThat(emptyCodeError).isNotNull();
        assertThat(emptyCodeError.isError()).isTrue();
        assertThat(emptyCodeError.isSuccess()).isFalse();
        assertThatThrownBy(emptyCodeError::getResultOrThrow)
                .isInstanceOf(BitrixApiException.class)
                .satisfies(ex -> {
                    BitrixApiException apiEx = (BitrixApiException) ex;
                    assertThat(apiEx.getError()).isEmpty();
                    assertThat(apiEx.getErrorDescription()).isEqualTo("Not found");
                });

        BitrixResponse<String> okResponse = BitrixResponse.ok("done");
        String okJson = BitrixJsonMapper.toJson(okResponse);
        assertThat(okJson)
                .contains("\"result\":\"done\"")
                .doesNotContain("\"success\"")
                .doesNotContain("\"error\"")
                .doesNotContain("\"resultOrThrow\"");

        BitrixResponse<String> errFactory = BitrixResponse.error("ACCESS_DENIED", "Access denied");
        String errJson = BitrixJsonMapper.toJson(errFactory);
        assertThat(errJson)
                .contains("\"error\":\"ACCESS_DENIED\"")
                .contains("\"error_description\":\"Access denied\"")
                .doesNotContain("\"success\"")
                .doesNotContain("\"resultOrThrow\"");
    }

    @Test
    @DisplayName("Tests common.BitrixErrorResponse serialization and deserialization")
    void testBitrixErrorResponseSerializationAndDeserialization() {
        String docJson = """
                {
                    "error": "ERROR_HANDLER_ALREADY_EXIST",
                    "error_description": "Handler already exists!"
                }
                """;

        BitrixErrorResponse parsed = BitrixJsonMapper.fromJson(docJson, BitrixErrorResponse.class);
        assertThat(parsed).isNotNull();
        assertThat(parsed.getError()).isEqualTo("ERROR_HANDLER_ALREADY_EXIST");
        assertThat(parsed.getErrorDescription()).isEqualTo("Handler already exists!");

        String emptyCodeJson = """
                {
                    "error": "",
                    "error_description": "Not found"
                }
                """;

        BitrixErrorResponse emptyCode = BitrixJsonMapper.fromJson(emptyCodeJson, BitrixErrorResponse.class);
        assertThat(emptyCode).isNotNull();
        assertThat(emptyCode.getError()).isEmpty();
        assertThat(emptyCode.getErrorDescription()).isEqualTo("Not found");

        String serialized = BitrixJsonMapper.toJson(parsed);
        assertThat(serialized)
                .contains("\"error\":\"ERROR_HANDLER_ALREADY_EXIST\"")
                .contains("\"error_description\":\"Handler already exists!\"");
        assertThat(BitrixJsonMapper.fromJson(serialized, BitrixErrorResponse.class)).isEqualTo(parsed);
    }

    @Test
    @DisplayName("Tests common.BitrixTime serialization, deserialization, and instant helpers")
    void testBitrixTimeSerializationAndDeserialization() {
        String docJson = """
                {
                    "start": 1757424671.509725,
                    "finish": 1757424672.203906,
                    "duration": 0.694180965423584,
                    "processing": 0.6726489067077637,
                    "date_start": "2025-09-09T16:31:11+03:00",
                    "date_finish": "2025-09-09T16:31:12+03:00",
                    "operating_reset_at": 1757425271,
                    "operating": 0.6726338863372803
                }
                """;

        BitrixTime time = BitrixJsonMapper.fromJson(docJson, BitrixTime.class);
        assertThat(time).isNotNull();
        assertThat(time.getStart()).isEqualTo(1757424671.509725);
        assertThat(time.getFinish()).isEqualTo(1757424672.203906);
        assertThat(time.getDuration()).isEqualTo(0.694180965423584);
        assertThat(time.getProcessing()).isEqualTo(0.6726489067077637);
        assertThat(time.getDateStart()).isEqualTo(OffsetDateTime.of(2025, 9, 9, 16, 31, 11, 0, ZoneOffset.ofHours(3)));
        assertThat(time.getDateFinish()).isEqualTo(OffsetDateTime.of(2025, 9, 9, 16, 31, 12, 0, ZoneOffset.ofHours(3)));
        assertThat(time.getOperatingResetAt()).isEqualTo(1757425271L);
        assertThat(time.getOperating()).isEqualTo(0.6726338863372803);
        assertThat(time.getStartInstant()).isEqualTo(time.getDateStart().toInstant());
        assertThat(time.getFinishInstant()).isEqualTo(time.getDateFinish().toInstant());

        String serialized = BitrixJsonMapper.toJson(time);
        assertThat(serialized)
                .contains("\"date_start\"")
                .contains("\"date_finish\"")
                .contains("\"operating_reset_at\":1757425271")
                .contains("\"operating\":0.6726338863372803")
                .doesNotContain("\"startInstant\"")
                .doesNotContain("\"finishInstant\"");

        BitrixTime roundTrip = BitrixJsonMapper.fromJson(serialized, BitrixTime.class);
        assertThat(roundTrip).isNotNull();
        assertThat(roundTrip.getStart()).isEqualTo(time.getStart());
        assertThat(roundTrip.getFinish()).isEqualTo(time.getFinish());
        assertThat(roundTrip.getDuration()).isEqualTo(time.getDuration());
        assertThat(roundTrip.getProcessing()).isEqualTo(time.getProcessing());
        assertThat(roundTrip.getStartInstant()).isEqualTo(time.getStartInstant());
        assertThat(roundTrip.getFinishInstant()).isEqualTo(time.getFinishInstant());
        assertThat(roundTrip.getOperatingResetAt()).isEqualTo(time.getOperatingResetAt());
        assertThat(roundTrip.getOperating()).isEqualTo(time.getOperating());
    }

    @Test
    @DisplayName("Tests common.batch.BatchRequest serialization, deserialization, command order, and factory methods")
    void testBatchRequestSerializationAndDeserialization() {
        BatchRequest request = new BatchRequest()
                .addCommand("get_user", "user.current")
                .addCommand("get_department", "department.get?ID=$result[get_user][UF_DEPARTMENT][0]");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"halt\":false")
                .contains("\"cmd\":{");
        assertThat(json.indexOf("\"get_user\"")).isLessThan(json.indexOf("\"get_department\""));

        String docJson = """
                {
                    "halt": 0,
                    "cmd": {
                        "get_user": "user.current",
                        "get_department": "department.get?ID=$result[get_user][UF_DEPARTMENT][0]"
                    }
                }
                """;
        BatchRequest parsed = BitrixJsonMapper.fromJson(docJson, BatchRequest.class);
        assertThat(parsed).isNotNull();
        assertThat(parsed.getHalt()).isFalse();
        assertThat(parsed.getCmd()).containsExactly(
                Map.entry("get_user", "user.current"),
                Map.entry("get_department", "department.get?ID=$result[get_user][UF_DEPARTMENT][0]")
        );

        Map<String, Object> cmd = Map.of("user", "user.current");
        BatchRequest defaultHalt = BatchRequest.of(cmd);
        assertThat(defaultHalt.getHalt()).isFalse();
        assertThat(defaultHalt.getCmd()).isEqualTo(cmd);

        BatchRequest withHalt = BatchRequest.of(cmd, true);
        assertThat(withHalt.getHalt()).isTrue();
        assertThat(withHalt.getCmd()).isEqualTo(cmd);
    }

    @Test
    @DisplayName("Tests common.batch.BatchRequest enforces max 50 commands limit")
    void testBatchRequestMaxCommandsLimit() {
        BatchRequest request = new BatchRequest();
        for (int i = 1; i <= BatchRequest.MAX_COMMANDS; i++) {
            request.addCommand("cmd_" + i, "user.current");
        }
        assertThat(request.getCmd()).hasSize(BatchRequest.MAX_COMMANDS);

        // Overwriting an existing command at the limit should still succeed
        request.addCommand("cmd_50", "imbot.v2.Bot.list");
        assertThat(request.getCmd()).hasSize(BatchRequest.MAX_COMMANDS);
        assertThat(request.getCmd()).containsEntry("cmd_50", "imbot.v2.Bot.list");

        assertThatThrownBy(() -> request.addCommand("cmd_51", "user.current"))
                .isInstanceOf(IllegalArgumentException.class);

        Map<String, Object> tooManyCommands = new LinkedHashMap<>();
        for (int i = 1; i <= BatchRequest.MAX_COMMANDS + 1; i++) {
            tooManyCommands.put("cmd_" + i, "user.current");
        }

        assertThatThrownBy(() -> BatchRequest.of(tooManyCommands))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BatchRequest.builder().cmd(tooManyCommands).build())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BatchRequest(tooManyCommands, false))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new BatchRequest().setCmd(tooManyCommands))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Tests common.batch.BatchResult deserialization (with PHP [] empty maps), error entries, and serialization")
    void testBatchResultDeserializationAndSerialization() {
        String successJson = """
                {
                    "result": {
                        "result": {
                            "get_user": {
                                "ID": "1",
                                "NAME": "John"
                            },
                            "get_department": [
                                {
                                    "ID": "1",
                                    "NAME": "DEMO",
                                    "SORT": 500
                                }
                            ]
                        },
                        "result_error": [],
                        "result_total": {
                            "get_department": 1
                        },
                        "result_next": [],
                        "result_time": {
                            "get_user": {
                                "start": 1724916859.46156,
                                "finish": 1724916859.464775,
                                "duration": 0.0032150745391845703,
                                "processing": 0.003075838088989258,
                                "date_start": "2024-08-29T10:34:19+03:00",
                                "date_finish": "2024-08-29T10:34:19+03:00"
                            },
                            "get_department": {
                                "start": 1724916859.464944,
                                "finish": 1724916859.471518,
                                "duration": 0.006574153900146484,
                                "processing": 0.005941152572631836,
                                "date_start": "2024-08-29T10:34:19+03:00",
                                "date_finish": "2024-08-29T10:34:19+03:00"
                            }
                        }
                    },
                    "time": {
                        "start": 1724916859.421475,
                        "finish": 1724916859.471588,
                        "duration": 0.05011296272277832,
                        "processing": 0.010200977325439453,
                        "date_start": "2024-08-29T10:34:19+03:00",
                        "date_finish": "2024-08-29T10:34:19+03:00"
                    }
                }
                """;

        BitrixResponse<BatchResult> successResponse = BitrixJsonMapper.parseResponse(successJson, BatchResult.class);
        assertThat(successResponse).isNotNull();
        assertThat(successResponse.isSuccess()).isTrue();
        assertThat(successResponse.getTime()).isNotNull();
        assertThat(successResponse.getTime().getDuration()).isEqualTo(0.05011296272277832);

        BatchResult successResult = successResponse.getResultOrThrow();
        assertThat(successResult.getResult()).containsKeys("get_user", "get_department");
        assertThat(successResult.getResultError()).isNotNull().isEmpty();
        assertThat(successResult.getResultTotal()).containsEntry("get_department", 1);
        assertThat(successResult.getResultNext()).isNotNull().isEmpty();
        assertThat(successResult.getResultTime()).containsKeys("get_user", "get_department");
        assertThat(successResult.getResultTime().get("get_user").getStart()).isEqualTo(1724916859.46156);
        assertThat(successResult.getResultTime().get("get_user").getDuration()).isEqualTo(0.0032150745391845703);
        assertThat(successResult.getResultTime().get("get_user").getDateStart())
                .isEqualTo(OffsetDateTime.of(2024, 8, 29, 10, 34, 19, 0, ZoneOffset.ofHours(3)));

        String errorJson = """
                {
                    "result": {
                        "result": [],
                        "result_error": {
                            "get_user": {
                                "error": "insufficient_scope",
                                "error_description": ""
                            },
                            "get_department": {
                                "error": "ERROR_BATCH_LENGTH_EXCEEDED",
                                "error_description": "Max batch length exceeded"
                            }
                        },
                        "result_total": [],
                        "result_next": [],
                        "result_time": []
                    }
                }
                """;

        BitrixResponse<BatchResult> errorResponse = BitrixJsonMapper.parseResponse(errorJson, BatchResult.class);
        assertThat(errorResponse).isNotNull();
        assertThat(errorResponse.isSuccess()).isTrue();

        BatchResult errorResult = errorResponse.getResultOrThrow();
        assertThat(errorResult.getResult()).isNotNull().isEmpty();
        assertThat(errorResult.getResultError()).hasSize(2);
        assertThat(errorResult.getResultError().get("get_user"))
                .isEqualTo(BitrixErrorResponse.builder()
                        .error("insufficient_scope")
                        .errorDescription("")
                        .build());
        assertThat(errorResult.getResultError().get("get_department"))
                .isEqualTo(BitrixErrorResponse.builder()
                        .error("ERROR_BATCH_LENGTH_EXCEEDED")
                        .errorDescription("Max batch length exceeded")
                        .build());
        assertThat(errorResult.getResultTotal()).isNotNull().isEmpty();
        assertThat(errorResult.getResultNext()).isNotNull().isEmpty();
        assertThat(errorResult.getResultTime()).isNotNull().isEmpty();

        BitrixTime itemTime = BitrixTime.builder()
                .start(1724916859.46156)
                .duration(0.0032)
                .build();
        BatchResult toSerialize = BatchResult.builder()
                .result(Map.of("get_deals", List.of(Map.of("ID", "10"))))
                .resultError(Map.of("bad_cmd", BitrixErrorResponse.builder()
                        .error("ERROR_METHOD_NOT_FOUND")
                        .errorDescription("Method not found!")
                        .build()))
                .resultTotal(Map.of("get_deals", 120))
                .resultNext(Map.of("get_deals", 50))
                .resultTime(Map.of("get_deals", itemTime))
                .build();

        String serialized = BitrixJsonMapper.toJson(toSerialize);
        assertThat(serialized)
                .contains("\"result\":{")
                .contains("\"result_error\":{")
                .contains("\"result_total\":{\"get_deals\":120}")
                .contains("\"result_next\":{\"get_deals\":50}")
                .contains("\"result_time\":{");

        BatchResult roundTrip = BitrixJsonMapper.fromJson(serialized, BatchResult.class);
        assertThat(roundTrip).isEqualTo(toSerialize);
    }

    @Test
    @DisplayName("Tests common.BooleanResult deserialization (with BitrixResponse wrapper) and serialization")
    void testBooleanResultDeserializationAndSerialization() {
        String responseJson = """
                {
                    "result": {
                        "result": true
                    }
                }
                """;

        BitrixResponse<BooleanResult> wrapped = BitrixJsonMapper.parseResponse(responseJson, BooleanResult.class);
        assertThat(wrapped).isNotNull();
        assertThat(wrapped.isSuccess()).isTrue();
        assertThat(wrapped.getResultOrThrow()).isNotNull();
        assertThat(wrapped.getResultOrThrow().getResult()).isTrue();

        BooleanResult falseResult = BitrixJsonMapper.fromJson("{\"result\": false}", BooleanResult.class);
        assertThat(falseResult).isNotNull();
        assertThat(falseResult.getResult()).isFalse();

        BooleanResult created = BooleanResult.of(true);
        String serialized = BitrixJsonMapper.toJson(created);
        assertThat(serialized).isEqualTo("{\"result\":true}");
        assertThat(BitrixJsonMapper.fromJson(serialized, BooleanResult.class)).isEqualTo(created);
    }

    @Test
    @DisplayName("Tests common.SortOrder serialization and case-insensitive deserialization")
    void testSortOrderSerializationAndDeserialization() {
        assertThat(BitrixJsonMapper.toJson(SortOrder.ASC)).isEqualTo("\"ASC\"");
        assertThat(BitrixJsonMapper.toJson(SortOrder.DESC)).isEqualTo("\"DESC\"");
        assertThat(BitrixJsonMapper.fromJson("\"asc\"", SortOrder.class)).isEqualTo(SortOrder.ASC);
        assertThat(BitrixJsonMapper.fromJson("\"DESC\"", SortOrder.class)).isEqualTo(SortOrder.DESC);
        assertThat(BitrixJsonMapper.fromJson("\"  \"", SortOrder.class)).isNull();
        assertThat(BitrixJsonMapper.fromJson("\"unknown\"", SortOrder.class)).isNull();
    }
}
