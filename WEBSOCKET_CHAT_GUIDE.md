# WebSocket 聊天模块前端对接指南

## 一、WebSocket 连接

### 连接地址
```
/ws
```

### 连接示例
```javascript
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({ 'Authorization': token }, function(frame) {
    console.log('WebSocket 连接成功');
    
    // 订阅频道...
});
```

---

## 二、订阅频道

| 频道 | 用途 | 数据类型 |
|------|------|----------|
| `/user/queue/chat` | 接收实时聊天消息 | ChatRecordVO |
| `/user/queue/chat/unread` | 接收聊天未读数 | Integer |

### 订阅示例
```javascript
// 订阅聊天消息
stompClient.subscribe('/user/queue/chat', function(message) {
    const chatRecord = JSON.parse(message.body);
    console.log('收到聊天消息:', chatRecord);
    // chatRecord.isSelf 为 true 表示自己发送，false 表示对方发送
});

// 订阅未读数
stompClient.subscribe('/user/queue/chat/unread', function(message) {
    const count = JSON.parse(message.body);
    console.log('未读消息数:', count);
});
```

---

## 三、发送消息（WebSocket）

### 接口路径
```
/app/chat.send
```

### 请求体 SendChatDTO
```json
{
    "receiverPhone": "13800138000",  // 接收者手机号，家长发给管理员时传 null
    "recordType": 1,                  // 消息类型：1-文本，2-图片
    "content": "您好，我想咨询一下"    // 消息内容
}
```

### 发送示例
```javascript
// 家长发送消息给管理员
function sendToAdmin(content) {
    stompClient.send('/app/chat.send', {}, JSON.stringify({
        receiverPhone: null,  // 发给管理员时为 null
        recordType: 1,
        content: content
    }));
}

// 管理员发送消息给家长
function sendToParent(parentPhone, content) {
    stompClient.send('/app/chat.send', {}, JSON.stringify({
        receiverPhone: parentPhone,  // 家长手机号
        recordType: 1,
        content: content
    }));
}
```

---

## 四、HTTP REST 接口

### 4.1 获取聊天历史记录

**请求**
```
GET /chat/history?otherPhone={otherPhone}&limit={limit}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| otherPhone | String | 否 | 对方手机号（家长端不传，管理员端传家长手机号） |
| limit | Integer | 否 | 限制条数，默认 50 |

**响应**
```json
{
    "code": 200,
    "message": "success",
    "data": [
        {
            "id": "1234567890",
            "isSelf": true,
            "senderPhone": "13800138000",
            "recordType": 1,
            "content": "您好",
            "isRead": 0,
            "readerPhone": null,
            "readTime": null,
            "createdAt": "2026-03-26T10:00:00"
        }
    ]
}
```

### 4.2 获取未读消息数

**请求**
```
GET /chat/unread/count
```

**响应**
```json
{
    "code": 200,
    "message": "success",
    "data": 5
}
```

### 4.3 获取单个家长未读数（管理员专用）

**请求**
```
GET /chat/unread/count/parent?parentPhone={parentPhone}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| parentPhone | String | 是 | 家长手机号 |

**响应**
```json
{
    "code": 200,
    "message": "success",
    "data": 3
}
```

### 4.4 标记单条消息已读

**请求**
```
PUT /chat/read/{recordId}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| recordId | String | 是 | 聊天记录ID（路径参数） |

**响应**
```json
{
    "code": 200,
    "message": "success",
    "data": null
}
```

**注意**：只能标记对方发送的消息为已读。

### 4.5 标记所有消息已读

**请求**
```
PUT /chat/read/all?otherPhone={otherPhone}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| otherPhone | String | 否 | 对方手机号（家长端不传，管理员端传家长手机号） |

**响应**
```json
{
    "code": 200,
    "message": "success",
    "data": null
}
```

---

## 五、数据模型

### ChatRecordVO 聊天记录

