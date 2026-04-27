package com.swpu.myopia_management.service;

import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.model.dto.MessageSubmitDTO;
import com.swpu.myopia_management.model.entity.Message;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.vo.MessageVO;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface MessageService extends IService<Message> {
    /**
     * 向管理员提交意见反馈
     */
    void submitFeedbackToAdmin(MessageSubmitDTO dto);

    /**
     * 向医院发送消息
     */
    void submitFeedbackToHospital(String hospitalId, MessageSubmitDTO dto);

    /**
     * 上传反馈图片
     *
     * @param images 反馈图片（可一次性上传多张）
     * @return 上传成功后的图片 URL 列表
     */
    List<FileInfo> uploadFeedbackImages(List<MultipartFile> images);
    
    /**
     * 上传通知图片
     *
     * @param images 通知图片（可一次性上传多张）
     * @return 上传成功后的图片 URL 列表
     */
    List<FileInfo> uploadNotificationImages(List<MultipartFile> images);

    /**
     * 查询意见反馈列表
     */
    List<MessageVO> queryFeedback();

    /**
     * 获取未读消息数量
     */
    Integer getUnreadCount();

    /**
     * 标记消息已读
     */
    void markAsRead(String messageId);

    /**
     * 用户登录时推送未读消息
     */
    void pushUnreadMessagesOnLogin();

    /**
     * 发送取镜提醒
     */
    void sendPickUpRemind(String patientId);

    /**
     * 医生叫号
     */
    void callPatient(String patientId);

    /**
     * 异步发送通知
     * @param phone 用户手机号
     * @param patientId 患者ID
     * @param messageEnum 消息枚举（用于确定消息内容）
     */
    void sendNotification(String phone, String patientId, MessageEnum messageEnum);

    /**
     * 家长端查看消息
     */
    List<MessageVO> getMessagesForParent();

    /**
     * 管理员发送通知
     */
    void sendToAreaUsers(MessageSubmitDTO messageSubmitDTO);


    void sendNotificationToUsers(List<String> phoneList, MessageSubmitDTO messageSubmitDTO);

    void markAllAsReadForParent();

    /**
     * 发送站内通知给用户（同步微信通知时使用）
     * @param phone 用户手机号
     * @param title 通知标题
     * @param content 通知内容
     */
    void sendInAppNotification(String phone, String title, String content);
}
