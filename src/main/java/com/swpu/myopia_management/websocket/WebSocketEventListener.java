package com.swpu.myopia_management.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

/**
 * WebSocket事件监听器
 */
@Slf4j
@Component
public class WebSocketEventListener {

    /**
     * 连接建立事件
     */
    @EventListener
    public void handleSessionConnected(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal user = accessor.getUser();
        if (user != null) {
            log.info("WebSocket连接已建立，用户手机号：{}", user.getName());
        } else {
            log.warn("WebSocket连接已建立，但用户未认证");
        }
    }

    /**
     * 连接断开事件
     */
    @EventListener
    public void handleSessionDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        Principal user = accessor.getUser();
        if (user != null) {
            log.info("WebSocket连接已断开，用户手机号：{}", user.getName());
//        } else {
            // 未认证的连接断开不记录日志（SockJS HTTP 回退连接的正常行为）
//            log.info("WebSocket连接已断开，用户未认证或会话已过期");
        }
    }
}
