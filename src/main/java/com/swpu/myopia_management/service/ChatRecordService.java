package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.SendChatDTO;
import com.swpu.myopia_management.model.entity.ChatRecord;
import com.swpu.myopia_management.model.vo.ChatRecordVO;
import org.springframework.scheduling.annotation.Async;

import java.util.List;

/**
 * 聊天记录服务接口
 */
public interface ChatRecordService extends IService<ChatRecord> {
    /**
     * 发送聊天消息
     * @param sendChatDTO 发送消息的DTO
     * @param senderPhone 发送者手机号（从WebSocket Principal获取）
     */
    void sendChatMessage(SendChatDTO sendChatDTO, String senderPhone);

    int getUnreadCount(String receiverType, String receiverPhone);

    @Async
    void broadcastToAdmins(List<String> phoneList, ChatRecordVO chatRecordVO);

    void markAsRead(String recordId);

    void markAllAsRead(String otherPhone);

    /**
     * 获取聊天历史记录
     * @param currentPhone 当前用户手机号
     * @param otherPhone   对方手机号（家长端传null，管理员端传家长手机号）
     * @param limit        查询条数
     * @return 聊天记录列表
     */
    List<ChatRecordVO> getChatHistory(String currentPhone, String otherPhone, Integer limit);

    /**
     * 获取单个家长发送的未读消息数（管理员使用）
     * @param parentPhone 家长手机号
     * @return 未读消息数
     */
    int getUnreadCountByParentPhone(String parentPhone);
}
