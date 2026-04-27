package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.mapper.AdminMapper;
import com.swpu.myopia_management.mapper.ChatRecordMapper;
import com.swpu.myopia_management.model.dto.SendChatDTO;
import com.swpu.myopia_management.model.entity.Admin;
import com.swpu.myopia_management.model.entity.ChatRecord;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.model.vo.ChatRecordVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.AdminPhonePrefix;
import com.swpu.myopia_management.redis.key.ChatRecordPrefix;
import com.swpu.myopia_management.service.ChatRecordService;
import com.swpu.myopia_management.websocket.WebSocketMessageService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import cn.hutool.core.bean.BeanUtil;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天记录服务实现类
 */
@Slf4j
@Service
public class ChatRecordServiceImpl extends ServiceImpl<ChatRecordMapper, ChatRecord> implements ChatRecordService {
    @Resource
    private WebSocketMessageService webSocketMessageService;

    @Resource
    private RedisService redisService;

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private ApplicationContext applicationContext;

    private static final String ADMIN_PHONE_KEY = "adminPhone";

    /**
     * 发送聊天消息
     * @param sendChatDTO 发送聊天消息的DTO
     * @param senderPhone 发送者手机号（从WebSocket Principal获取）
     */
    @Override
    public void sendChatMessage(SendChatDTO sendChatDTO, String senderPhone) {
        String senderType, receiverType;
        String receiverPhone = sendChatDTO.getReceiverPhone();
        try {
            senderType = ((User) StpUtil.getSessionByLoginId(senderPhone).get("userInfo")).getRole();
            receiverType = isAdmin(senderType) ? UserType.PARENT : UserType.ADMIN;
        } catch (Exception e) {
            if (receiverPhone == null) {
                senderType = UserType.PARENT;
                receiverType = UserType.ADMIN;
            } else {
                senderType = UserType.ADMIN;
                receiverType = UserType.PARENT;
            }
        }
        
        // 持久化
        LocalDateTime now = LocalDateTime.now();
        ChatRecord chatRecord = ChatRecord.builder()
                .senderPhone(senderPhone)
                .senderType(senderType)
                .receiverPhone(receiverPhone)
                .receiverType(receiverType)
                .recordType(sendChatDTO.getRecordType())
                .content(sendChatDTO.getContent())
                .isRead(0)
                .createdAt(now)
                .build();
        save(chatRecord);

        // 构建完整的 ChatRecordVO
        ChatRecordVO chatRecordVO = buildChatRecordVO(chatRecord);

        // 发送消息给接收者
        if (!isAdmin(senderType)) {
            // 家长发送，向所有管理员广播
            List<String> adminPhones = getAdminPhones();
            applicationContext.getBean(ChatRecordService.class).broadcastToAdmins(adminPhones, chatRecordVO);
        } else {
            // 管理员发送，向家长发送
            send(receiverPhone, chatRecordVO);
        }
    }

    /**
     * 构建完整的 ChatRecordVO（对于接收方来说，isSelf=false）
     */
    private ChatRecordVO buildChatRecordVO(ChatRecord record) {
        ChatRecordVO vo = BeanUtil.copyProperties(record, ChatRecordVO.class);
        vo.setIsSelf(false);
        return vo;
    }

    /**
     * 判断是否是管理员（包含 ADMIN 和 AREA_ADMIN）
     */
    private boolean isAdmin(String role) {
        return UserType.ADMIN.equals(role) || UserType.AREA_ADMIN.equals(role);
    }

    /**
     * 管理员向家长发送聊天消息
     */
    private void send(String receiverPhone, ChatRecordVO chatRecordVO) {
        webSocketMessageService.sendChatMessage(receiverPhone, chatRecordVO);
        Long count = redisService.incr(ChatRecordPrefix.unreadCount, receiverPhone);
        webSocketMessageService.sendChatUnreadCount(receiverPhone, Math.toIntExact(count));
    }

    /**
     * 获取未读消息数
     * @param receiverType  接收者类型
     * @param receiverPhone 接收者手机号
     */
    @Override
    public int getUnreadCount(String receiverType, String receiverPhone) {
        long count;
        if (receiverType.equals(UserType.PARENT)) {
            //直接查找
            Long unread = redisService.get(ChatRecordPrefix.unreadCount, receiverPhone, Long.class);
            if (unread == null) {
                count = this.count(new LambdaQueryWrapper<ChatRecord>()
                        .eq(ChatRecord::getIsRead, 0)
                        .eq(ChatRecord::getReceiverPhone, receiverPhone));
                redisService.set(ChatRecordPrefix.unreadCount, receiverPhone, count);
            } else {
                count = unread;
            }
        } else {
            // 查找接收者手机号为空 的消息数
            Long unread = redisService.get(ChatRecordPrefix.unreadCount, ADMIN_PHONE_KEY, Long.class);
            if (unread == null) {
                count = this.count(new LambdaQueryWrapper<ChatRecord>()
                        .eq(ChatRecord::getIsRead, 0)
                        .isNull(ChatRecord::getReceiverPhone));
                redisService.set(ChatRecordPrefix.unreadCount, ADMIN_PHONE_KEY, count);
            } else {
                count = unread;
            }
        }
        return (int) count;
    }

