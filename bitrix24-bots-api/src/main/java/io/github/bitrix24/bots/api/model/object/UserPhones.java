package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Phone numbers block inside a Bitrix24 {@link User} object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserPhones {

    @JsonProperty("personal_mobile")
    private String personalMobile;

    @JsonProperty("work_phone")
    private String workPhone;

    @JsonProperty("inner_phone")
    private String innerPhone;

    @JsonProperty("personal_phone")
    private String personalPhone;
}
