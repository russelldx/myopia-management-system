package com.swpu.myopia_management.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

import java.time.format.DateTimeFormatter;
import com.swpu.myopia_management.MyopiaManagementApplication;
import com.swpu.myopia_management.model.dto.SendChatDTO;
import com.swpu.myopia_management.model.vo.ChatRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.lang.Nullable;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * WebSocket 聊天功能测试类
 * 测试 STOMP 协议的消息发送与接收
 */
@Slf4j
@SpringBootTest(classes = MyopiaManagementApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class WebSocketChatTest {

    @LocalServerPort
    private int port;

    private WebSocketStompClient stompClient;
    private StompSession stompSession;

    /**
     * 测试用的 token（需要替换为有效的用户 token）
     * 家长账号 token
     */
    private static final String PARENT_TOKEN = "d237bbb2-7aa2-43f8-9c6e-1844a766a7d3";

    /**
     * 管理员账号 token
     */
    private static final String ADMIN_TOKEN = "e83377d1-8eef-49af-a94f-83a2b0ffb065";

    /**
     * 测试用家长手机号
     */
    private static final String PARENT_PHONE = "13800138002";

    @BeforeEach
    void setUp() {
        // 创建 SockJS 客户端
        List<Transport> transports = Collections.singletonList(
                new WebSocketTransport(new StandardWebSocketClient())
        );
        SockJsClient sockJsClient = new SockJsClient(transports);

        // 创建 STOMP 客户端
        stompClient = new WebSocketStompClient(sockJsClient);
        
        // 配置 ObjectMapper 支持 Java 8 日期时间类型（与服务端格式保持一致）
        ObjectMapper objectMapper = new ObjectMapper();
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        javaTimeModule.addSerializer(java.time.LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
        javaTimeModule.addDeserializer(java.time.LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));
        objectMapper.registerModule(javaTimeModule);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setObjectMapper(objectMapper);
        stompClient.setMessageConverter(converter);
    }

    @AfterEach
    void tearDown() {
        if (stompSession != null && stompSession.isConnected()) {
            stompSession.disconnect();
        }
        if (stompClient != null) {
            stompClient.stop();
        }
    }

    /**
     * 测试家长发送消息给管理员
     */
    @Test
    void testParentSendMessageToAdmin() throws Exception {
        // 用于接收消息的队列
        BlockingQueue<ChatRecordVO> messageQueue = new ArrayBlockingQueue<>(10);
        BlockingQueue<Integer> unreadQueue = new ArrayBlockingQueue<>(10);

        // 连接 WebSocket
        stompSession = connectWebSocket(PARENT_TOKEN);
        assertNotNull(stompSession, "WebSocket 连接失败");
        assertTrue(stompSession.isConnected(), "WebSocket 未连接");

        // 订阅聊天消息频道
        stompSession.subscribe("/user/queue/chat", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatRecordVO.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, @Nullable Object payload) {
                if (payload instanceof ChatRecordVO chatRecord) {
                    log.info("收到聊天消息: {}", chatRecord);
                    messageQueue.offer(chatRecord);
                }
            }
        });

        // 订阅未读数频道
        stompSession.subscribe("/user/queue/chat/unread", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Integer.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, @Nullable Object payload) {
                if (payload instanceof Integer count) {
                    log.info("收到未读数: {}", count);
                    unreadQueue.offer(count);
                }
            }
        });

        // 等待订阅完成
        Thread.sleep(500);

        // 发送消息给管理员（receiverPhone 为 null）
        SendChatDTO sendChatDTO = new SendChatDTO();
        sendChatDTO.setReceiverPhone(null);
        sendChatDTO.setRecordType(1);
        sendChatDTO.setContent("您好，我想咨询一下视力检查的问题");

        stompSession.send("/app/chat.send", sendChatDTO);
        log.info("已发送消息到 /app/chat.send");

        // 等待消息处理
        Thread.sleep(1000);

        log.info("测试完成");
    }

    /**
     * 测试管理员发送消息给家长
     */
    @Test
    void testAdminSendMessageToParent() throws Exception {
        // 用于接收消息的队列
        BlockingQueue<ChatRecordVO> messageQueue = new ArrayBlockingQueue<>(10);

        // 管理员连接 WebSocket
        stompSession = connectWebSocket(ADMIN_TOKEN);
        assertNotNull(stompSession, "WebSocket 连接失败");
        assertTrue(stompSession.isConnected(), "WebSocket 未连接");

        // 订阅聊天消息频道
        stompSession.subscribe("/user/queue/chat", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatRecordVO.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, @Nullable Object payload) {
                if (payload instanceof ChatRecordVO chatRecord) {
                    log.info("收到聊天消息: {}", chatRecord);
                    messageQueue.offer(chatRecord);
                }
            }
        });

        // 等待订阅完成
        Thread.sleep(500);

        // 管理员发送消息给家长
        SendChatDTO sendChatDTO = new SendChatDTO();
        sendChatDTO.setReceiverPhone(PARENT_PHONE);
        sendChatDTO.setRecordType(1);
        sendChatDTO.setContent("您好，关于您的咨询，建议您带孩子来院复查");

        stompSession.send("/app/chat.send", sendChatDTO);
        log.info("已发送消息到 /app/chat.send，目标家长：{}", PARENT_PHONE);

        // 等待消息处理
        Thread.sleep(1000);

        log.info("测试完成");
    }

    /**
     * 测试双向通信：家长与管理员对话
     */
    @Test
    void testBidirectionalChat() throws Exception {
        // 家长消息队列
        BlockingQueue<ChatRecordVO> parentMessageQueue = new ArrayBlockingQueue<>(10);
        // 管理员消息队列
        BlockingQueue<ChatRecordVO> adminMessageQueue = new ArrayBlockingQueue<>(10);

        // 家长连接
        StompSession parentSession = connectWebSocket(PARENT_TOKEN);
        assertNotNull(parentSession, "家长 WebSocket 连接失败");

        // 管理员连接
        StompSession adminSession = connectWebSocket(ADMIN_TOKEN);
        assertNotNull(adminSession, "管理员 WebSocket 连接失败");

        // 家长订阅
        parentSession.subscribe("/user/queue/chat", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatRecordVO.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, @Nullable Object payload) {
                if (payload instanceof ChatRecordVO chatRecord) {
                    log.info("[家长] 收到消息: {}", chatRecord.getContent());
                    parentMessageQueue.offer(chatRecord);
                }
            }
        });

        // 管理员订阅
        adminSession.subscribe("/user/queue/chat", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return ChatRecordVO.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, @Nullable Object payload) {
                if (payload instanceof ChatRecordVO chatRecord) {
                    log.info("[管理员] 收到消息: {}", chatRecord.getContent());
                    adminMessageQueue.offer(chatRecord);
                }
            }
        });

        // 等待订阅完成
        Thread.sleep(500);

        // 1. 家长发送消息
        SendChatDTO parentMsg = new SendChatDTO();
        parentMsg.setReceiverPhone(null);
        parentMsg.setRecordType(1);
        parentMsg.setContent("您好，孩子最近视力下降，想预约检查");
        parentSession.send("/app/chat.send", parentMsg);
        log.info("[家长] 发送消息完成");

        // 等待管理员收到消息
        ChatRecordVO receivedByAdmin = adminMessageQueue.poll(5, TimeUnit.SECONDS);
        if (receivedByAdmin != null) {
            log.info("[管理员] 成功收到家长消息: {}", receivedByAdmin.getContent());
            assertFalse(receivedByAdmin.getIsSelf(), "管理员收到的消息 isSelf 应为 false");
        }

        // 2. 管理员回复消息
        SendChatDTO adminMsg = new SendChatDTO();
        adminMsg.setReceiverPhone(PARENT_PHONE);
        adminMsg.setRecordType(1);
        adminMsg.setContent("好的，建议您预约本周五上午的号源");
        adminSession.send("/app/chat.send", adminMsg);
        log.info("[管理员] 发送回复完成");

        // 等待家长收到消息
        ChatRecordVO receivedByParent = parentMessageQueue.poll(5, TimeUnit.SECONDS);
        if (receivedByParent != null) {
            log.info("[家长] 成功收到管理员回复: {}", receivedByParent.getContent());
            assertFalse(receivedByParent.getIsSelf(), "家长收到的消息 isSelf 应为 false");
        }

        // 清理
        parentSession.disconnect();
        adminSession.disconnect();

        log.info("双向通信测试完成");
    }

    /**
     * 建立 WebSocket 连接
     *
     * @param token 用户 token
     * @return StompSession
     */
    private StompSession connectWebSocket(String token) throws Exception {
        String wsUrl = "ws://localhost:" + port + "/ws";

        // 设置 STOMP Headers（用于鉴权）
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", token);

        log.info("正在连接 WebSocket: {}", wsUrl);

        return stompClient.connectAsync(
                wsUrl,
                new WebSocketHttpHeaders(),
                connectHeaders,
                new StompSessionHandlerAdapter() {
                    @Override
                    public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                        log.info("WebSocket 连接成功，sessionId: {}", session.getSessionId());
                    }

                    @Override
                    public void handleException(StompSession session, @Nullable StompCommand command,
                                                StompHeaders headers, byte[] payload, Throwable exception) {
                        log.error("WebSocket 异常: {}", exception.getMessage(), exception);
                    }

                    @Override
                    public void handleTransportError(StompSession session, Throwable exception) {
                        log.error("WebSocket 传输错误: {}", exception.getMessage(), exception);
                    }
                }
        ).get(10, TimeUnit.SECONDS);
    }
}
