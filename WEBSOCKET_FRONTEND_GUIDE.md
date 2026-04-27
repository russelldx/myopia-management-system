# WebSocket 前端开发指南

## 一、连接配置

| 配置项 | 值 |
|-------|-----|
| 端点地址 | `http://localhost:8080/ws` |
| 协议 | SockJS + STOMP |
| 认证方式 | Header 携带 `Authorization` |

```javascript
const stompClient = Stomp.over(new SockJS('http://localhost:8080/ws'));

stompClient.connect(
    { Authorization: 'Bearer xxxxxx' },  // 用户登录 token
    function(frame) { console.log('连接成功'); },
    function(error) { console.log('连接失败: ' + error); }
);
```

**注意**：Token 无效或缺失会导致连接被拒绝。

---

## 二、订阅频道（必须全部订阅）

| 频道地址 | 用途 | 数据类型 | 触发场景 |
|---------|------|---------|---------|
| `/user/queue/messages` | 接收个人消息 | MessageVO JSON | 收到新消息时推送 |
| `/user/queue/unread` | 接收未读数 | Integer | 登录时推送 / 收到新消息时推送 |
| `/topic/messages` | 接收广播消息 | MessageVO JSON | 系统广播时推送（预留） |

```javascript
// 订阅个人消息
stompClient.subscribe('/user/queue/messages', function(message) {
    const msg = JSON.parse(message.body);
    // msg 字段: id, title, content, type, phone, createdAt, images, isRead
});

// 订阅未读数（登录时和收到新消息时推送）
stompClient.subscribe('/user/queue/unread', function(message) {
    const count = parseInt(message.body);
});

// 订阅广播消息（预留）
stompClient.subscribe('/topic/messages', function(message) {
    const broadcast = JSON.parse(message.body);
});
```

---

## 三、消息推送场景

**会触发 WebSocket 推送的业务场景：**

| 场景 | 接收者 | 推送内容           |
|-----|-----|----------------|
| 用户提交意见反馈给管理员 | 所有管理员 | 反馈             |
| 用户提交意见反馈给医院 | 该医院 | 反馈             |
| 用户登录时调用 `/message/push-unread` | 当前用户 | 未读数 + 最近5条未读消息 |
| 取镜提醒 | 患者家长 | 消息内容           |
| 医生叫号 | 患者家长 | 消息内容           |
| 异步通知（报告生成等） | 患者家长 | 消息内容           |
| 复查提醒 | 患者家长 | 消息内容           |
| 初筛数据视力预警提示 | 患者家长 | 消息内容           |
| 管理员发送通知 | 医疗机构/家长 | 消息内容           |

**注意**：收到新消息时，**同时推送消息内容和未读数**。

---

## 四、未读数获取机制

### 方式一：HTTP 接口定时获取（主要方式）
```
GET /message/unread/count
```
- 页面初始化时调用
- 定时轮询（建议 30 秒一次）
- 标记已读后调用

### 方式二：WebSocket 实时推送（辅助）
订阅 `/user/queue/unread` 频道，在以下场景会收到推送：
- 用户登录时（调用 `/message/push-unread`）
- **收到新消息时**（自动推送最新未读数）

**说明**：WebSocket 推送用于实时更新，HTTP 轮询用于兜底同步

---

## 五、注意事项

1. **连接时机**：登录成功后立即连接，携带有效 Token
2. **订阅时机**：连接成功后立即订阅三个频道
3. **重连机制**：断线后自动重连并重新订阅
4. **未读数同步**：以 HTTP 定时获取为主，WebSocket 推送为辅
