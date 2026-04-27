package com.swpu.myopia_management.websocket;

import com.swpu.myopia_management.model.entity.Message;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * WebSocket消息推送服务
 */
@Slf4j
@Service
public class WebSocketMessageService {

    @Resource
    private SimpMessagingTemplate messagingTemplate;

    /**
     * 推送消息给指定用户
     *
     * @param userPhone  用户手机号
     * @param object 消息内容
     */
    public void sendToUser(String userPhone, Object object) {
        try {
            // 使用convertAndSendToUser发送点对点消息
            // 客户端订阅地址：/queue/messages
            if (object instanceof Message message) {
                messagingTemplate.convertAndSendToUser(userPhone, "/queue/messages", message);
            } else {
                messagingTemplate.convertAndSendToUser(userPhone, "/queue/messages", object);
            }
            log.info("WebSocket消息已推送给用户：{}", userPhone);
        } catch (Exception e) {
            log.error("WebSocket消息推送失败，用户：{}，错误：{}", userPhone, e.getMessage());
        }
    }

    /**
     * 广播消息给所有在线用户
     *
     * @param message 消息内容
     */
    public void broadcast(Message message) {
        try {
            messagingTemplate.convertAndSend("/topic/messages", message);
            log.info("WebSocket广播消息已发送");
        } catch (Exception e) {
            log.error("WebSocket广播消息发送失败：{}", e.getMessage());
        }
    }

    /**
     * 推送未读消息数给指定用户
     *
     * @param userId     用户ID
     * @param unreadCount 未读消息数
     */
    public void sendUnreadCount(String userId, Integer unreadCount) {
        try {
            messagingTemplate.convertAndSendToUser(userId, "/queue/unread", unreadCount);
            log.debug("未读消息数已推送给用户：{}，数量：{}", userId, unreadCount);
        } catch (Exception e) {
            log.error("未读消息数推送失败，用户：{}，错误：{}", userId, e.getMessage());
        }
    }

    /**
     * 推送聊天消息给指定用户
     *
     * @param userPhone 用户手机号
     * @param chatRecord 聊天记录
     */
    public void sendChatMessage(String userPhone, Object chatRecord) {
        try {
            messagingTemplate.convertAndSendToUser(userPhone, "/queue/chat", chatRecord);
            log.info("聊天消息已推送给用户：{}", userPhone);
        } catch (Exception e) {
            log.error("聊天消息推送失败，用户：{}，错误：{}", userPhone, e.getMessage());
        }
    }

    /**
     * 推送聊天未读数给指定用户
     *
     * @param userPhone     用户手机号
     * @param unreadCount 聊天未读消息数
     */
    public void sendChatUnreadCount(String userPhone, Integer unreadCount) {
        try {
            messagingTemplate.convertAndSendToUser(userPhone, "/queue/chat/unread", unreadCount);
            log.debug("聊天未读数已推送给用户：{}，数量：{}", userPhone, unreadCount);
        } catch (Exception e) {
            log.error("聊天未读数推送失败，用户：{}，错误：{}", userPhone, e.getMessage());
        }
    }

}
