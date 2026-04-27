package com.swpu.myopia_management.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * WebSocket鉴权拦截器
 */
@Slf4j
@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    @Value("${sa-token.jwt-secret-key}")
    private String jwtSecretKey;

    @Override
    @Nullable
    public Message<?> preSend(@Nullable Message<?> message, @Nullable MessageChannel channel) {
        if (message == null) {
            return message;
        }
        
        // 获取STOMP命令
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        
        if (accessor == null) {
            return message;
        }

        // 处理CONNECT命令（握手阶段）
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            // 从Header中获取token
            String token = accessor.getFirstNativeHeader("Authorization");
            
            if (token == null || token.trim().isEmpty()) {
                log.warn("WebSocket连接被拒绝：未提供token");
                throw new RuntimeException("未登录，无法建立WebSocket连接");
            }
            
            try {
                // JWT 模式下验证 token
                // 方式1：尝试从 Redis 获取 loginId（如果配置了 is-share: true）
                Object loginId = StpUtil.getLoginIdByToken(token);
                
                // 方式2：如果返回 null，直接解析 JWT token
                if (loginId == null) {
                    try {
                        // 使用 jjwt 解析 JWT
                        SecretKey key = new SecretKeySpec(jwtSecretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
                        Claims claims = Jwts.parser()
                                .verifyWith(key)
                                .build()
                                .parseSignedClaims(token)
                                .getPayload();
                        
                        // Sa-Token JWT 中 loginId 存储在 login_id 字段
                        loginId = claims.get("login_id", String.class);
                        if (loginId == null) {
                            loginId = claims.get("loginId", String.class);
                        }
                    } catch (Exception e) {
                        log.debug("JWT 解析失败: {}", e.getMessage());
                    }
                }
                
                if (loginId == null) {
                    log.warn("WebSocket连接被拒绝：token无效或已过期");
                    throw new RuntimeException("登录已过期，请重新登录");
                }

                // 将用户手机号绑定到WebSocket Session
                final String userId = loginId.toString();
                accessor.setUser(() -> userId);
                accessor.getSessionAttributes().put("userId", userId);

                log.info("WebSocket连接建立成功，用户手机号：{}", userId);

            } catch (cn.dev33.satoken.exception.NotLoginException e) {
                log.warn("WebSocket连接被拒绝：token无效或已过期 - {}", e.getMessage());
                throw new RuntimeException("登录已过期，请重新登录");
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                log.error("WebSocket鉴权失败", e);
                throw new RuntimeException("鉴权失败：" + e.getMessage());
            }
        }

        return message;
    }
}
