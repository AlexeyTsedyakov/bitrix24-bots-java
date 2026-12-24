package io.github.bitrix24.bots.api.model.method.chat;

import io.github.bitrix24.bots.api.json.BitrixJsonMapper;
import io.github.bitrix24.bots.api.model.common.SortOrder;
import io.github.bitrix24.bots.api.model.object.ChatRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ChatModelTest {

    @Test
    @DisplayName("Tests ChatAddType and ChatColor enum serialization and deserialization")
    void testChatAddEnumsSerializationAndDeserialization() {
        assertThat(BitrixJsonMapper.toJson(ChatAddType.CHAT)).isEqualTo("\"chat\"");
        assertThat(BitrixJsonMapper.toJson(ChatAddType.OPEN)).isEqualTo("\"open\"");
        assertThat(BitrixJsonMapper.fromJson("\"chat\"", ChatAddType.class)).isEqualTo(ChatAddType.CHAT);
        assertThat(BitrixJsonMapper.fromJson("\"OPEN\"", ChatAddType.class)).isEqualTo(ChatAddType.OPEN);
        assertThat(BitrixJsonMapper.fromJson("\"unknown\"", ChatAddType.class)).isNull();

        assertThat(BitrixJsonMapper.toJson(ChatColor.MINT)).isEqualTo("\"mint\"");
        assertThat(BitrixJsonMapper.toJson(ChatColor.LIGHT_BLUE)).isEqualTo("\"lightBlue\"");
        assertThat(BitrixJsonMapper.toJson(ChatColor.DARK_BLUE)).isEqualTo("\"darkBlue\"");
        assertThat(BitrixJsonMapper.fromJson("\"lightBlue\"", ChatColor.class)).isEqualTo(ChatColor.LIGHT_BLUE);
        assertThat(BitrixJsonMapper.fromJson("\"#4ba984\"", ChatColor.class)).isEqualTo(ChatColor.MINT);
        assertThat(BitrixJsonMapper.fromJson("\"unknown\"", ChatColor.class)).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatAddFields and ChatAddRequest serialization, factory methods, and botToken masking")
    void testChatAddFieldsAndRequestSerialization() {
        ChatAddFields fields = ChatAddFields.builder()
                .type(ChatAddType.OPEN)
                .title("Support Chat")
                .description("Customer support group")
                .color(ChatColor.LIGHT_BLUE)
                .avatar("base64-image-data")
                .userIds(List.of(1L, 2L))
                .ownerId(1L)
                .build();

        ChatAddRequest request = ChatAddRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .fields(fields)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"type\":\"open\"")
                .contains("\"title\":\"Support Chat\"")
                .contains("\"description\":\"Customer support group\"")
                .contains("\"color\":\"lightBlue\"")
                .contains("\"avatar\":\"base64-image-data\"")
                .contains("\"userIds\":[1,2]")
                .contains("\"ownerId\":1");

        ChatAddRequest deserialized = BitrixJsonMapper.fromJson(json, ChatAddRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatAddRequest byTitle = ChatAddRequest.of("Quick Chat");
        assertThat(byTitle.getFields().getTitle()).isEqualTo("Quick Chat");
        assertThat(byTitle.getFields().getUserIds()).isNull();

        ChatAddRequest byTitleAndUsers = ChatAddRequest.of("Team Chat", List.of(10L, 20L));
        assertThat(byTitleAndUsers.getFields().getTitle()).isEqualTo("Team Chat");
        assertThat(byTitleAndUsers.getFields().getUserIds()).containsExactly(10L, 20L);
    }

    @Test
    @DisplayName("Tests method.chat.ChatAddResult deserialization against imbot.v2.Chat.add example")
    void testChatAddResultDeserialization() {
        String json = """
                {
                    "chat": {
                        "id": 5,
                        "dialogId": "chat5",
                        "name": "Support Chat",
                        "description": "",
                        "type": "chat",
                        "messageType": "C",
                        "owner": 456,
                        "color": "#4ba984",
                        "avatar": "",
                        "extranet": false,
                        "containsCollaber": false,
                        "entityType": "",
                        "entityId": "",
                        "entityData1": "",
                        "entityData2": "",
                        "entityData3": "",
                        "entityLink": {
                            "type": "",
                            "url": "",
                            "id": ""
                        },
                        "diskFolderId": null,
                        "role": "owner",
                        "permissions": {
                            "manageUsersAdd": "member",
                            "manageUsersDelete": "manager",
                            "manageUi": "member",
                            "manageSettings": "owner",
                            "manageMessages": "member",
                            "manageMessagesAutoDelete": "manager",
                            "manageGuestInvites": "manager",
                            "manageDelete": "member",
                            "canPost": "member"
                        },
                        "hasManageCapability": false,
                        "canHaveThreads": true,
                        "muteList": [],
                        "parentChatId": null,
                        "parentMessageId": null,
                        "isNew": false,
                        "textFieldEnabled": true,
                        "backgroundId": null,
                        "dateCreate": "2025-01-15T10:00:00+03:00",
                        "lastMessageId": 789,
                        "lastMessageViews": {
                            "messageId": 789,
                            "firstViewers": [],
                            "countOfViewers": 0
                        },
                        "lastId": 0,
                        "managerList": [456],
                        "markedId": 0,
                        "messageCount": 1,
                        "public": "",
                        "unreadId": 0,
                        "userCounter": 3
                    },
                    "users": [
                        {
                            "id": 456,
                            "active": true,
                            "name": "Support Bot",
                            "firstName": "Support Bot",
                            "lastName": "",
                            "workPosition": "",
                            "color": "#4ba984",
                            "avatar": "",
                            "gender": "M",
                            "birthday": "",
                            "extranet": false,
                            "bot": true,
                            "connector": false,
                            "externalAuthId": "bot",
                            "status": "online",
                            "idle": false,
                            "lastActivityDate": false,
                            "mobileLastDate": false,
                            "desktopLastDate": false,
                            "absent": false,
                            "departments": [],
                            "phones": false,
                            "type": "bot",
                            "website": "",
                            "email": ""
                        }
                    ],
                    "recentConfig": {},
                    "callInfo": null
                }
                """;

        ChatAddResult result = BitrixJsonMapper.fromJson(json, ChatAddResult.class);
        assertThat(result).isNotNull();
        assertThat(result.getChat()).isNotNull();
        assertThat(result.getChat().getId()).isEqualTo(5L);
        assertThat(result.getChat().getDialogId()).isEqualTo("chat5");
        assertThat(result.getChat().getName()).isEqualTo("Support Chat");
        assertThat(result.getChat().getOwner()).isEqualTo(456L);
        assertThat(result.getChat().getRole()).isEqualTo(ChatRole.OWNER);
        assertThat(result.getChat().getUserCounter()).isEqualTo(3);
        assertThat(result.getUsers()).hasSize(1);
        assertThat(result.getUsers().get(0).getId()).isEqualTo(456L);
        assertThat(result.getUsers().get(0).getBot()).isTrue();
    }

    @Test
    @DisplayName("Tests method.chat.ChatGetRequest serialization, factory method, and botToken masking")
    void testChatGetRequestSerialization() {
        ChatGetRequest request = ChatGetRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"");

        ChatGetRequest deserialized = BitrixJsonMapper.fromJson(json, ChatGetRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatGetRequest byDialog = ChatGetRequest.of("chat5");
        assertThat(byDialog.getDialogId()).isEqualTo("chat5");
        assertThat(byDialog.getBotId()).isNull();
        assertThat(byDialog.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatGetResult deserialization against imbot.v2.Chat.get example")
    void testChatGetResultDeserialization() {
        String json = """
                {
                    "chat": {
                        "id": 5,
                        "dialogId": "chat5",
                        "name": "Support Chat",
                        "description": "",
                        "type": "chat",
                        "messageType": "C",
                        "owner": 456,
                        "color": "#4ba984",
                        "avatar": "",
                        "extranet": false,
                        "containsCollaber": false,
                        "role": "owner",
                        "hasManageCapability": false,
                        "canHaveThreads": true,
                        "muteList": [],
                        "parentChatId": null,
                        "parentMessageId": null,
                        "isNew": false,
                        "textFieldEnabled": true,
                        "backgroundId": null,
                        "dateCreate": "2025-01-15T10:00:00+03:00",
                        "lastMessageId": 789,
                        "lastId": 789,
                        "managerList": [456],
                        "markedId": 0,
                        "messageCount": 15,
                        "public": "",
                        "unreadId": 0,
                        "userCounter": 3
                    },
                    "users": [
                        {
                            "id": 456,
                            "active": true,
                            "name": "Support Bot",
                            "bot": true,
                            "type": "bot"
                        }
                    ]
                }
                """;

        ChatGetResult result = BitrixJsonMapper.fromJson(json, ChatGetResult.class);
        assertThat(result).isNotNull();
        assertThat(result.getChat()).isNotNull();
        assertThat(result.getChat().getId()).isEqualTo(5L);
        assertThat(result.getChat().getDialogId()).isEqualTo("chat5");
        assertThat(result.getChat().getName()).isEqualTo("Support Chat");
        assertThat(result.getChat().getLastId()).isEqualTo(789L);
        assertThat(result.getChat().getMessageCount()).isEqualTo(15);
        assertThat(result.getChat().getUserCounter()).isEqualTo(3);
        assertThat(result.getChat().getRole()).isEqualTo(ChatRole.OWNER);
        assertThat(result.getChat().getPublicSettings()).isNull();
        assertThat(result.getUsers()).hasSize(1);
        assertThat(result.getUsers().get(0).getId()).isEqualTo(456L);
        assertThat(result.getUsers().get(0).getBot()).isTrue();
    }

    @Test
    @DisplayName("Tests method.chat.ChatUpdateFields and ChatUpdateRequest serialization, factory methods, and botToken masking")
    void testChatUpdateFieldsAndRequestSerialization() {
        ChatUpdateFields fields = ChatUpdateFields.builder()
                .title("New Title")
                .description("Updated description")
                .color(ChatColor.AZURE)
                .avatar("base64-avatar-data")
                .build();

        ChatUpdateRequest request = ChatUpdateRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .fields(fields)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"title\":\"New Title\"")
                .contains("\"description\":\"Updated description\"")
                .contains("\"color\":\"azure\"")
                .contains("\"avatar\":\"base64-avatar-data\"");

        ChatUpdateRequest deserialized = BitrixJsonMapper.fromJson(json, ChatUpdateRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatUpdateRequest byFields = ChatUpdateRequest.of("chat5", fields);
        assertThat(byFields.getDialogId()).isEqualTo("chat5");
        assertThat(byFields.getFields()).isEqualTo(fields);
        assertThat(byFields.getBotId()).isNull();
        assertThat(byFields.getBotToken()).isNull();

        ChatUpdateRequest byTitle = ChatUpdateRequest.of("chat5", "Renamed Chat");
        assertThat(byTitle.getDialogId()).isEqualTo("chat5");
        assertThat(byTitle.getFields().getTitle()).isEqualTo("Renamed Chat");
        assertThat(byTitle.getFields().getDescription()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatSetOwnerRequest serialization, factory method, and botToken masking")
    void testChatSetOwnerRequestSerialization() {
        ChatSetOwnerRequest request = ChatSetOwnerRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .userId(1L)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userId\":1");

        ChatSetOwnerRequest deserialized = BitrixJsonMapper.fromJson(json, ChatSetOwnerRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatSetOwnerRequest byFactory = ChatSetOwnerRequest.of("chat5", 1L);
        assertThat(byFactory.getDialogId()).isEqualTo("chat5");
        assertThat(byFactory.getUserId()).isEqualTo(1L);
        assertThat(byFactory.getBotId()).isNull();
        assertThat(byFactory.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatLeaveRequest serialization, factory method, and botToken masking")
    void testChatLeaveRequestSerialization() {
        ChatLeaveRequest request = ChatLeaveRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"");

        ChatLeaveRequest deserialized = BitrixJsonMapper.fromJson(json, ChatLeaveRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatLeaveRequest byDialog = ChatLeaveRequest.of("chat5");
        assertThat(byDialog.getDialogId()).isEqualTo("chat5");
        assertThat(byDialog.getBotId()).isNull();
        assertThat(byDialog.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatUserAddRequest serialization, factory methods, and botToken masking")
    void testChatUserAddRequestSerialization() {
        ChatUserAddRequest request = ChatUserAddRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .userIds(List.of(1L, 2L, 3L))
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userIds\":[1,2,3]");

        ChatUserAddRequest deserialized = BitrixJsonMapper.fromJson(json, ChatUserAddRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatUserAddRequest byList = ChatUserAddRequest.of("chat5", List.of(1L, 2L));
        assertThat(byList.getDialogId()).isEqualTo("chat5");
        assertThat(byList.getUserIds()).containsExactly(1L, 2L);
        assertThat(byList.getBotId()).isNull();
        assertThat(byList.getBotToken()).isNull();

        ChatUserAddRequest byVarargs = ChatUserAddRequest.of("chat5", 10L, 20L);
        assertThat(byVarargs.getDialogId()).isEqualTo("chat5");
        assertThat(byVarargs.getUserIds()).containsExactly(10L, 20L);
    }

    @Test
    @DisplayName("Tests method.chat.ChatUserListOrder and ChatUserListRequest serialization, factory methods, and botToken masking")
    void testChatUserListOrderAndRequestSerialization() {
        assertThat(BitrixJsonMapper.toJson(ChatUserListOrder.byId(SortOrder.ASC)))
                .isEqualTo("{\"id\":\"ASC\"}");
        assertThat(BitrixJsonMapper.toJson(ChatUserListOrder.byLastSendMessageId(SortOrder.DESC)))
                .isEqualTo("{\"lastSendMessageId\":\"DESC\"}");
        assertThat(BitrixJsonMapper.toJson(ChatUserListOrder.byUserId(SortOrder.ASC)))
                .isEqualTo("{\"userId\":\"ASC\"}");

        ChatUserListOrder order = ChatUserListOrder.byId(SortOrder.ASC);
        ChatUserListRequest request = ChatUserListRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .order(order)
                .limit(50)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"order\":{\"id\":\"ASC\"}")
                .contains("\"limit\":50");

        ChatUserListRequest deserialized = BitrixJsonMapper.fromJson(json, ChatUserListRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatUserListRequest byDialog = ChatUserListRequest.of("chat5");
        assertThat(byDialog.getDialogId()).isEqualTo("chat5");
        assertThat(byDialog.getOrder()).isNull();
        assertThat(byDialog.getLimit()).isNull();
        assertThat(byDialog.getBotId()).isNull();
        assertThat(byDialog.getBotToken()).isNull();

        ChatUserListRequest byLimit = ChatUserListRequest.of("chat5", 25);
        assertThat(byLimit.getDialogId()).isEqualTo("chat5");
        assertThat(byLimit.getOrder()).isNull();
        assertThat(byLimit.getLimit()).isEqualTo(25);
        assertThat(byLimit.getBotId()).isNull();
        assertThat(byLimit.getBotToken()).isNull();

        ChatUserListRequest byOrderAndLimit = ChatUserListRequest.of("chat5", order, 100);
        assertThat(byOrderAndLimit.getDialogId()).isEqualTo("chat5");
        assertThat(byOrderAndLimit.getOrder()).isEqualTo(order);
        assertThat(byOrderAndLimit.getLimit()).isEqualTo(100);
        assertThat(byOrderAndLimit.getBotId()).isNull();
        assertThat(byOrderAndLimit.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatUserDeleteRequest serialization, factory method, and botToken masking")
    void testChatUserDeleteRequestSerialization() {
        ChatUserDeleteRequest request = ChatUserDeleteRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .userId(1L)
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userId\":1");

        ChatUserDeleteRequest deserialized = BitrixJsonMapper.fromJson(json, ChatUserDeleteRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatUserDeleteRequest byFactory = ChatUserDeleteRequest.of("chat5", 1L);
        assertThat(byFactory.getDialogId()).isEqualTo("chat5");
        assertThat(byFactory.getUserId()).isEqualTo(1L);
        assertThat(byFactory.getBotId()).isNull();
        assertThat(byFactory.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatManagerAddRequest serialization, factory methods, and botToken masking")
    void testChatManagerAddRequestSerialization() {
        ChatManagerAddRequest request = ChatManagerAddRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .userIds(List.of(4L, 5L))
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userIds\":[4,5]");

        ChatManagerAddRequest deserialized = BitrixJsonMapper.fromJson(json, ChatManagerAddRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatManagerAddRequest byList = ChatManagerAddRequest.of("chat5", List.of(4L, 5L));
        assertThat(byList.getDialogId()).isEqualTo("chat5");
        assertThat(byList.getUserIds()).containsExactly(4L, 5L);
        assertThat(byList.getBotId()).isNull();
        assertThat(byList.getBotToken()).isNull();

        ChatManagerAddRequest byVarargs = ChatManagerAddRequest.of("chat5", 4L, 5L);
        assertThat(byVarargs.getDialogId()).isEqualTo("chat5");
        assertThat(byVarargs.getUserIds()).containsExactly(4L, 5L);
        assertThat(byVarargs.getBotId()).isNull();
        assertThat(byVarargs.getBotToken()).isNull();
    }

    @Test
    @DisplayName("Tests method.chat.ChatManagerDeleteRequest serialization, factory methods, and botToken masking")
    void testChatManagerDeleteRequestSerialization() {
        ChatManagerDeleteRequest request = ChatManagerDeleteRequest.builder()
                .botId(456L)
                .botToken("secret_bot_token")
                .dialogId("chat5")
                .userIds(List.of(4L, 5L))
                .build();

        assertThat(request.toString()).doesNotContain("secret_bot_token");

        String json = BitrixJsonMapper.toJson(request);
        assertThat(json)
                .contains("\"botId\":456")
                .contains("\"botToken\":\"secret_bot_token\"")
                .contains("\"dialogId\":\"chat5\"")
                .contains("\"userIds\":[4,5]");

        ChatManagerDeleteRequest deserialized = BitrixJsonMapper.fromJson(json, ChatManagerDeleteRequest.class);
        assertThat(deserialized).isEqualTo(request);

        ChatManagerDeleteRequest byList = ChatManagerDeleteRequest.of("chat5", List.of(4L, 5L));
        assertThat(byList.getDialogId()).isEqualTo("chat5");
        assertThat(byList.getUserIds()).containsExactly(4L, 5L);
        assertThat(byList.getBotId()).isNull();
        assertThat(byList.getBotToken()).isNull();

        ChatManagerDeleteRequest byVarargs = ChatManagerDeleteRequest.of("chat5", 4L, 5L);
        assertThat(byVarargs.getDialogId()).isEqualTo("chat5");
        assertThat(byVarargs.getUserIds()).containsExactly(4L, 5L);
        assertThat(byVarargs.getBotId()).isNull();
        assertThat(byVarargs.getBotToken()).isNull();
    }
}
