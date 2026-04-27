package com.swpu.myopia_management.config;

import com.swpu.myopia_management.interceptor.WebSocketAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;

/**
 * WebSocket配置类
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthInterceptor webSocketAuthInterceptor;
    private final TaskScheduler taskScheduler;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // 启用简单的内存消息代理，前缀为/topic和/queue
        // /topic用于广播，/queue用于点对点
        config.enableSimpleBroker("/topic", "/queue")
                // 配置心跳：服务器发送心跳间隔 10秒，客户端心跳间隔 10秒
                .setHeartbeatValue(new long[]{10000, 10000})
                // 设置 TaskScheduler
                .setTaskScheduler(taskScheduler);
        // 设置应用前缀，客户端发送消息时使用
        config.setApplicationDestinationPrefixes("/app");
        // 设置用户前缀，用于点对点消息
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // 注册STOMP端点，客户端连接地址
        registry.addEndpoint("/ws")
                // 允许跨域（生产环境建议限制具体域名）
                .setAllowedOriginPatterns("*")
                // 启用SockJS回退选项
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // 添加自定义拦截器进行鉴权
        registration.interceptors(webSocketAuthInterceptor);
    }
    
    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
        // 配置 WebSocket 传输参数
        registration
                // 消息大小限制 64KB
                .setMessageSizeLimit(64 * 1024)
                // 发送缓冲区大小限制 512KB
                .setSendBufferSizeLimit(512 * 1024)
                // 发送超时 20 秒
                .setSendTimeLimit(20000);
    }
}
