package io.github.bitrix24.bots.api.model.method.message;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

/**
 * Enumeration of documented {@code statusMessageCode} values for
 * {@code imbot.v2.Chat.InputAction.notify}.
 */
public enum StatusMessageCode {

    /**
     * Action indicator: "Agent is thinking..." ("Агент размышляет...").
     */
    IMBOT_AGENT_ACTION_THINKING,

    /**
     * Action indicator: "Agent is searching..." ("Агент ищет информацию...").
     */
    IMBOT_AGENT_ACTION_SEARCHING,

    /**
     * Action indicator: "Agent is generating a response..." ("Агент готовит ответ...").
     */
    IMBOT_AGENT_ACTION_GENERATING,

    /**
     * Action indicator: "Agent is analyzing the request..." ("Агент анализирует запрос...").
     */
    IMBOT_AGENT_ACTION_ANALYZING,

    /**
     * Action indicator: "Agent is processing data..." ("Агент обрабатывает данные...").
     */
    IMBOT_AGENT_ACTION_PROCESSING,

    /**
     * Action indicator: "Agent is translating text..." ("Агент переводит текст...").
     */
    IMBOT_AGENT_ACTION_TRANSLATING,

    /**
     * Action indicator: "Agent is connecting to a service..." ("Агент подключается к сервису...").
     */
    IMBOT_AGENT_ACTION_CONNECTING,

    /**
     * Action indicator: "Agent is checking data..." ("Агент проверяет данные...").
     */
    IMBOT_AGENT_ACTION_CHECKING,

    /**
     * Action indicator: "Agent is calculating..." ("Агент выполняет расчет...").
     */
    IMBOT_AGENT_ACTION_CALCULATING,

    /**
     * Action indicator: "Agent is reading docs..." ("Агент изучает документы...").
     */
    IMBOT_AGENT_ACTION_READING_DOCS,

    /**
     * Action indicator: "Agent is composing a response..." ("Агент составляет ответ...").
     */
    IMBOT_AGENT_ACTION_COMPOSING;

    /**
     * Safely parses a status message code string into a {@link StatusMessageCode}.
     *
     * @param code status message code string
     * @return matching {@link StatusMessageCode} or {@code null} if blank or unrecognized
     */
    @JsonCreator
    public static StatusMessageCode fromString(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        try {
            return valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
