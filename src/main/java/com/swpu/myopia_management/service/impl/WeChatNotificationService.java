package com.swpu.myopia_management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swpu.myopia_management.config.WeChatConfig;
import com.swpu.myopia_management.constant.UserType;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.mapper.ParentMapper;
import com.swpu.myopia_management.mapper.UserMapper;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.User;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import com.swpu.myopia_management.service.IWeChatOfficialAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 微信服务号通知业务服务实现类
 * 提供预约成功通知、进组通知、管理员群发消息等业务功能
 * 所有微信通知都会同步发送站内通知
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeChatNotificationService implements IWeChatNotificationService {
    
    private final WeChatConfig weChatConfig;
    private final IWeChatOfficialAccountService officialAccountService;
    private final UserMapper userMapper;
    private final PatientMapper patientMapper;
    private final ParentMapper parentMapper;
    
    /**
     * 发送预约成功通知（自动触发）
     * 预约创建成功后，自动发送通知给患者家长
     * 使用专用模板：预约成功通知（模板ID: b-ukM_9o3QzvVCzZKt9znqjdd6WXvW9Bz2kasKuDjrE）
     * 同步发送站内通知
     * 
     * @param patientId 患者ID
     * @param patientName 患者姓名
     * @param institutionName 医院/机构名称
     * @param appointmentType 预约类型（1-常规检查，2-视功能训练）
     * @param appointmentDate 预约日期
     * @param timeSlotDesc 时间段描述
     * @return 消息ID
     */
    @Override
    public String sendReservationSuccessNotification(String patientId, String patientName, 
                                                      String institutionName, Integer appointmentType, 
                                                      String appointmentDate, String timeSlotDesc) {
        // 检查是否启用推送
        if (!Boolean.TRUE.equals(weChatConfig.getEnableOfficialPush())) {
            log.info("微信服务号推送未启用，跳过预约通知");
            return null;
        }
        
        // 检查专用模板ID是否配置
        if (StrUtil.isBlank(weChatConfig.getReservationTemplateId())) {
            log.warn("预约成功通知专用模板ID未配置，跳过通知发送");
            return null;
        }
        
        try {
            // 获取患者家长的OpenID和手机号
            String openId = getPatientParentOpenId(patientId);
            String parentPhone = getPatientParentPhone(patientId);
            
            if (StrUtil.isBlank(openId)) {
                log.warn("患者 {} 的家长未绑定微信服务号，跳过微信通知", patientId);
            } else {
                // 构建预约类型文本
                String appointmentTypeText = (appointmentType == 1 ? "常规检查" : "视功能训练");
                
                // 构建专用模板消息数据
                // 模板字段：预约类型({{phrase17.DATA}})、预约医院({{thing90.DATA}})、学生姓名({{thing39.DATA}})、预约时段({{time62.DATA}})
                Map<String, IWeChatOfficialAccountService.TemplateDataItem> data = new HashMap<>();
                data.put("phrase17", new IWeChatOfficialAccountService.TemplateDataItem(appointmentTypeText));
                data.put("thing90", new IWeChatOfficialAccountService.TemplateDataItem(institutionName));
                data.put("thing39", new IWeChatOfficialAccountService.TemplateDataItem(patientName));
                data.put("time62", new IWeChatOfficialAccountService.TemplateDataItem(appointmentDate + " " + timeSlotDesc));
                
                // 使用专用模板发送消息
                String msgId = officialAccountService.sendTemplateMessage(
                        openId, 
                        weChatConfig.getReservationTemplateId(), 
                        weChatConfig.getMessageJumpUrl(), 
                        data
                );
                
                log.info("预约成功微信通知发送成功，患者ID={}, 消息ID={}", patientId, msgId);
            }
            
            return "success";
            
        } catch (Exception e) {
            log.error("发送预约成功通知失败，患者ID={}", patientId, e);
            // 不抛出异常，避免影响预约主流程
            return null;
        }
    }
    
    /**
     * 发送进组通知（自动触发）
     * 患者被分配到研究分组时，自动发送通知给家长
     * 同步发送站内通知
     * 
     * @param patientId 患者ID
     * @param patientName 患者姓名
     * @param groupName 分组名称
     * @return 消息ID
     */
    @Override
    public String sendJoinGroupNotification(String patientId, String patientName, String groupName) {
        // 检查是否启用推送
        if (!Boolean.TRUE.equals(weChatConfig.getEnableOfficialPush())) {
            log.info("微信服务号推送未启用，跳过进组通知");
            return null;
        }
        
        // 检查模板ID是否配置
        if (StrUtil.isBlank(weChatConfig.getTemplateId())) {
            log.warn("模板ID未配置，跳过通知发送");
            return null;
        }
        
        try {
            // 获取患者家长的OpenID和手机号
            String openId = getPatientParentOpenId(patientId);
            String parentPhone = getPatientParentPhone(patientId);
            
            if (StrUtil.isBlank(openId)) {
                log.warn("患者 {} 的家长未绑定微信服务号，跳过微信通知", patientId);
            } else {
                // 构建模板消息数据（使用通用模板）
                Map<String, IWeChatOfficialAccountService.TemplateDataItem> data = new HashMap<>();
                data.put("title", new IWeChatOfficialAccountService.TemplateDataItem("研究分组通知"));
                data.put("notice_type", new IWeChatOfficialAccountService.TemplateDataItem("患者分组信息更新"));
                data.put("send_time", new IWeChatOfficialAccountService.TemplateDataItem(
                        java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
                data.put("content", new IWeChatOfficialAccountService.TemplateDataItem(
                        "患者【" + patientName + "】已成功加入【" + groupName + "】"));
                data.put("remark", new IWeChatOfficialAccountService.TemplateDataItem("请按照分组要求完成后续检查和治疗"));
                
                // 发送模板消息
                String msgId = officialAccountService.sendTemplateMessage(
                        openId, 
                        weChatConfig.getTemplateId(), 
                        weChatConfig.getMessageJumpUrl(), 
                        data
                );
                
                log.info("进组微信通知发送成功，患者ID={}, 消息ID={}", patientId, msgId);
            }
            
            return "success";
            
        } catch (Exception e) {
            log.error("发送进组通知失败，患者ID={}", patientId, e);
            return null;
        }
    }
    
    /**
     * 管理员群发消息（主动触发）
     * 管理员主动发送消息给指定区域的所有用户或所有用户
     * 
     * @param senderPhone 发送者手机号
     * @param title 消息标题
     * @param content 消息内容
     * @param targetAreaCode 目标区域代码（为空则发送给所有用户）
     * @param userType 目标用户类型（PARENT-家长，ALL-所有用户）
     * @return 成功发送数量
     */
    @Override
    public int sendBroadcastMessage(String senderPhone, String title, String content, 
                                     String targetAreaCode, String userType) {
        // 检查是否启用推送
        if (!Boolean.TRUE.equals(weChatConfig.getEnableOfficialPush())) {
            log.info("微信服务号推送未启用，跳过群发消息");
            return 0;
        }
        
        // 检查模板ID是否配置
        if (StrUtil.isBlank(weChatConfig.getTemplateId())) {
            log.warn("模板ID未配置，跳过群发消息");
            return 0;
        }
        
        try {
            // 查询目标用户列表
            List<User> targetUsers = queryTargetUsers(senderPhone, targetAreaCode, userType);
            
            if (targetUsers.isEmpty()) {
                log.warn("未找到符合条件的目标用户，senderPhone={}, areaCode={}, userType={}", 
                        senderPhone, targetAreaCode, userType);
                return 0;
            }
            
            // 提取OpenID列表
            List<String> openIds = targetUsers.stream()
                    .map(User::getWechatOpenId)
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .toList();
            
            if (openIds.isEmpty()) {
                log.warn("目标用户中未找到已绑定微信服务号的用户");
                return 0;
            }
            
            // 构建模板消息数据（使用通用模板）
            Map<String, IWeChatOfficialAccountService.TemplateDataItem> data = new HashMap<>();
            data.put("title", new IWeChatOfficialAccountService.TemplateDataItem(title));
            data.put("send_time", new IWeChatOfficialAccountService.TemplateDataItem(
                    java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            data.put("content", new IWeChatOfficialAccountService.TemplateDataItem(content));
            data.put("remark", new IWeChatOfficialAccountService.TemplateDataItem("【平台管理员通知】"));
            
            // 批量发送模板消息
            int successCount = officialAccountService.batchSendTemplateMessage(
                    openIds, 
                    weChatConfig.getTemplateId(), 
                    weChatConfig.getMessageJumpUrl(), 
                    data
            );
            
            log.info("管理员群发消息完成，发送者={}, 目标用户数={}, 成功数={}", 
                    senderPhone, openIds.size(), successCount);
            return successCount;
            
        } catch (Exception e) {
            log.error("管理员群发消息失败", e);
            throw new BusinessException("群发消息失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询目标用户列表
     * 
     * @param senderPhone 发送者手机号（用于验证权限）
     * @param targetAreaCode 目标区域代码
     * @param userType 目标用户类型
     * @return 目标用户列表
     */
    private List<User> queryTargetUsers(String senderPhone, String targetAreaCode, String userType) {
        // 获取发送者信息，验证权限
        User sender = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, senderPhone));
        
        if (sender == null) {
            throw new BusinessException("发送者不存在");
        }
        
        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        // 根据用户类型过滤
        if (UserType.PARENT.equals(userType)) {
            queryWrapper.eq(User::getRole, UserType.PARENT);
        } else if (StrUtil.isNotBlank(userType) && !"ALL".equals(userType)) {
            queryWrapper.eq(User::getRole, userType);
        }
        
        // 区域管理员只能向其管理的区域发送通知
        if (UserType.AREA_ADMIN.equals(sender.getRole())) {
            if (StrUtil.isBlank(sender.getAreaCode())) {
                throw new BusinessException("区域管理员未配置管理区域");
            }
            // 如果指定了目标区域，需要验证是否在其管理范围内
            if (StrUtil.isNotBlank(targetAreaCode)) {
                if (!targetAreaCode.startsWith(sender.getAreaCode().substring(0, 2))) {
                    throw new BusinessException("无权向该区域发送通知");
                }
                queryWrapper.eq(User::getAreaCode, targetAreaCode);
            } else {
                // 未指定目标区域，发送给该管理员管理的所有区域
                queryWrapper.likeRight(User::getAreaCode, sender.getAreaCode().substring(0, 2));
            }
        } else if (UserType.ADMIN.equals(sender.getRole())) {
            // 系统管理员可以发送给所有用户或指定区域
            if (StrUtil.isNotBlank(targetAreaCode)) {
                queryWrapper.eq(User::getAreaCode, targetAreaCode);
            }
        } else {
            throw new BusinessException("无权发送群消息");
        }
        
        return userMapper.selectList(queryWrapper);
    }
    
    /**
     * 根据患者ID获取家长的OpenID
     * 
     * @param patientId 患者ID
     * @return 家长的微信OpenID
     */
    private String getPatientParentOpenId(String patientId) {
        try {
            // 1. 通过患者ID查询患者信息，获取parentId
            Patient patient = patientMapper.selectById(patientId);
            if (patient == null || patient.getParentId() == null) {
                log.warn("患者不存在或未绑定家长，patientId={}", patientId);
                return null;
            }
            
            // 2. 通过parentId查询家长信息，获取手机号
            com.swpu.myopia_management.model.entity.Parent parent = parentMapper.selectById(patient.getParentId());
            if (parent == null || parent.getPhone() == null) {
                log.warn("家长不存在或未绑定手机号，parentId={}", patient.getParentId());
                return null;
            }
            
            // 3. 通过手机号查询用户信息，获取OpenID
            User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, parent.getPhone())
                    .eq(User::getRole, UserType.PARENT)
                    .last("LIMIT 1"));
            
            if (user == null || user.getWechatOpenId() == null) {
                log.warn("用户不存在或未绑定微信服务号，phone={}", parent.getPhone());
                return null;
            }
            
            return user.getWechatOpenId();
            
        } catch (Exception e) {
            log.error("获取患者家长OpenID失败，patientId={}", patientId, e);
            return null;
        }
    }
    
    /**
     * 根据手机号列表发送微信通知（仅发送微信通知，站内通知由调用方负责）
     * 
     * @param phoneList 目标用户手机号列表
     * @param title 消息标题
     * @param content 消息内容
     * @return 成功发送数量
     */
    @Override
    public int sendNotificationByPhones(List<String> phoneList, String title, String content) {
        // 检查是否启用推送
        if (!Boolean.TRUE.equals(weChatConfig.getEnableOfficialPush())) {
            log.info("微信服务号推送未启用，跳过通知发送");
            return 0;
        }
        
        // 检查模板ID是否配置
        if (StrUtil.isBlank(weChatConfig.getTemplateId())) {
            log.warn("模板ID未配置，跳过通知发送");
            return 0;
        }
        
        if (phoneList == null || phoneList.isEmpty()) {
            log.warn("手机号列表为空，跳过通知发送");
            return 0;
        }
        
        try {
            // 通过手机号查询用户的OpenID
            List<String> openIds = userMapper.selectList(new LambdaQueryWrapper<User>()
                    .select(User::getWechatOpenId)
                    .in(User::getPhone, phoneList)
                    .isNotNull(User::getWechatOpenId))
                    .stream()
                    .map(User::getWechatOpenId)
                    .filter(StrUtil::isNotBlank)
                    .distinct()
                    .toList();
            
            int weChatSuccessCount = 0;
            if (openIds.isEmpty()) {
                log.warn("未找到已绑定微信服务号的用户");
            } else {
                // 构建模板消息数据（使用通用模板）
                Map<String, IWeChatOfficialAccountService.TemplateDataItem> data = new HashMap<>();
                data.put("title", new IWeChatOfficialAccountService.TemplateDataItem(title));
                data.put("notice_type", new IWeChatOfficialAccountService.TemplateDataItem("管理员通知"));
                data.put("send_time", new IWeChatOfficialAccountService.TemplateDataItem(
                        java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
                data.put("content", new IWeChatOfficialAccountService.TemplateDataItem(content));
                data.put("remark", new IWeChatOfficialAccountService.TemplateDataItem("【平台管理员通知】"));
                
                // 批量发送模板消息
                weChatSuccessCount = officialAccountService.batchSendTemplateMessage(
                        openIds, 
                        weChatConfig.getTemplateId(), 
                        weChatConfig.getMessageJumpUrl(), 
                        data
                );
                
                log.info("微信通知发送完成，目标用户数={}, 成功数={}", openIds.size(), weChatSuccessCount);
            }
            
            return weChatSuccessCount;
            
        } catch (Exception e) {
            log.error("发送微信通知失败", e);
            throw new BusinessException("发送微信通知失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据患者ID获取家长的手机号
     * 
     * @param patientId 患者ID
     * @return 家长的手机号
     */
    private String getPatientParentPhone(String patientId) {
        try {
            // 1. 通过患者ID查询患者信息，获取parentId
            Patient patient = patientMapper.selectById(patientId);
            if (patient == null || patient.getParentId() == null) {
                log.warn("患者不存在或未绑定家长，patientId={}", patientId);
                return null;
            }
            
            // 2. 通过parentId查询家长信息，获取手机号
            com.swpu.myopia_management.model.entity.Parent parent = parentMapper.selectById(patient.getParentId());
            if (parent == null || parent.getPhone() == null) {
                log.warn("家长不存在或未绑定手机号，parentId={}", patient.getParentId());
                return null;
            }
            
            return parent.getPhone();
            
        } catch (Exception e) {
            log.error("获取患者家长手机号失败，patientId={}", patientId, e);
            return null;
        }
    }
}
