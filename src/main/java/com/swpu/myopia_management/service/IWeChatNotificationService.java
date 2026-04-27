package com.swpu.myopia_management.service;

/**
 * 微信服务号通知业务服务接口
 * 提供预约成功通知、进组通知、管理员群发消息等业务功能
 */
public interface IWeChatNotificationService {
    
    /**
     * 发送预约成功通知（自动触发）
     * 预约创建成功后，自动发送通知给患者家长
     * 
     * @param patientId 患者ID
     * @param patientName 患者姓名
     * @param institutionName 医院/机构名称
     * @param appointmentType 预约类型（1-常规检查，2-视功能训练）
     * @param appointmentDate 预约日期
     * @param timeSlotDesc 时间段描述
     * @return 消息ID
     */
    String sendReservationSuccessNotification(String patientId, String patientName, 
                                               String institutionName, Integer appointmentType, 
                                               String appointmentDate, String timeSlotDesc);
    
    /**
     * 发送进组通知（自动触发）
     * 患者被分配到研究分组时，自动发送通知给家长
     * 
     * @param patientId 患者ID
     * @param patientName 患者姓名
     * @param groupName 分组名称
     * @return 消息ID
     */
    String sendJoinGroupNotification(String patientId, String patientName, String groupName);
    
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
    int sendBroadcastMessage(String senderPhone, String title, String content, 
                              String targetAreaCode, String userType);
    
    /**
     * 根据手机号列表发送微信通知（用于集成到其他业务场景）
     * 
     * @param phoneList 目标用户手机号列表
     * @param title 消息标题
     * @param content 消息内容
     * @return 成功发送数量
     */
    int sendNotificationByPhones(java.util.List<String> phoneList, String title, String content);
}
