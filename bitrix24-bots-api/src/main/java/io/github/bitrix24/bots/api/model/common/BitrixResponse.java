package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic wrapper for successful Bitrix24 REST API responses.
 *
 * @param <T> type of the payload contained in the {@code result} field
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BitrixResponse<T> {

    /**
     * Payload returned by the REST API method on success.
     */
    private T result;

    /**
     * Total number of items (for list / paginated methods).
     */
    private Integer total;

    /**
     * Next offset for list pagination if there are more records.
     */
    private Integer next;

    /**
     * Timing metadata of the request execution.
     */
    private BitrixTime time;

    /**
     * Creates a successful BitrixResponse with the given result payload.
     *
     * @param result payload
     * @param <T> payload type
     * @return successful response
     */
    public static <T> BitrixResponse<T> ok(T result) {
        return BitrixResponse.<T>builder()
                .result(result)
                .build();
    }
}
