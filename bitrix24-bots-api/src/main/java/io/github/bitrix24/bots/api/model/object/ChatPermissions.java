package io.github.bitrix24.bots.api.model.object;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;

/**
 * Chat management permissions mapped by minimum required {@link ChatRole}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatPermissions {

    private ChatRole manageUsersAdd;
    private ChatRole manageUsersDelete;
    private ChatRole manageUi;
    private ChatRole manageSettings;
    private ChatRole manageMessages;
    private ChatRole manageMessagesAutoDelete;
    private ChatRole manageGuestInvites;
    private ChatRole manageDelete;
    private ChatRole canPost;
}
