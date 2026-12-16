package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.*;
import io.github.bitrix24.bots.api.exception.BitrixApiException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic wrapper for all Bitrix24 REST API responses.
 *
 * @param <T> type of the payload contained in the {@code result} field
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonAutoDetect(isGetterVisibility = JsonAutoDetect.Visibility.NONE)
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
     * Error code if the call failed (e.g., BOT_NOT_FOUND, INVALID_CREDENTIALS).
     * May be an empty string {@code ""} for certain validation/not-found errors.
     */
    private String error;

    /**
     * Error description explaining why the call failed.
     */
    @JsonProperty("error_description")
    private String errorDescription;

    /**
     * Returns true if the response represents a successful operation.
     *
     * @return true if no error code or error description is present
     */
    @JsonIgnore
    public boolean isSuccess() {
        return !isError();
    }

    /**
     * Returns true if the response represents an error.
     * Bitrix24 may return an empty string {@code ""} in {@code error} alongside {@code error_description},
     * so presence of {@code error} (non-null) or a non-blank {@code error_description} indicates failure.
     *
     * @return true if error information is present
     */
    public boolean isError() {
        return error != null || (errorDescription != null && !errorDescription.isBlank());
    }

    /**
     * Returns the payload if the request was successful, otherwise throws {@link BitrixApiException}.
     *
     * @return the result payload
     * @throws BitrixApiException if the response contains an error
     */
    @JsonIgnore
    public T getResultOrThrow() {
        if (isError()) {
            throw new BitrixApiException(error, errorDescription);
        }
        return result;
    }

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

    /**
     * Creates an error BitrixResponse with the given error code and description.
     *
     * @param error error code
     * @param errorDescription error description
     * @param <T> payload type
     * @return error response
     */
    public static <T> BitrixResponse<T> error(String error, String errorDescription) {
        return BitrixResponse.<T>builder()
                .error(error)
                .errorDescription(errorDescription)
                .build();
    }
}
