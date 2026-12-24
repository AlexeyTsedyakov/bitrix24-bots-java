package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.bitrix24.bots.api.json.BitrixObjectOrFalseDeserializer;
import io.github.bitrix24.bots.api.model.common.Gender;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.Instant;
import java.util.List;

/**
 * User details provided in Bitrix24 bot events and {@code imbot.v2} / {@code im.v2} responses.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private Long id;
    private Boolean active;
    private String name;
    private String firstName;
    private String lastName;
    private String workPosition;
    private String color;
    private String avatar;
    private Gender gender;
    private String birthday;
    private Boolean extranet;
    private Boolean bot;
    private Boolean connector;
    private String externalAuthId;
    private String status;
    private Instant idle;
    private Instant lastActivityDate;
    private Instant mobileLastDate;
    private Instant desktopLastDate;
    private Instant absent;
    private List<Long> departments;

    @JsonDeserialize(using = BitrixObjectOrFalseDeserializer.class)
    private UserPhones phones;
    private String type;
    private Boolean internalAccount;
    private Boolean intranetUser;
    private String website;
    private String email;

    @JsonIgnore
    public boolean isIdle() {
        return idle != null;
    }

    @JsonIgnore
    public boolean isAbsent() {
        return absent != null;
    }
}
