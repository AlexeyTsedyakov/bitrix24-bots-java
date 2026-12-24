package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.method.event.EventGetResult;
import io.github.bitrix24.bots.api.model.method.file.FileDownloadResult;
import io.github.bitrix24.bots.api.model.method.file.FileUploadFields;
import io.github.bitrix24.bots.api.model.method.file.FileUploadResult;
import io.github.bitrix24.bots.api.model.method.im.ImEventGetRequest;
import io.github.bitrix24.bots.api.model.method.im.ImFileDownloadRequest;
import io.github.bitrix24.bots.api.model.method.im.ImFileUploadRequest;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Client interface for user-scoped {@code im.v2.*} chat methods (scope {@code im}).
 */
public interface ImApi {

    /**
     * Subscribes the current user to chat event recording via {@code im.v2.Event.subscribe}.
     */
    BitrixResponse<Boolean> subscribeEvents();

    /**
     * Unsubscribes the current user from chat event recording and clears queued events via {@code im.v2.Event.unsubscribe}.
     */
    BitrixResponse<Boolean> unsubscribeEvents();

    /**
     * Retrieves pending user messenger events via {@code im.v2.Event.get}.
     */
    BitrixResponse<EventGetResult> getEvents(ImEventGetRequest request);

    default BitrixResponse<EventGetResult> getEvents() {
        return getEvents(ImEventGetRequest.builder().build());
    }

    default BitrixResponse<EventGetResult> getEvents(Long offset) {
        return getEvents(ImEventGetRequest.ofOffset(offset));
    }

    default BitrixResponse<EventGetResult> getEvents(Long offset, int limit) {
        return getEvents(ImEventGetRequest.builder().offset(offset).limit(limit).build());
    }

    /**
     * Uploads a file to Bitrix24 Disk and sends it to the specified chat dialog via {@code im.v2.File.upload}.
     * Note: {@code im.v2.File.upload} cannot be executed inside a {@code batch} request.
     */
    BitrixResponse<FileUploadResult> uploadFile(ImFileUploadRequest request);

    default BitrixResponse<FileUploadResult> uploadFile(String dialogId, FileUploadFields fields) {
        return uploadFile(ImFileUploadRequest.of(dialogId, fields));
    }

    default BitrixResponse<FileUploadResult> uploadFileBase64(String dialogId, String name, String base64Content) {
        return uploadFile(ImFileUploadRequest.ofBase64(dialogId, name, base64Content, null));
    }

    default BitrixResponse<FileUploadResult> uploadFileBase64(String dialogId, String name, String base64Content, String message) {
        return uploadFile(ImFileUploadRequest.ofBase64(dialogId, name, base64Content, message));
    }

    default BitrixResponse<FileUploadResult> uploadFileBytes(String dialogId, String name, byte[] fileBytes) {
        return uploadFile(ImFileUploadRequest.ofBytes(dialogId, name, fileBytes, null));
    }

    default BitrixResponse<FileUploadResult> uploadFileBytes(String dialogId, String name, byte[] fileBytes, String message) {
        return uploadFile(ImFileUploadRequest.ofBytes(dialogId, name, fileBytes, message));
    }

    default BitrixResponse<FileUploadResult> uploadFilePath(String dialogId, Path path) throws IOException {
        return uploadFile(ImFileUploadRequest.ofPath(dialogId, path, null));
    }

    default BitrixResponse<FileUploadResult> uploadFilePath(String dialogId, Path path, String message) throws IOException {
        return uploadFile(ImFileUploadRequest.ofPath(dialogId, path, message));
    }

    /**
     * Retrieves a one-time authorized download link for a chat file via {@code im.v2.File.download}.
     */
    BitrixResponse<FileDownloadResult> downloadFile(ImFileDownloadRequest request);

    default BitrixResponse<FileDownloadResult> downloadFile(String dialogId, Long fileId) {
        return downloadFile(ImFileDownloadRequest.of(dialogId, fileId));
    }
}
