# Инструкции по проекту bitrix24-bots-java

## Использование MCP-серверов (опционально, если подключены)

1. **Документация Битрикс24 (`b24-dev-mcp`) — если подключен:**
   - Если MCP-сервер `b24-dev-mcp` доступен в текущем окружении, при любых вопросах, написании документации, добавлении или изменении DTO, методов API (`imbot.v2.*`, `im.v2.*`), событий или ошибок Битрикс24 в первую очередь обращайся к его инструментам (`bitrix-search`, `bitrix-method-details`, `bitrix-article-details`, `bitrix-event-details`, `bitrix-app-development-doc-details`).
   - Если `b24-dev-mcp` не подключен, опирайся на существующий код проекта и официальную документацию `apidocs.bitrix24.ru`.

2. **Интеграция с IDE (`jetbrains_air_ide`) — если подключен:**
   - Если MCP-сервер `jetbrains_air_ide` доступен в текущем окружении, используй его инструменты (`execute_tool`) при необходимости для задач IDE (анализ модулей, инспекции, поиск использований и запуск конфигураций).
   - Если `jetbrains_air_ide` не подключен, используй стандартные файловые и терминальные инструменты.

## Стек и архитектурные соглашения проекта

- **Язык и сборка:** Java 17+, Maven Wrapper (`./mvnw test`, `./mvnw clean package`).
- **Сериализация JSON:** Jackson 3 (`tools.jackson.databind.*`) совместно с аннотациями `com.fasterxml.jackson.annotation.*` (`@JsonInclude`, `@JsonIgnoreProperties`, `@JsonAlias`) и Lombok (`@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Jacksonized`).
- **Структура модулей:**
  - `bitrix24-bots-api` — низкоуровневый и типизированный клиент REST API (`BitrixApiClient`), HTTP-клиент (`OkHttpBitrixHttpClient`), модели запросов/ответов и единая модель событий `Event`. Не должен зависеть от `bitrix24-bots-sdk`.
  - `bitrix24-bots-sdk` — высокоуровневый SDK: `BitrixBot`, `BotEventDispatcher`, `PollingBotRunner`, `WebhookHandler`, `EmbeddedWebhookServer`.

## Соглашения по сообщениям коммитов

- **Язык:** английский.
- **Заголовок:** короткий, в повелительном наклонении (`Add`, `Edit`, `Refactor`, `Fix`, `Remove`), без точки в конце; имена методов API, классов и интерфейсов оборачивать в backticks (например: ``Add `imbot.v2.Chat.add` support and `ChatApi` ``).
- **Структура тела:** одно короткое вводное предложение (что сделано) и 2–4 лаконичных пункта списка (`- ...`), по одному на логическую часть изменений (модели/DTO, клиентский API, тесты).
- **Максимальная лаконичность — не добавлять:**
  - пояснения цели/мотивации через `so ...`, `which was missing ...`, `in order to ...`;
  - фразы про соответствие документации (`aligned with the official specification / field order and types`);
  - мелкие детали реализации в скобках и пояснениях (маскировка `botToken` в `toString()`, фабричные методы `of(...)`, списки полей DTO, автоматическая подстановка `botId`/`botToken`);
  - упоминания технических правок в моках и вспомогательных тестовых заглушках.

### Пример сообщения

```text
Add `imbot.v2.Chat.add` support and `ChatApi`

Implement group chat creation from the Bitrix24 Bot Platform v2 API:
- Add typed DTOs (`ChatAddRequest`, `ChatAddFields`, `ChatAddResult`) and enums (`ChatAddType`, `ChatColor`).
- Introduce the `ChatApi` client interface wired into `BitrixApiClient` and `DefaultBitrixApiClient` as the entry point for `imbot.v2.Chat.*`.
- Add model serialization/deserialization and client integration tests.
```
