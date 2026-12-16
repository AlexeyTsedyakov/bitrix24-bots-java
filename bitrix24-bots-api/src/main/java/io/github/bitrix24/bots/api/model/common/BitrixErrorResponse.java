package io.github.bitrix24.bots.api.model.common;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Standard error response structure returned by Bitrix24 REST API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BitrixErrorResponse {

    /**
     * Error code (e.g., BOT_NOT_FOUND, INVALID_CREDENTIALS, QUERY_LIMIT_EXCEEDED).
     * May be an empty string {@code ""} for certain validation/not-found errors.
     */
    private String error;

    /**
     * Human-readable description of the error.
     */
    @JsonProperty("error_description")
    private String errorDescription;
}