    /**
     * 广播给所有管理员
     */
    @Async
    @Override
    public void broadcastToAdmins(List<String> phoneList, ChatRecordVO chatRecordVO) {
        // 未读数只增加一次（一条消息只算一条未读）
        Long count = redisService.incr(ChatRecordPrefix.unreadCount, ADMIN_PHONE_KEY);
        int unreadCount = Math.toIntExact(count);
        
        // 广播给所有管理员
        for (String phone : phoneList) {
            webSocketMessageService.sendChatMessage(phone, chatRecordVO);
            webSocketMessageService.sendChatUnreadCount(phone, unreadCount);
        }
    }

    /**
     * 标记聊天记录为已读（只能标记对方发送的消息）
     *
     * @param recordId 聊天记录ID
     */
    @Override
    public void markAsRead(String recordId) {
        String phone = (String) StpUtil.getLoginId();
        String role = ((User) StpUtil.getSessionByLoginId(phone).get("userInfo")).getRole();
        
        // 查询记录，确保只能标记对方发送的消息为已读
        ChatRecord record = this.getById(recordId);
        if (record == null) {
            return;
        }
        
        // 校验：只能标记对方发送的消息
        if (!isAdmin(role)) {
            // 家长只能标记管理员发送给自己的消息（receiverPhone=家长手机号）
            if (!phone.equals(record.getReceiverPhone())) {
                return;
            }
        } else {
            // 管理员只能标记家长发送的消息（receiverPhone IS NULL）
            if (record.getReceiverPhone() != null) {
                return;
            }
        }
        
        // 已经是已读状态，无需重复标记
        if (record.getIsRead() == 1) {
            return;
        }
        
        this.update(new LambdaUpdateWrapper<ChatRecord>()
                .eq(ChatRecord::getId, recordId)
                .set(ChatRecord::getIsRead, 1)
                .set(ChatRecord::getReaderPhone, phone)
                .set(ChatRecord::getReadTime, LocalDateTime.now()));
        
        if (!isAdmin(role)) {
            Long decr = redisService.decr(ChatRecordPrefix.unreadCount, phone);
            if (decr < 0) {
                redisService.set(ChatRecordPrefix.unreadCount, phone, 0);
            }
        } else {
            Long decr = redisService.decr(ChatRecordPrefix.unreadCount, ADMIN_PHONE_KEY);
            if (decr < 0) {
                redisService.set(ChatRecordPrefix.unreadCount, ADMIN_PHONE_KEY, 0);
            }
        }
    }

    /**
     * 标记所有聊天记录为已读（只标记对方发送的未读消息）
     * @param otherPhone 对方手机号（家长端传null，管理员端传家长手机号）
     */
    @Override
    public void markAllAsRead(String otherPhone) {
        String phone = (String) StpUtil.getLoginId();
        String role = ((User) StpUtil.getSessionByLoginId(phone).get("userInfo")).getRole();
        
        if (!isAdmin(role)) {
            // 家长标记管理员发送的消息为已读
            // 条件：receiverPhone=家长手机号 AND isRead=0
            this.update(new LambdaUpdateWrapper<ChatRecord>()
                    .eq(ChatRecord::getReceiverPhone, phone)
                    .eq(ChatRecord::getIsRead, 0)
                    .set(ChatRecord::getIsRead, 1)
                    .set(ChatRecord::getReaderPhone, phone)
                    .set(ChatRecord::getReadTime, LocalDateTime.now()));
            
            // 更新Redis未读数
            redisService.set(ChatRecordPrefix.unreadCount, phone, 0);
            webSocketMessageService.sendChatUnreadCount(phone, 0);
        } else {
            // 管理员标记某个家长发送的消息为已读
            // 条件：senderPhone=家长手机号 AND receiverPhone IS NULL AND isRead=0
            this.update(new LambdaUpdateWrapper<ChatRecord>()
                    .eq(ChatRecord::getSenderPhone, otherPhone)
                    .isNull(ChatRecord::getReceiverPhone)
                    .eq(ChatRecord::getIsRead, 0)
                    .set(ChatRecord::getIsRead, 1)
                    .set(ChatRecord::getReaderPhone, phone)
                    .set(ChatRecord::getReadTime, LocalDateTime.now()));
            
            // 重新计算管理员未读数（所有家长发送的未读消息）
            long remainingUnread = this.count(new LambdaQueryWrapper<ChatRecord>()
                    .isNull(ChatRecord::getReceiverPhone)
                    .eq(ChatRecord::getIsRead, 0));
            
            redisService.set(ChatRecordPrefix.unreadCount, ADMIN_PHONE_KEY, remainingUnread);
            // 推送给所有管理员
            for (String adminPhone : getAdminPhones()) {
                webSocketMessageService.sendChatUnreadCount(adminPhone, (int) remainingUnread);
            }
        }
    }


