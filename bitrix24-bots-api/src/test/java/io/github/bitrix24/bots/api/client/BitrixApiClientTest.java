package io.github.bitrix24.bots.api.client;

import io.github.bitrix24.bots.api.exception.BitrixApiException;
import io.github.bitrix24.bots.api.model.common.BitrixResponse;
import io.github.bitrix24.bots.api.model.common.BooleanResult;
import io.github.bitrix24.bots.api.model.common.SortOrder;
import io.github.bitrix24.bots.api.model.common.batch.BatchResult;
import io.github.bitrix24.bots.api.model.method.bot.*;
import io.github.bitrix24.bots.api.model.method.chat.*;
import io.github.bitrix24.bots.api.model.method.command.*;
import io.github.bitrix24.bots.api.model.method.event.EventGetResult;
import io.github.bitrix24.bots.api.model.method.event.EventType;
import io.github.bitrix24.bots.api.model.method.file.FileDownloadResult;
import io.github.bitrix24.bots.api.model.method.file.FileUploadResult;
import io.github.bitrix24.bots.api.model.method.message.*;
import io.github.bitrix24.bots.api.model.method.message.attach.Attach;
import io.github.bitrix24.bots.api.model.method.message.keyboard.Keyboard;
import io.github.bitrix24.bots.api.model.method.message.keyboard.KeyboardButton;
import io.github.bitrix24.bots.api.model.method.revision.RevisionGetResult;
import io.github.bitrix24.bots.api.model.object.User;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BitrixApiClientTest {

    private MockWebServer server;
    private BitrixApiClient client;

    @BeforeEach
    void setUp() throws IOException {
        server = new MockWebServer();
        server.start();

        BitrixApiConfig config = BitrixApiConfig.builder()
                .baseUrl(server.url("/rest/1/secret_key/").toString())
                .botId(456L)
                .botToken("my_bot_token")
                .build();

        client = BitrixApiClient.create(config);
    }

    @AfterEach
    void tearDown() throws IOException {
        client.close();
        server.shutdown();
    }

    @Test
    @DisplayName("Should register bot via imbot.v2.Bot.register")
    void testBotRegister() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "bot": {
                            "id": 456,
                            "code": "support_bot",
                            "type": "bot",
                            "isHidden": false,
                            "eventMode": "fetch"
                        },
                        "users": [
                            {"id": 456, "name": "Support Bot", "active": true}
                        ]
                    },
                    "time": {
                        "start": 1728626400.123,
                        "finish": 1728626400.234,
                        "duration": 0.111
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BotRegisterFields fields = BotRegisterFields.builder()
                .code("support_bot")
                .properties(BotProperties.builder().name("Support Bot").workPosition("Assistant").build())
                .eventMode(BotEventMode.FETCH)
                .build();

        BitrixResponse<BotRegisterResult> response = client.bot().register(fields);

        assertThat(response.isSuccess()).isTrue();
        BotRegisterResult result = response.getResultOrThrow();
        assertThat(result.getBot().getId()).isEqualTo(456L);
        assertThat(result.getBot().getCode()).isEqualTo("support_bot");
        assertThat(result.getUsers()).hasSize(1);
        assertThat(result.getUsers().get(0).getName()).isEqualTo("Support Bot");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Bot.register");
        String body = req.getBody().readUtf8();
        assertThat(body).contains("\"code\":\"support_bot\"");
        assertThat(body).contains("\"botToken\":\"my_bot_token\""); // auto-enriched from config
    }

    @Test
    @DisplayName("Should update bot via imbot.v2.Bot.update")
    void testBotUpdate() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "bot": {"id": 456, "code": "support_bot", "isHidden": true},
                        "users": []
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BotUpdateResult> response = client.bot().update(456L, BotUpdateFields.builder().isHidden(true).build());

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getBot().getIsHidden()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Bot.update");
        assertThat(req.getBody().readUtf8()).contains("\"botId\":456");
    }

    @Test
    @DisplayName("Should get bot by code or ID via imbot.v2.Bot.get")
    void testBotGet() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "bot": {"id": 456, "code": "support_bot"},
                        "users": []
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BotGetResult> response = client.bot().get("support_bot");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getBot().getCode()).isEqualTo("support_bot");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Bot.get");
        assertThat(req.getBody().readUtf8()).contains("\"code\":\"support_bot\"");
    }

    @Test
    @DisplayName("Should list bots via imbot.v2.Bot.list")
    void testBotList() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "bots": [{"id": 456, "code": "support_bot"}],
                        "users": [],
                        "hasNextPage": false
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BotListResult> response = client.bot().list();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getBots()).hasSize(1);
        assertThat(response.getResultOrThrow().getHasNextPage()).isFalse();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Bot.list");
    }

    @Test
    @DisplayName("Should unregister bot via imbot.v2.Bot.unregister")
    void testBotUnregister() throws InterruptedException {
        String jsonResponse = "{\"result\": {\"result\": true}}";
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.bot().unregister(456L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Bot.unregister");
        assertThat(req.getBody().readUtf8()).contains("\"botId\":456");
    }

    @Test
    @DisplayName("Should create group chat via imbot.v2.Chat.add")
    void testChatAdd() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "chat": {
                            "id": 5,
                            "dialogId": "chat5",
                            "name": "Support Chat",
                            "type": "chat",
                            "owner": 456,
                            "color": "#4ba984",
                            "role": "owner",
                            "userCounter": 3
                        },
                        "users": [
                            {"id": 456, "name": "Support Bot", "bot": true}
                        ]
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        ChatAddFields fields = ChatAddFields.builder()
                .title("Support Chat")
                .color(ChatColor.MINT)
                .userIds(List.of(1L, 2L))
                .build();

        BitrixResponse<ChatAddResult> response = client.chat().add(fields);

        assertThat(response.isSuccess()).isTrue();
        ChatAddResult result = response.getResultOrThrow();
        assertThat(result.getChat().getId()).isEqualTo(5L);
        assertThat(result.getChat().getDialogId()).isEqualTo("chat5");
        assertThat(result.getChat().getName()).isEqualTo("Support Chat");
        assertThat(result.getUsers()).hasSize(1);
        assertThat(result.getUsers().get(0).getId()).isEqualTo(456L);

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.add");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"title\":\"Support Chat\"")
                .contains("\"color\":\"mint\"")
                .contains("\"userIds\":[1,2]");
    }

    @Test
    @DisplayName("Should get chat info via imbot.v2.Chat.get")
    void testChatGet() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "chat": {
                            "id": 5,
                            "dialogId": "chat5",
                            "name": "Support Chat",
                            "type": "chat",
                            "owner": 456,
                            "role": "owner",
                            "messageCount": 15,
                            "userCounter": 3
                        },
                        "users": [
                            {"id": 456, "name": "Support Bot", "bot": true}
                        ]
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<ChatGetResult> response = client.chat().get("chat5");

        assertThat(response.isSuccess()).isTrue();
        ChatGetResult result = response.getResultOrThrow();
        assertThat(result.getChat().getId()).isEqualTo(5L);
        assertThat(result.getChat().getDialogId()).isEqualTo("chat5");
        assertThat(result.getChat().getName()).isEqualTo("Support Chat");
        assertThat(result.getChat().getMessageCount()).isEqualTo(15);
        assertThat(result.getUsers()).hasSize(1);
        assertThat(result.getUsers().get(0).getId()).isEqualTo(456L);

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.get");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"");
    }

    @Test
    @DisplayName("Should update chat properties via imbot.v2.Chat.update")
    void testChatUpdate() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));

        ChatUpdateFields fields = ChatUpdateFields.builder()
                .title("New Title")
                .color(ChatColor.AZURE)
                .build();

        BitrixResponse<BooleanResult> response = client.chat().update("chat5", fields);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.update");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"title\":\"New Title\"")
                .contains("\"color\":\"azure\"");
    }

    @Test
    @DisplayName("Should transfer chat ownership via imbot.v2.Chat.setOwner")
    void testChatSetOwner() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().setOwner("chat5", 1L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.setOwner");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userId\":1");
    }

    @Test
    @DisplayName("Should leave chat via imbot.v2.Chat.leave")
    void testChatLeave() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().leave("chat5");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.leave");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"");
    }

    @Test
    @DisplayName("Should add users to chat via imbot.v2.Chat.User.add")
    void testChatUserAdd() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().addUsers("chat5", List.of(1L, 2L, 3L));

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.User.add");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userIds\":[1,2,3]");
    }

    @Test
    @DisplayName("Should list chat participants via imbot.v2.Chat.User.list")
    void testChatUserList() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": [
                        {
                            "id": 1,
                            "active": true,
                            "name": "John Smith",
                            "firstName": "John",
                            "lastName": "Smith",
                            "workPosition": "Developer",
                            "color": "#ab7761",
                            "avatar": "",
                            "gender": "M",
                            "birthday": "15-03",
                            "extranet": false,
                            "bot": false,
                            "connector": false,
                            "externalAuthId": "default",
                            "status": "online",
                            "idle": false,
                            "lastActivityDate": "2025-01-15T14:25:00+03:00",
                            "mobileLastDate": false,
                            "desktopLastDate": "2025-01-15T14:25:00+03:00",
                            "absent": false,
                            "departments": [7],
                            "phones": false,
                            "type": "user",
                            "website": "",
                            "email": ""
                        },
                        {
                            "id": 2,
                            "active": true,
                            "name": "Anna Davis",
                            "firstName": "Anna",
                            "lastName": "Davis",
                            "workPosition": "Manager",
                            "color": "#5b7e91",
                            "avatar": "",
                            "gender": "F",
                            "birthday": "22-08",
                            "extranet": false,
                            "bot": false,
                            "connector": false,
                            "externalAuthId": "default",
                            "status": "online",
                            "idle": false,
                            "lastActivityDate": "2025-01-15T14:20:00+03:00",
                            "mobileLastDate": false,
                            "desktopLastDate": "2025-01-15T14:20:00+03:00",
                            "absent": false,
                            "departments": [12],
                            "phones": false,
                            "type": "user",
                            "website": "",
                            "email": ""
                        }
                    ],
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<List<User>> response = client.chat().listUsers("chat5", ChatUserListOrder.byId(SortOrder.ASC), 50);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        List<User> users = response.getResultOrThrow();
        assertThat(users).hasSize(2);
        assertThat(users.get(0).getId()).isEqualTo(1L);
        assertThat(users.get(0).getName()).isEqualTo("John Smith");
        assertThat(users.get(0).getMobileLastDate()).isNull();
        assertThat(users.get(0).getDepartments()).containsExactly(7L);
        assertThat(users.get(1).getId()).isEqualTo(2L);
        assertThat(users.get(1).getName()).isEqualTo("Anna Davis");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.User.list");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"order\":{\"id\":\"ASC\"}")
                .contains("\"limit\":50");
    }

    @Test
    @DisplayName("Should remove a user from chat via imbot.v2.Chat.User.delete")
    void testChatUserDelete() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "result": true
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().deleteUser("chat5", 1L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();
        assertThat(response.getTime()).isNotNull();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.User.delete");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userId\":1");
    }

    @Test
    @DisplayName("Should add chat managers via imbot.v2.Chat.Manager.add")
    void testChatManagerAdd() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "result": true
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().addManagers("chat5", 4L, 5L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();
        assertThat(response.getTime()).isNotNull();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Manager.add");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userIds\":[4,5]");
    }

    @Test
    @DisplayName("Should remove chat managers via imbot.v2.Chat.Manager.delete")
    void testChatManagerDelete() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "result": true
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().deleteManagers("chat5", 4L, 5L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();
        assertThat(response.getTime()).isNotNull();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Manager.delete");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userIds\":[4,5]");
    }

    @Test
    @DisplayName("Should send input action notification via imbot.v2.Chat.InputAction.notify")
    void testChatInputActionNotify() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> typingResp = client.chat().sendTyping("chat5", 15);
        assertThat(typingResp.isSuccess()).isTrue();
        assertThat(typingResp.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.InputAction.notify");
        assertThat(req.getBody().readUtf8()).contains("\"duration\":15");
    }

    @Test
    @DisplayName("Should enable or disable chat text field via imbot.v2.Chat.TextField.enabled")
    void testChatTextFieldEnabled() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "result": true
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.chat().setTextFieldEnabled("chat5", false);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();
        assertThat(response.getTime()).isNotNull();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.TextField.enabled");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"enabled\":false");
    }

    @Test
    @DisplayName("Should send message with keyboard and attach via imbot.v2.Chat.Message.send")
    void testMessageSend() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "id": 789,
                        "uuidMap": {},
                        "failureMap": {}
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        Keyboard keyboard = Keyboard.of(
                KeyboardButton.link("Website", "https://example.com"),
                KeyboardButton.put("Help", "/help")
        );
        Attach attach = Attach.builder().colorToken(ColorToken.PRIMARY).build().addMessage("Attached card");

        SendMessageRequest request = SendMessageRequest.builder()
                .dialogId("chat5")
                .fields(SendMessageFields.builder()
                        .message("Hello world!")
                        .keyboard(keyboard)
                        .attach(attach)
                        .replyId(100L)
                        .build())
                .build();

        BitrixResponse<SendMessageResult> response = client.message().send(request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getId()).isEqualTo(789L);

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.send");
        String body = req.getBody().readUtf8();
        assertThat(body).contains("\"dialogId\":\"chat5\"");
        assertThat(body).contains("\"BOT_ID\":456");
        assertThat(body).contains("\"BUTTONS\":[");
        assertThat(body).contains("\"TEXT\":\"Website\"");
        assertThat(body).contains("\"COLOR_TOKEN\":\"primary\"");
    }

    @Test
    @DisplayName("Should update, delete and read messages via imbot.v2.Chat.Message.*")
    void testMessageUpdateDeleteRead() throws InterruptedException {
        // 1. update
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));
        BitrixResponse<BooleanResult> updateResp = client.message().update(789L, "Updated message");
        assertThat(updateResp.isSuccess()).isTrue();
        assertThat(updateResp.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req1 = server.takeRequest();
        assertThat(req1.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.update");
        assertThat(req1.getBody().readUtf8()).contains("\"messageId\":789");

        // 2. delete
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));
        BitrixResponse<BooleanResult> delResp = client.message().delete(789L);
        assertThat(delResp.isSuccess()).isTrue();
        assertThat(delResp.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req2 = server.takeRequest();
        assertThat(req2.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.delete");

        // 3. read
        server.enqueue(new MockResponse().setBody("""
                {
                    "result": {
                        "chatId": 5,
                        "lastId": 789,
                        "counter": 0,
                        "viewedMessages": [785, 786, 789]
                    }
                }
                """).setHeader("Content-Type", "application/json"));
        BitrixResponse<ReadMessageResult> readResp = client.message().read("chat5", 789L);
        assertThat(readResp.isSuccess()).isTrue();
        assertThat(readResp.getResultOrThrow().getChatId()).isEqualTo(5L);
        assertThat(readResp.getResultOrThrow().getViewedMessages()).containsExactly(785L, 786L, 789L);

        RecordedRequest req3 = server.takeRequest();
        assertThat(req3.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.read");
    }

    @Test
    @DisplayName("Should get message by ID via imbot.v2.Chat.Message.get")
    void testMessageGet() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "message": {
                            "id": 789,
                            "chatId": 5,
                            "authorId": 1,
                            "date": "2026-03-19T14:30:00+03:00",
                            "text": "Привет! Как дела?",
                            "isSystem": false,
                            "uuid": null,
                            "forward": null,
                            "params": [],
                            "viewedByOthers": true
                        },
                        "user": {
                            "id": 1,
                            "active": true,
                            "name": "John Smith",
                            "bot": false,
                            "type": "user"
                        }
                    },
                    "time": {
                        "start": 1773919860.123,
                        "finish": 1773919860.234,
                        "duration": 0.111,
                        "processing": 0.045,
                        "date_start": "2026-03-19T14:31:00+03:00",
                        "date_finish": "2026-03-19T14:31:00+03:00"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<GetMessageResult> response = client.message().get(789L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        GetMessageResult result = response.getResultOrThrow();
        assertThat(result.getMessage().getId()).isEqualTo(789L);
        assertThat(result.getMessage().getChatId()).isEqualTo(5L);
        assertThat(result.getMessage().getText()).isEqualTo("Привет! Как дела?");
        assertThat(result.getMessage().getViewedByOthers()).isTrue();
        assertThat(result.getUser().getId()).isEqualTo(1L);
        assertThat(result.getUser().getName()).isEqualTo("John Smith");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.get");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"messageId\":789");
    }

    @Test
    @DisplayName("Should get message context via imbot.v2.Chat.Message.getContext")
    void testMessageGetContext() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "messages": [
                            {
                                "id": 785,
                                "chatId": 5,
                                "authorId": 1,
                                "date": "2026-03-19T14:25:00+03:00",
                                "text": "Добрый день!",
                                "isSystem": false,
                                "uuid": null,
                                "forward": null,
                                "params": [],
                                "viewedByOthers": true
                            },
                            {
                                "id": 789,
                                "chatId": 5,
                                "authorId": 2,
                                "date": "2026-03-19T14:30:00+03:00",
                                "text": "Привет! Как дела?",
                                "isSystem": false,
                                "uuid": null,
                                "forward": null,
                                "params": [],
                                "viewedByOthers": true
                            }
                        ],
                        "users": [
                            {
                                "id": 1,
                                "active": true,
                                "name": "John Smith",
                                "bot": false,
                                "type": "user"
                            },
                            {
                                "id": 2,
                                "active": true,
                                "name": "Anna Davis",
                                "bot": false,
                                "type": "user"
                            }
                        ],
                        "hasPrevPage": false,
                        "hasNextPage": false
                    },
                    "time": {
                        "start": 1773919860.123,
                        "finish": 1773919860.234,
                        "duration": 0.111,
                        "processing": 0.045,
                        "date_start": "2026-03-19T14:31:00+03:00",
                        "date_finish": "2026-03-19T14:31:00+03:00"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<GetMessageContextResult> response = client.message().getContext(789L, 20);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        GetMessageContextResult result = response.getResultOrThrow();
        assertThat(result.getMessages()).hasSize(2);
        assertThat(result.getMessages().get(0).getId()).isEqualTo(785L);
        assertThat(result.getMessages().get(1).getId()).isEqualTo(789L);
        assertThat(result.getUsers()).hasSize(2);
        assertThat(result.getUsers().get(0).getId()).isEqualTo(1L);
        assertThat(result.getUsers().get(1).getId()).isEqualTo(2L);
        assertThat(result.getHasPrevPage()).isFalse();
        assertThat(result.getHasNextPage()).isFalse();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.getContext");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"range\":20");
    }

    @Test
    @DisplayName("Should add reaction to message via imbot.v2.Chat.Message.Reaction.add")
    void testMessageReactionAdd() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "result": true
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.message().addReaction(789L, Reaction.LIKE);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();
        assertThat(response.getTime()).isNotNull();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.Reaction.add");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"reaction\":\"like\"");
    }

    @Test
    @DisplayName("Should remove reaction from message via imbot.v2.Chat.Message.Reaction.delete")
    void testMessageReactionDelete() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "result": true
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<BooleanResult> response = client.message().deleteReaction(789L, Reaction.LIKE);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getResultOrThrow().getResult()).isTrue();
        assertThat(response.getTime()).isNotNull();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Chat.Message.Reaction.delete");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"messageId\":789")
                .contains("\"reaction\":\"like\"");
    }

    @Test
    @DisplayName("Should register, unregister and answer commands via imbot.v2.Command.*")
    void testCommandMethods() throws InterruptedException {
        // 1. register
        server.enqueue(new MockResponse().setBody("""
                {
                    "result": {
                        "command": {
                            "id": 42,
                            "botId": 456,
                            "command": "/help",
                            "common": false,
                            "hidden": false
                        }
                    }
                }
                """).setHeader("Content-Type", "application/json"));

        BitrixResponse<CommandRegisterResult> regResp = client.command().register("help", "Help Command");
        assertThat(regResp.isSuccess()).isTrue();
        assertThat(regResp.getResultOrThrow().getCommand().getId()).isEqualTo("42");

        RecordedRequest req1 = server.takeRequest();
        assertThat(req1.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Command.register");

        // 2. answer
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));
        BitrixResponse<BooleanResult> ansResp = client.command().answer(42L, 789L, "chat5", "Command response text");
        assertThat(ansResp.isSuccess()).isTrue();
        assertThat(ansResp.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req2 = server.takeRequest();
        assertThat(req2.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Command.answer");

        // 3. unregister
        server.enqueue(new MockResponse().setBody("{\"result\": {\"result\": true}}").setHeader("Content-Type", "application/json"));
        BitrixResponse<BooleanResult> unregResp = client.command().unregister(42L);
        assertThat(unregResp.isSuccess()).isTrue();
        assertThat(unregResp.getResultOrThrow().getResult()).isTrue();

        RecordedRequest req3 = server.takeRequest();
        assertThat(req3.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Command.unregister");
        assertThat(req3.getBody().readUtf8()).contains("\"commandId\":42");
    }

    @Test
    @DisplayName("Should update command preserving null translation deletion via imbot.v2.Command.update")
    void testCommandUpdate() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "command": {
                            "id": 42,
                            "botId": 456,
                            "command": "/help",
                            "common": false,
                            "hidden": false,
                            "extranetSupport": false
                        }
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        Map<String, String> title = new LinkedHashMap<>();
        title.put("ru", "Помощь");
        title.put("en", null);
        CommandUpdateFields fields = CommandUpdateFields.builder()
                .title(title)
                .build();

        BitrixResponse<CommandUpdateResult> response = client.command().update(42L, fields);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        CommandUpdateResult result = response.getResultOrThrow();
        assertThat(result.getCommand().getId()).isEqualTo("42");
        assertThat(result.getCommand().getBotId()).isEqualTo(456L);
        assertThat(result.getCommand().getCommand()).isEqualTo("/help");
        assertThat(result.getCommand().getExtranetSupport()).isFalse();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Command.update");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"")
                .contains("\"commandId\":42")
                .contains("\"ru\":\"Помощь\"")
                .contains("\"en\":null");
    }

    @Test
    @DisplayName("Should list bot commands via imbot.v2.Command.list")
    void testCommandList() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "commands": [
                            {
                                "id": 42,
                                "botId": 456,
                                "command": "/help",
                                "title": "Показать помощь",
                                "params": "текст запроса",
                                "common": false,
                                "hidden": false,
                                "extranetSupport": false,
                                "category": "My Bot",
                                "context": ""
                            }
                        ]
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<CommandListResult> response = client.command().list();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        CommandListResult result = response.getResultOrThrow();
        assertThat(result.getCommands()).hasSize(1);
        var command = result.getCommands().get(0);
        assertThat(command.getId()).isEqualTo("42");
        assertThat(command.getBotId()).isEqualTo(456L);
        assertThat(command.getCommand()).isEqualTo("/help");
        assertThat(command.getTitle()).isEqualTo("Показать помощь");
        assertThat(command.getParams()).isEqualTo("текст запроса");
        assertThat(command.getCategory()).isEqualTo("My Bot");
        assertThat(command.getContext()).isEmpty();
        assertThat(command.getCommon()).isFalse();
        assertThat(command.getHidden()).isFalse();
        assertThat(command.getExtranetSupport()).isFalse();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Command.list");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"my_bot_token\"");
    }

    @Test
    @DisplayName("Should poll event queue via imbot.v2.Event.get")
    void testEventGet() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "events": [
                            {
                                "eventId": 1001,
                                "type": "ONIMBOTV2MESSAGEADD",
                                "date": "2025-01-15T10:30:00+03:00",
                                "data": {"message": {"text": "hello"}}
                            }
                        ],
                        "nextOffset": 1002,
                        "hasMore": false
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<EventGetResult> response = client.event().get(1000L, 50, true);

        assertThat(response.isSuccess()).isTrue();
        EventGetResult result = response.getResultOrThrow();
        assertThat(result.getEvents()).hasSize(1);
        assertThat(result.getEvents().get(0).getEventId()).isEqualTo(1001L);
        assertThat(result.getEvents().get(0).getType()).isEqualTo(EventType.ONIMBOTV2MESSAGEADD);
        assertThat(result.getEvents().get(0).getMessageText()).isEqualTo("hello");
        assertThat(result.getNextOffset()).isEqualTo(1002L);
        assertThat(result.getHasMore()).isFalse();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Event.get");
        assertThat(req.getBody().readUtf8()).contains("\"offset\":1000");
    }

    @Test
    @DisplayName("Should execute generic method via callMethod and batch requests")
    void testGenericAndBatch() throws InterruptedException {
        // 1. callMethod
        server.enqueue(new MockResponse().setBody("""
                {
                    "result": {
                        "ID": "1",
                        "NAME": "John",
                        "LAST_NAME": "Doe"
                    }
                }
                """).setHeader("Content-Type", "application/json"));

        BitrixResponse<Map> userResp = client.callMethod("user.current", null, Map.class);
        assertThat(userResp.isSuccess()).isTrue();
        assertThat(userResp.getResultOrThrow().get("NAME")).isEqualTo("John");

        RecordedRequest req1 = server.takeRequest();
        assertThat(req1.getPath()).isEqualTo("/rest/1/secret_key/user.current");

        // 2. batch
        server.enqueue(new MockResponse().setBody("""
                {
                    "result": {
                        "result": {
                            "get_user": {"ID": "1", "NAME": "John"}
                        },
                        "result_error": {},
                        "result_total": {"get_user": 1},
                        "result_next": {},
                        "result_time": {}
                    }
                }
                """).setHeader("Content-Type", "application/json"));

        BitrixResponse<BatchResult> batchResp = client.batch(Map.of("get_user", "user.current"));
        assertThat(batchResp.isSuccess()).isTrue();
        BatchResult batchResult = batchResp.getResultOrThrow();
        assertThat(batchResult.getResult()).containsKey("get_user");
        assertThat(batchResult.getResultTotal()).containsEntry("get_user", 1);

        RecordedRequest req2 = server.takeRequest();
        assertThat(req2.getPath()).isEqualTo("/rest/1/secret_key/batch");
    }

    @Test
    @DisplayName("Should parse Bitrix error and throw BitrixApiException on getResultOrThrow()")
    void testApiErrorResponse() {
        String errorJson = """
                {
                    "error": "EMPTY_MESSAGE",
                    "error_description": "Message is empty"
                }
                """;
        server.enqueue(new MockResponse().setResponseCode(400).setBody(errorJson).setHeader("Content-Type", "application/json"));

        BitrixResponse<SendMessageResult> response = client.message().send("chat1", "");

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.isError()).isTrue();
        assertThat(response.getError()).isEqualTo("EMPTY_MESSAGE");
        assertThat(response.getErrorDescription()).isEqualTo("Message is empty");

        assertThatThrownBy(response::getResultOrThrow)
                .isInstanceOf(BitrixApiException.class)
                .hasMessageContaining("EMPTY_MESSAGE")
                .hasMessageContaining("Message is empty");
    }

    @Test
    @DisplayName("Should send OAuth Bearer authorization header when oauthToken is configured")
    void testOAuthAuthorizationHeader() throws InterruptedException {
        BitrixApiConfig oauthConfig = BitrixApiConfig.builder()
                .baseUrl(server.url("/rest/").toString())
                .oauthToken("test_access_token_xyz")
                .build();

        try (BitrixApiClient oauthClient = BitrixApiClient.create(oauthConfig)) {
            server.enqueue(new MockResponse().setBody("{\"result\": true}").setHeader("Content-Type", "application/json"));
            BitrixResponse<Boolean> directBoolResp = oauthClient.callMethod("user.current", null, Boolean.class);
            assertThat(directBoolResp.getResultOrThrow()).isTrue();

            RecordedRequest request = server.takeRequest();
            assertThat(request.getHeader("Authorization")).isEqualTo("Bearer test_access_token_xyz");
        }
    }

    @Test
    @DisplayName("Should upload and download chat files via imbot.v2.File.*")
    void testFileUploadAndDownload() throws InterruptedException {
        // 1. imbot.v2.File.upload
        String uploadJson = """
                {
                    "result": {
                        "file": {
                            "id": 138,
                            "chatId": 5,
                            "name": "report.pdf",
                            "extension": "pdf",
                            "size": 12
                        },
                        "messageId": 123,
                        "chatId": 5,
                        "dialogId": "chat5"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(uploadJson).setHeader("Content-Type", "application/json"));

        byte[] contentBytes = "Hello World!".getBytes(StandardCharsets.UTF_8);
        BitrixResponse<FileUploadResult> uploadResp = client.file()
                .uploadBytes("chat5", "report.pdf", contentBytes, "Here is the report");

        assertThat(uploadResp.isSuccess()).isTrue();
        FileUploadResult uploadResult = uploadResp.getResultOrThrow();
        assertThat(uploadResult.getMessageId()).isEqualTo(123L);
        assertThat(uploadResult.getChatId()).isEqualTo(5L);
        assertThat(uploadResult.getDialogId()).isEqualTo("chat5");
        assertThat(uploadResult.getFile()).isNotNull();
        assertThat(uploadResult.getFile().getId()).isEqualTo(138L);
        assertThat(uploadResult.getFile().getName()).isEqualTo("report.pdf");
        assertThat(uploadResult.getFile().getExtension()).isEqualTo("pdf");
        assertThat(uploadResult.getFile().getSize()).isEqualTo(12L);

        RecordedRequest uploadReq = server.takeRequest();
        assertThat(uploadReq.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.File.upload");
        String uploadBody = uploadReq.getBody().readUtf8();
        assertThat(uploadBody).contains("\"botId\":456");
        assertThat(uploadBody).contains("\"botToken\":\"my_bot_token\"");
        assertThat(uploadBody).contains("\"dialogId\":\"chat5\"");
        assertThat(uploadBody).contains("\"name\":\"report.pdf\"");
        assertThat(uploadBody).contains("\"content\":\"SGVsbG8gV29ybGQh\"");
        assertThat(uploadBody).contains("\"message\":\"Here is the report\"");

        // 2. imbot.v2.File.download
        String downloadJson = """
                {
                    "result": {
                        "downloadUrl": "https://test.bitrix24.ru/rest/download.json?token=imbot%7C123"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(downloadJson).setHeader("Content-Type", "application/json"));

        BitrixResponse<FileDownloadResult> downloadResp = client.file().download(138L);
        assertThat(downloadResp.isSuccess()).isTrue();
        assertThat(downloadResp.getResultOrThrow().getDownloadUrl())
                .isEqualTo("https://test.bitrix24.ru/rest/download.json?token=imbot%7C123");

        RecordedRequest downloadReq = server.takeRequest();
        assertThat(downloadReq.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.File.download");
        String downloadBody = downloadReq.getBody().readUtf8();
        assertThat(downloadBody).contains("\"botId\":456");
        assertThat(downloadBody).contains("\"botToken\":\"my_bot_token\"");
        assertThat(downloadBody).contains("\"fileId\":138");
    }

    @Test
    @DisplayName("Should get API revisions without injecting botId or botToken via imbot.v2.Revision.get")
    void testRevisionGet() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "rest": 35,
                        "web": 131,
                        "mobile": 34,
                        "desktop": 6
                    },
                    "time": {
                        "start": 1728626400.123,
                        "finish": 1728626400.234,
                        "duration": 0.111,
                        "processing": 0.045,
                        "date_start": "2024-10-11T09:00:00+03:00",
                        "date_finish": "2024-10-11T09:00:00+03:00"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<RevisionGetResult> response = client.revision().get();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        RevisionGetResult result = response.getResultOrThrow();
        assertThat(result.getRest()).isEqualTo(35);
        assertThat(result.getWeb()).isEqualTo(131);
        assertThat(result.getMobile()).isEqualTo(34);
        assertThat(result.getDesktop()).isEqualTo(6);

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/imbot.v2.Revision.get");
        assertThat(req.getBody().readUtf8()).isEqualTo("{}");
    }

    @Test
    @DisplayName("Should subscribe to user chat events without injecting botId or botToken via im.v2.Event.subscribe")
    void testImEventSubscribe() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": true,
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<Boolean> response = client.im().subscribeEvents();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        assertThat(response.getResultOrThrow()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/im.v2.Event.subscribe");
        assertThat(req.getBody().readUtf8()).isEqualTo("{}");
    }

    @Test
    @DisplayName("Should unsubscribe from user chat events without injecting botId or botToken via im.v2.Event.unsubscribe")
    void testImEventUnsubscribe() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": true,
                    "time": {
                        "start": 1728630000.123,
                        "finish": 1728630000.234,
                        "duration": 0.111,
                        "processing": 0.045,
                        "date_start": "2024-10-11T10:00:00+03:00",
                        "date_finish": "2024-10-11T10:00:00+03:00"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<Boolean> response = client.im().unsubscribeEvents();

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        assertThat(response.getResultOrThrow()).isTrue();

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/im.v2.Event.unsubscribe");
        assertThat(req.getBody().readUtf8()).isEqualTo("{}");
    }

    @Test
    @DisplayName("Should poll user messenger events without injecting botId or botToken via im.v2.Event.get")
    void testImEventGet() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "events": [
                            {
                                "eventId": 2001,
                                "type": "ONIMV2MESSAGEADD",
                                "date": "2024-10-11T09:58:12+03:00",
                                "data": {
                                    "message": {
                                        "id": 189,
                                        "chatId": 19,
                                        "authorId": 129,
                                        "date": "2024-10-11T09:58:12+03:00",
                                        "text": "Добрый день! Когда будет готов отчет?",
                                        "isSystem": false,
                                        "params": []
                                    },
                                    "chat": {
                                        "id": 19,
                                        "dialogId": "129",
                                        "type": "private",
                                        "name": ""
                                    },
                                    "user": {
                                        "id": 129,
                                        "name": "Мария Иванова",
                                        "bot": false
                                    },
                                    "language": "ru",
                                    "additionalMessages": []
                                }
                            }
                        ],
                        "nextOffset": 2002,
                        "hasMore": false
                    },
                    "time": {
                        "start": 1728630000.123,
                        "finish": 1728630000.234,
                        "duration": 0.111,
                        "processing": 0.045,
                        "date_start": "2024-10-11T10:00:00+03:00",
                        "date_finish": "2024-10-11T10:00:00+03:00"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<EventGetResult> response = client.im().getEvents(2000L, 50);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        EventGetResult result = response.getResultOrThrow();
        assertThat(result.getNextOffset()).isEqualTo(2002L);
        assertThat(result.getHasMore()).isFalse();
        assertThat(result.getEvents()).hasSize(1);
        var event = result.getEvents().get(0);
        assertThat(event.getEventId()).isEqualTo(2001L);
        assertThat(event.getType()).isEqualTo(EventType.ONIMV2MESSAGEADD);
        assertThat(event.getMessageText()).isEqualTo("Добрый день! Когда будет готов отчет?");
        assertThat(event.getDialogId()).isEqualTo("129");
        assertThat(event.getUserName()).isEqualTo("Мария Иванова");
        assertThat(event.getData().getLanguage()).isEqualTo("ru");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/im.v2.Event.get");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"offset\":2000")
                .contains("\"limit\":50")
                .doesNotContain("botId")
                .doesNotContain("botToken");
    }

    @Test
    @DisplayName("Should upload chat file without injecting botId or botToken via im.v2.File.upload")
    void testImFileUpload() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "file": {
                            "id": 9817,
                            "chatId": 4415,
                            "date": "2026-08-11T15:28:50+03:00",
                            "type": "file",
                            "name": "report.txt",
                            "extension": "txt",
                            "size": 12,
                            "image": false,
                            "authorId": 1,
                            "authorName": "Иван Иванов",
                            "isTranscribable": false,
                            "isVideoNote": false,
                            "isVoiceNote": false,
                            "status": "done",
                            "progress": 100,
                            "urlPreview": "https://test.bitrix24.ru/preview/9817",
                            "urlShow": "https://test.bitrix24.ru/show/9817",
                            "urlDownload": "https://test.bitrix24.ru/download/9817",
                            "viewerAttrs": {
                                "viewer": null,
                                "viewerType": "cloud-document"
                            },
                            "mediaUrl": {
                                "preview": {
                                    "250": "https://test.bitrix24.ru/preview/250"
                                }
                            }
                        },
                        "messageId": 38655,
                        "chatId": 4415,
                        "dialogId": "chat4415"
                    },
                    "time": {
                        "start": 1786451330,
                        "finish": 1786451330.233862,
                        "duration": 0.23386192321777344,
                        "processing": 0,
                        "date_start": "2026-08-11T15:28:50+03:00",
                        "date_finish": "2026-08-11T15:28:50+03:00"
                    }
                }
                """;
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<FileUploadResult> response = client.im()
                .uploadFileBytes("chat5", "report.txt", "Hello World!".getBytes(StandardCharsets.UTF_8), "Here is the report");

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        FileUploadResult result = response.getResultOrThrow();
        assertThat(result.getMessageId()).isEqualTo(38655L);
        assertThat(result.getChatId()).isEqualTo(4415L);
        assertThat(result.getDialogId()).isEqualTo("chat4415");
        assertThat(result.getFile()).isNotNull();
        assertThat(result.getFile().getId()).isEqualTo(9817L);
        assertThat(result.getFile().getName()).isEqualTo("report.txt");
        assertThat(result.getFile().getExtension()).isEqualTo("txt");
        assertThat(result.getFile().getSize()).isEqualTo(12L);
        assertThat(result.getFile().getAuthorId()).isEqualTo(1L);
        assertThat(result.getFile().getAuthorName()).isEqualTo("Иван Иванов");
        assertThat(result.getFile().getIsTranscribable()).isFalse();
        assertThat(result.getFile().getIsVideoNote()).isFalse();
        assertThat(result.getFile().getIsVoiceNote()).isFalse();
        assertThat(result.getFile().getStatus()).isEqualTo("done");
        assertThat(result.getFile().getProgress()).isEqualTo(100);
        assertThat(result.getFile().getUrlPreview()).isEqualTo("https://test.bitrix24.ru/preview/9817");
        assertThat(result.getFile().getUrlShow()).isEqualTo("https://test.bitrix24.ru/show/9817");
        assertThat(result.getFile().getUrlDownload()).isEqualTo("https://test.bitrix24.ru/download/9817");
        assertThat(result.getFile().getViewerAttrs().get("viewerType").asString()).isEqualTo("cloud-document");
        assertThat(result.getFile().getMediaUrl().get("preview").get("250").asString())
                .isEqualTo("https://test.bitrix24.ru/preview/250");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/im.v2.File.upload");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"name\":\"report.txt\"")
                .contains("\"content\":\"SGVsbG8gV29ybGQh\"")
                .contains("\"message\":\"Here is the report\"")
                .doesNotContain("botId")
                .doesNotContain("botToken");
    }

    @Test
    @DisplayName("Should get file download link without injecting botId or botToken via im.v2.File.download")
    void testImFileDownload() throws InterruptedException {
        String jsonResponse = """
                {
                    "result": {
                        "downloadUrl": "https://test.bitrix24.ru/rest/download.json?token=im%7CaW123"
                    },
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
        server.enqueue(new MockResponse().setBody(jsonResponse).setHeader("Content-Type", "application/json"));

        BitrixResponse<FileDownloadResult> response = client.im().downloadFile("chat5", 138L);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getTime()).isNotNull();
        assertThat(response.getResultOrThrow().getDownloadUrl())
                .isEqualTo("https://test.bitrix24.ru/rest/download.json?token=im%7CaW123");

        RecordedRequest req = server.takeRequest();
        assertThat(req.getPath()).isEqualTo("/rest/1/secret_key/im.v2.File.download");
        String body = req.getBody().readUtf8();
        assertThat(body)
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"fileId\":138")
                .doesNotContain("botId")
                .doesNotContain("botToken");
    }
}