| 字段 | 类型 | 说明 |
|------|------|------|
| id | String | 聊天记录ID |
| isSelf | Boolean | **是否自己发送**（true=自己，false=对方） |
| senderPhone | String | 发送者手机号 |
| recordType | Integer | 消息类型：1-文本，2-图片 |
| content | String | 消息内容 |
| isRead | Integer | 是否已读：0-未读，1-已读 |
| readerPhone | String | 阅读者手机号 |
| readTime | LocalDateTime | 已读时间 |
| createdAt | LocalDateTime | 发送时间 |

---

## 六、业务规则

### 6.1 消息发送规则

| 发送方 | 接收方 | receiverPhone 值 |
|--------|--------|------------------|
| 家长 | 管理员 | `null`（所有管理员都能收到） |
| 管理员 | 家长 | 家长手机号（只有该家长能收到） |

### 6.2 已读标记规则

- 只能标记**对方发送**的消息为已读
- 自己发送的消息不能标记已读
- 调用 `/chat/read/all` 会标记当前对话中所有对方发送的未读消息

### 6.3 历史记录查询

- **家长端**：不传 `otherPhone`，自动查询与管理员的聊天记录
- **管理员端**：传 `otherPhone`（家长手机号），查询与该家长的聊天记录

---

## 七、前端完整示例

```javascript
class ChatService {
    constructor() {
        this.stompClient = null;
        this.connected = false;
    }

    // 连接 WebSocket
    connect(token, onMessage, onUnreadCount) {
        const socket = new SockJS('/ws');
        this.stompClient = Stomp.over(socket);

        this.stompClient.connect(
            { 'Authorization': token },
            (frame) => {
                this.connected = true;
                console.log('WebSocket 连接成功');

                // 订阅聊天消息
                this.stompClient.subscribe('/user/queue/chat', (message) => {
                    const chatRecord = JSON.parse(message.body);
                    onMessage && onMessage(chatRecord);
                });

                // 订阅未读数
                this.stompClient.subscribe('/user/queue/chat/unread', (message) => {
                    const count = JSON.parse(message.body);
                    onUnreadCount && onUnreadCount(count);
                });
            },
            (error) => {
                console.error('WebSocket 连接失败:', error);
                this.connected = false;
            }
        );
    }

    // 断开连接
    disconnect() {
        if (this.stompClient) {
            this.stompClient.disconnect();
            this.connected = false;
        }
    }

    // 发送消息
    sendMessage(receiverPhone, content, recordType = 1) {
        if (!this.connected) {
            console.error('WebSocket 未连接');
            return;
        }
        this.stompClient.send('/app/chat.send', {}, JSON.stringify({
            receiverPhone,
            recordType,
            content
        }));
    }

    // 家长发送消息给管理员
    sendToAdmin(content) {
        this.sendMessage(null, content);
    }

    // 管理员发送消息给家长
    sendToParent(parentPhone, content) {
        this.sendMessage(parentPhone, content);
    }
}

// 使用示例
const chatService = new ChatService();

// 连接
chatService.connect(
    localStorage.getItem('token'),  // 注意：不需要加 Bearer 前缀
    (message) => {
        console.log('收到消息:', message);
        // message.isSelf 判断是自己发的还是对方发的
        if (message.isSelf) {
            // 自己发送的消息
        } else {
            // 对方发送的消息
        }
    },
    (count) => {
        console.log('未读数:', count);
    }
);

// 发送消息
chatService.sendToAdmin('您好，我想咨询一下');
```

---

## 八、注意事项

1. **认证**：WebSocket 连接时必须在请求头携带 `Authorization: {token}`（不需要 Bearer 前缀）
2. **重连**：建议实现断线重连机制
3. **消息去重**：历史记录可能包含重复推送的消息，前端需根据 `id` 去重
4. **时区**：返回的时间为服务器时区，前端需根据需要转换