    /**
     * 获取聊天历史记录
     * @param currentPhone 当前用户手机号
     * @param otherPhone   对方手机号（家长端传null，管理员端传家长手机号）
     * @param limit        查询条数
     * @return 聊天记录列表
     */
    @Override
    public List<ChatRecordVO> getChatHistory(String currentPhone, String otherPhone, Integer limit) {
        String role;
        try {
            role = ((User) StpUtil.getSessionByLoginId(currentPhone).get("userInfo")).getRole();
        } catch (Exception e) {
            if (otherPhone == null) {
                role = UserType.PARENT;
            } else {
                role = UserType.ADMIN;
            }
        }

        LambdaQueryWrapper<ChatRecord> wrapper = getChatRecordLambdaQueryWrapper(currentPhone, otherPhone, role);

        wrapper.orderByDesc(ChatRecord::getCreatedAt).last("LIMIT " + limit);

        List<ChatRecord> records = this.list(wrapper);
        final String currentRole = role;
        return records.stream().map(record -> {
            ChatRecordVO vo = new ChatRecordVO();
            vo.setId(record.getId());
            vo.setSenderPhone(record.getSenderPhone());
            // 判断是否是自己发送的消息
            if (!isAdmin(currentRole)) {
                // 家长视角：发送者是自己且接收者为null（发给管理员）
                vo.setIsSelf(record.getSenderPhone().equals(currentPhone) && record.getReceiverPhone() == null);
            } else {
                // 管理员视角：接收者是该家长的消息都是管理员发的
                vo.setIsSelf(record.getReceiverPhone() != null && record.getReceiverPhone().equals(otherPhone));
            }
            vo.setRecordType(record.getRecordType());
            vo.setContent(record.getContent());
            vo.setIsRead(record.getIsRead());
            vo.setReaderPhone(record.getReaderPhone());
            vo.setReadTime(record.getReadTime());
            vo.setCreatedAt(record.getCreatedAt());
            return vo;
        }).toList();
    }

    private static LambdaQueryWrapper<ChatRecord> getChatRecordLambdaQueryWrapper(String currentPhone, String otherPhone, String role) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();

        if (role.equals(UserType.PARENT)) {
            // 家长查询与管理员的聊天记录
            // 条件：(senderPhone=家长 AND receiverPhone IS NULL) OR receiverPhone=家长
            wrapper.and(w -> w
                    .nested(nw -> nw.eq(ChatRecord::getSenderPhone, currentPhone)
                            .isNull(ChatRecord::getReceiverPhone))
                    .or()
                    .eq(ChatRecord::getReceiverPhone, currentPhone)
            );
        } else {
            // 管理员查询与某个家长的聊天记录
            // 条件：(receiverPhone=家长) OR (senderPhone=家长 AND receiverPhone IS NULL)
            // 修改：所有管理员发给该家长的消息都能看到
            wrapper.and(w -> w
                    .eq(ChatRecord::getReceiverPhone, otherPhone)
                    .or()
                    .nested(nw -> nw.eq(ChatRecord::getSenderPhone, otherPhone)
                            .isNull(ChatRecord::getReceiverPhone))
            );
        }
        return wrapper;
    }

    /**
     * 获取单个家长发送的未读消息数（管理员使用）
     * @param parentPhone 家长手机号
     * @return 未读消息数
     */
    @Override
    public int getUnreadCountByParentPhone(String parentPhone) {
        long count = this.count(new LambdaQueryWrapper<ChatRecord>()
                .eq(ChatRecord::getSenderPhone, parentPhone)
                .isNull(ChatRecord::getReceiverPhone)
                .eq(ChatRecord::getIsRead, 0));
        return (int) count;
    }



    /**
     * 获取管理员手机号
     */
    private List<String> getAdminPhones() {
        List<String> adminPhones;
        adminPhones = redisService.getList(AdminPhonePrefix.adminPhones, "", String.class);
        if (adminPhones == null) {
            adminPhones = adminMapper.selectList(
                    new LambdaQueryWrapper<Admin>().select(Admin::getPhone))
                    .stream().map(Admin::getPhone).collect(Collectors.toList());
            redisService.setList(AdminPhonePrefix.adminPhones, "", adminPhones);
        }
        return adminPhones;
    }
}
