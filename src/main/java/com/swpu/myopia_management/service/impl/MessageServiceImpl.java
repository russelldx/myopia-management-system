package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.constant.MessageTypeEnum;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.mapper.*;
import com.swpu.myopia_management.model.dto.MessageSubmitDTO;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.MessageVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.AdminPhonePrefix;
import com.swpu.myopia_management.redis.key.MessagePrefix;
import com.swpu.myopia_management.service.MessageService;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import com.swpu.myopia_management.websocket.WebSocketMessageService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 消息表服务实现类
 */
@Service
@Slf4j
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message>
    implements MessageService{

    @Resource
    private AdminMapper adminMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private ParentMapper parentMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private ApplicationContext applicationContext;

    @Resource
    private WebSocketMessageService webSocketMessageService;

    @Resource
    private FileStorageService fileStorageService;

    @Resource
    private RedisService redisService;

    @Resource
    private IWeChatNotificationService weChatNotificationService;

    @Value("${dromara.x-file-storage.default-platform}")
    private String platform;
    @Resource
    private StudentMapper studentMapper;

    /**
     * 向管理员提交意见反馈
     */
    @Override
    public void submitFeedbackToAdmin(MessageSubmitDTO dto) {
        String userPhone = StpUtil.getLoginId().toString();
        
        // 获取当前用户的区域代码
        User currentUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, userPhone)
                .select(User::getAreaCode, User::getRole));
        
        if (currentUser == null) {
            log.warn("用户不存在，phone={}", userPhone);
            return;
        }
        
        // 查询目标管理员列表
        List<String> adminPhones = getTargetAdminPhones(currentUser.getAreaCode());
        
        if (adminPhones.isEmpty()) {
            log.warn("未找到符合条件的管理员，userPhone={}, areaCode={}", userPhone, currentUser.getAreaCode());
            return;
        }
        
        log.info("发送反馈给管理员，发送者={}, 角色={}, 区域={}, 管理员数量={}", 
                userPhone, currentUser.getRole(), currentUser.getAreaCode(), adminPhones.size());
        sendFeedbackToUsers(userPhone, adminPhones, dto);
    }
    
    /**
     * 获取目标管理员手机号列表
     * 包括：超级管理员 + 对应用户所在区域的管理员
     * @param userAreaCode 用户的区域代码
     * @return 管理员手机号列表
     */
    private List<String> getTargetAdminPhones(String userAreaCode) {
        List<String> adminPhones = new ArrayList<>();
        
        // 1. 查询所有超级管理员（role 为 ADMIN）
        List<String> superAdminPhones = adminMapper.selectList(new LambdaQueryWrapper<Admin>()
                        .select(Admin::getPhone)
                        .eq(Admin::getRole, UserType.ADMIN))
                .stream()
                .map(Admin::getPhone)
                .toList();
        adminPhones.addAll(superAdminPhones);
        log.debug("超级管理员数量: {}", superAdminPhones.size());
        
        // 2. 如果用户有区域代码，查询该区域的区域管理员（role 为 AREA_ADMIN）
        if (StrUtil.isNotBlank(userAreaCode)) {
            List<String> areaAdminPhones = adminMapper.selectList(new LambdaQueryWrapper<Admin>()
                            .select(Admin::getPhone)
                            .eq(Admin::getRole, UserType.AREA_ADMIN)
                            .eq(Admin::getAreaCode, userAreaCode))
                    .stream()
                    .map(Admin::getPhone)
                    .toList();
            adminPhones.addAll(areaAdminPhones);
            log.debug("区域管理员数量: {}, 区域代码: {}", areaAdminPhones.size(), userAreaCode);
        }
        
        // 去重
        return adminPhones.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 向医院提交意见反馈
     */
    @Override
    public void submitFeedbackToHospital(String hospitalId, MessageSubmitDTO dto) {
        String userPhone = StpUtil.getLoginId().toString();
        List<String> doctors = doctorMapper.selectList(new LambdaQueryWrapper<Doctor>()
                        .select(Doctor::getPhone)
                        .eq(Doctor::getInstitutionId, hospitalId))
                .stream().map(Doctor::getPhone).toList();
        sendFeedbackToUsers(userPhone, doctors, dto);
    }

    /**
     * 发送反馈消息给指定用户列表
     */
    private void sendFeedbackToUsers(String senderPhone, List<String> receivers, MessageSubmitDTO dto) {
        if (receivers == null || receivers.isEmpty()) {
            return;
        }
        String receiverStr = listToString(receivers);
        // 消息持久化
        Message feedback = saveMessage(senderPhone, receiverStr, dto.getTitle(), dto.getContent(), dto.getImages(), MessageTypeEnum.FEEDBACK);
        MessageVO messageVO = getMessageVO(feedback);
        // 发送消息并更新Redis未读数
        for (String phone : receivers) {
            webSocketMessageService.sendToUser(phone, messageVO);
            // Redis未读数+1
            Long newCount = redisService.incr(MessagePrefix.UNREAD_COUNT, phone);
            // 推送未读数
            webSocketMessageService.sendUnreadCount(phone, newCount.intValue());
        }
    }

    private static MessageVO getMessageVO(Message feedback) {
        MessageVO messageVO = new MessageVO();
        BeanUtil.copyProperties(feedback, messageVO);
        messageVO.setPhone(feedback.getSenderId());
        return messageVO;
    }

    /**
     * 保存消息
     */
    private Message saveMessage(String senderPhone, String receiverPhone, String title, String context, List<String> images, MessageTypeEnum messageTypeEnum) {
        Message message = Message.builder()
                .senderId(senderPhone)
                .receiverId(receiverPhone)
                .title(title)
                .content(context)
                .type(messageTypeEnum.getCode())
                .images(listToString(images))
                .isRead(0)
                .build();
        this.save(message);
        return message;
    }
    private Message saveMessage(String senderPhone, String receiverPhone, MessageEnum messageEnum){
        return saveMessage(senderPhone, receiverPhone, messageEnum.getTitle(), messageEnum.getContext(), messageEnum.getImageUrl(), messageEnum.getMessageType());
    }

    @Override
    public List<FileInfo> uploadFeedbackImages(List<MultipartFile> images) {
        List<FileInfo> files = new ArrayList<>();
        for (MultipartFile image : images) {
            files.add(fileStorageService.of(image)
                    .setPlatform(platform)
                    .setPath("feedback/")
                    .upload());
        }
        return files;
    }

    /**
     * 上传通知图片
     */
    @Override
    public List<FileInfo> uploadNotificationImages(List<MultipartFile> images) {
        List<FileInfo> files = new ArrayList<>();
        for (MultipartFile image : images) {
            files.add(fileStorageService.of(image)
                    .setPlatform(platform)
                    .setPath("notification/")
                    .upload());
        }
        return files;
    }

    /**
     * 查询意见反馈
     */
    @Override
    public List<MessageVO> queryFeedback() {
        String userPhone = StpUtil.getLoginId().toString();
        List<Message> messages = this.list(new LambdaQueryWrapper<Message>()
                .eq(Message::getType, MessageTypeEnum.FEEDBACK.getCode())
                .or().eq(Message::getType, MessageTypeEnum.SYSTEM_NOTIFICATION.getCode())
                .like(Message::getReceiverId, userPhone)
                .orderByDesc(Message::getCreatedAt));
        return messages.stream().map(MessageServiceImpl::getMessageVO).toList();
    }

    /**
     * 家长端查看消息
     */
    @Override
    public List<MessageVO> getMessagesForParent() {
        String userPhone = StpUtil.getLoginId().toString();
        List<Message> messages = this.list(new LambdaQueryWrapper<Message>()
                .like(Message::getReceiverId, userPhone)
                .orderByDesc(Message::getCreatedAt));
        return messages.stream().map(MessageServiceImpl::getMessageVO).toList();
    }

    /**
     * 获取未读消息数量
     */
    @Override
    public Integer getUnreadCount() {
        String userPhone = StpUtil.getLoginId().toString();
        Integer redisCount = redisService.get(MessagePrefix.UNREAD_COUNT, userPhone, Integer.class);
        if (redisCount != null) {
            return redisCount;
        }

        long count = this.count(new LambdaQueryWrapper<Message>()
                .eq(Message::getIsRead, 0)
                .like(Message::getReceiverId, userPhone));
        int dbCount = (int) count;
        redisService.set(MessagePrefix.UNREAD_COUNT, userPhone, dbCount);
        return dbCount;
    }

    /**
     * 标记消息已读
     */
    @Override
    public void markAsRead(String messageId) {
        Message message = this.getById(messageId);
        if (message != null && message.getIsRead() == 0) {
            message.setIsRead(1);
            message.setReadTime(LocalDateTime.now());
            this.updateById(message);
            // Redis未读数-1
            String userPhone = StpUtil.getLoginId().toString();
            Long decr = redisService.decr(MessagePrefix.UNREAD_COUNT, userPhone);
            if (decr < 0) {
                redisService.set(MessagePrefix.UNREAD_COUNT, userPhone, 0);
            }
        }
    }

    /**
     * 用户登录时推送未读消息
     */
    @Override
    public void pushUnreadMessagesOnLogin() {
        String userPhone = StpUtil.getLoginId().toString();
        // 1. 从数据库查询真实未读数
        long count = this.count(new LambdaQueryWrapper<Message>()
                .eq(Message::getIsRead, 0)
                .like(Message::getReceiverId, userPhone));
        int unreadCount = (int) count;
        // 2. 同步到Redis
        redisService.set(MessagePrefix.UNREAD_COUNT, userPhone, unreadCount);
        
        // 3. 推送未读消息数
        webSocketMessageService.sendUnreadCount(userPhone, unreadCount);
        
        // 4. 推送未读消息列表（最近5条）
        List<Message> unreadMessages = this.list(new LambdaQueryWrapper<Message>()
                .eq(Message::getIsRead, 0)
                .like(Message::getReceiverId, userPhone)
                .orderByDesc(Message::getCreatedAt)
                .last("LIMIT 5"));
        for (Message msg : unreadMessages) {
            MessageVO vo = new MessageVO();
            BeanUtil.copyProperties(msg, vo);
            webSocketMessageService.sendToUser(userPhone, vo);
        }
        log.info("用户登录推送未读消息，用户：{}，未读数：{}，推送消息数：{}", 
                userPhone, unreadCount, unreadMessages.size());
    }

    /**
     * 向患者发送取镜提醒
     */
    @Override
    public void sendPickUpRemind(String patientId) {
        String userPhone = StpUtil.getLoginId().toString();
        String studentId = patientMapper.selectById(patientId).getStudentId();
        String phone = studentMapper.selectById(studentId).getPhone();
        Message message = saveMessage(userPhone, phone, MessageEnum.REMIND_GET_EYEGLASS);
        MessageVO messageVO = getMessageVO(message);
        webSocketMessageService.sendToUser(phone, messageVO);
        Long count = redisService.incr(MessagePrefix.UNREAD_COUNT, phone);
        webSocketMessageService.sendUnreadCount(phone, count.intValue());
    }

    /**
     * 医生叫号
     */
    @Override
    public void callPatient(String patientId) {
        String userPhone = StpUtil.getLoginId().toString();
        String studentId = patientMapper.selectById(patientId).getStudentId();
        String phone = studentMapper.selectById(studentId).getPhone();
        Message message = saveMessage(userPhone, phone, MessageEnum.CALL_PATIENT);
        MessageVO messageVO = getMessageVO(message);
        webSocketMessageService.sendToUser(phone, messageVO);
        Long count = redisService.incr(MessagePrefix.UNREAD_COUNT, phone);
        webSocketMessageService.sendUnreadCount(phone, count.intValue());
    }

    /**
     * 异步发送通知
     */
    @Override
    @Async("taskExecutor")
    @Transactional
    public void sendNotification(String phone, String patientId, MessageEnum messageEnum) {
        if (phone == null) {
            // 查询患者家长手机号
            String parentId = patientMapper.selectOne(new LambdaQueryWrapper<Patient>()
                    .select(Patient::getParentId)
                    .eq(Patient::getId, patientId)).getParentId();
            phone = parentMapper.selectOne(new LambdaQueryWrapper<Parent>()
                    .select(Parent::getPhone)
                    .eq(Parent::getId, parentId)).getPhone();
        }
        Message message = saveMessage(null, phone, messageEnum);
        MessageVO messageVO = getMessageVO(message);
        webSocketMessageService.sendToUser(phone, messageVO);
        Long count = redisService.incr(MessagePrefix.UNREAD_COUNT, phone);
        webSocketMessageService.sendUnreadCount(phone, count.intValue());
    }

    /**
     * 向区域用户发送消息
     * 超级管理员（areaCode 为空）：可向所有家长/医生发送
     * 省级管理员（areaCode 后四位为 0000）：可向省内所有市的家长/医生发送
     * 市级管理员（areaCode 后两位为 00）：只能向该市的家长/医生发送
     * 
     * 支持两种模式：
     * 1. 按区域发放：使用 province/city 字段指定区域（仅超级管理员可用）
     * 2. 按管理员辖区发放：非超级管理员自动使用自己的 areaCode
     */
    @Override
    public void sendToAreaUsers(MessageSubmitDTO messageSubmitDTO) {
        String adminPhone = StpUtil.getLoginIdAsString();
            
        // 查询当前管理员的区域代码
        Admin admin = adminMapper.selectOne(new LambdaQueryWrapper<Admin>()
                .eq(Admin::getPhone, adminPhone)
                .select(Admin::getAreaCode));
            
        String areaCode = (admin != null) ? admin.getAreaCode() : null;
        boolean isSuperAdmin = (areaCode == null || areaCode.trim().isEmpty());
            
        List<String> phoneList = new ArrayList<>();
            
        // 按区域发放通知
        // 如果使用了 province/city 字段，仅超级管理员可用
        if ((messageSubmitDTO.getProvince() != null || messageSubmitDTO.getCity() != null) && !isSuperAdmin) {
            log.warn("非超级管理员尝试使用 province/city 字段，已忽略。管理员手机号={}", adminPhone);
        }
            
        // 确定查询条件
        String queryProvince = messageSubmitDTO.getProvince();
        String queryCity = messageSubmitDTO.getCity();
            
        // 如果没有指定 province/city，则使用管理员的 areaCode
        if (queryProvince == null && queryCity == null) {
            if (!isSuperAdmin) {
                // 非超级管理员使用自己的 areaCode
                if (isProvinceLevel(areaCode)) {
                    queryProvince = areaCode.substring(0, 2);
                } else {
                    queryCity = areaCode;
                }
            }
        }
            
        // 查询家长手机号
        phoneList.addAll(queryUserPhonesByAreaAndRole(queryProvince, queryCity, UserType.PARENT));
            
        // 如果需要同时给医生发送
        if (Boolean.TRUE.equals(messageSubmitDTO.getToDoctor())) {
            List<String> doctorPhones = queryUserPhonesByAreaAndRole(queryProvince, queryCity, UserType.DOCTOR);
            phoneList.addAll(doctorPhones);
            log.info("同时发送给区域内医生，医生数量：{}", doctorPhones.size());
        }
            
        if (phoneList.isEmpty()) {
            log.info("没有符合条件的用户，取消发送");
            return;
        }
            
        log.info("准备发送通知给 {} 位用户", phoneList.size());
        applicationContext.getBean(MessageService.class).sendNotificationToUsers(phoneList, messageSubmitDTO);
    }

    /**
     * 根据区域和角色查询用户手机号
     * @param province 省份代码（超级管理员指定）
     * @param city 城市代码（超级管理员指定）
     * @param role 用户角色
     */
    private List<String> queryUserPhonesByAreaAndRole(String province, String city, String role) {
        if (province != null && !province.trim().isEmpty()) {
            // 指定了省份，匹配该省下的所有用户
            log.info("查询{}: 省份代码={}", role, province);
            return userMapper.selectList(new LambdaQueryWrapper<User>()
                    .select(User::getPhone)
                    .likeRight(User::getAreaCode, province.substring(0, 2))
                    .eq(User::getRole, role))
                    .stream()
                    .map(User::getPhone)
                    .toList();
        } else if (city != null && !city.trim().isEmpty()) {
            // 指定了城市，精确匹配该城市
            log.info("查询{}: 城市代码={}", role, city);
            return userMapper.selectList(new LambdaQueryWrapper<User>()
                    .select(User::getPhone)
                    .eq(User::getAreaCode, city)
                    .eq(User::getRole, role))
                    .stream()
                    .map(User::getPhone)
                    .toList();
        } else {
            // 没有指定区域，查询所有
            log.info("查询所有{}");
            return userMapper.selectList(new LambdaQueryWrapper<User>()
                    .select(User::getPhone)
                    .eq(User::getRole, role))
                    .stream()
                    .map(User::getPhone)
                    .toList();
        }
    }

    /**
     * 判断是否为省级区域代码
     * 省级代码特征：后四位为0000，如 510000（四川省）
     * 市级代码特征：后两位为00，如 510100（成都市）
     */
    private boolean isProvinceLevel(String areaCode) {
        if (areaCode == null || areaCode.length() != 6) {
            return false;
        }
        return areaCode.endsWith("0000");
    }

    /**
     * 管理员异步发送
     */
    @Async("taskExecutor")
    @Override
    public void sendNotificationToUsers(List<String> phoneList, MessageSubmitDTO messageSubmitDTO) {
        for (String phone : phoneList) {
            // 管理员消息不设置发送者手机号
            Message message = saveMessage(null, phone, messageSubmitDTO.getTitle(), messageSubmitDTO.getContent(), messageSubmitDTO.getImages(), MessageTypeEnum.SYSTEM_NOTIFICATION);
            MessageVO messageVO = getMessageVO(message);
            webSocketMessageService.sendToUser(phone, messageVO);
            Long count = redisService.incr(MessagePrefix.UNREAD_COUNT, phone);
            webSocketMessageService.sendUnreadCount(phone, count.intValue());
        }
    }
    


    /**
     * 家长端标记所有消息已读
     */
    @Override
    public void markAllAsReadForParent() {
        String userPhone = StpUtil.getLoginId().toString();
        this.update(new LambdaUpdateWrapper<Message>()
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1)
                .set(Message::getReadTime, LocalDateTime.now())
                .like(Message::getReceiverId, userPhone));
        // Redis未读数清零
        redisService.set(MessagePrefix.UNREAD_COUNT, userPhone, 0);
        // websocket推送
        webSocketMessageService.sendUnreadCount(userPhone, 0);
    }

    /**
     * 将电话集合转为字符串
     */
    private String listToString(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(",", list);
    }

    /**
     * 发送站内通知给用户（同步微信通知时使用）
     */
    @Override
    public void sendInAppNotification(String phone, String title, String content) {
        try {
            Message message = saveMessage(null, phone, title, content, null, MessageTypeEnum.SYSTEM_NOTIFICATION);
            MessageVO messageVO = getMessageVO(message);
            webSocketMessageService.sendToUser(phone, messageVO);
            Long count = redisService.incr(MessagePrefix.UNREAD_COUNT, phone);
            webSocketMessageService.sendUnreadCount(phone, count.intValue());
            log.info("站内通知发送成功，phone={}, title={}", phone, title);
        } catch (Exception e) {
            log.error("发送站内通知失败，phone={}", phone, e);
        }
    }
}




