package com.swpu.myopia_management.service;

import java.util.List;
import java.util.Map;

/**
 * 微信服务号服务接口
 * 提供模板消息推送、订阅消息推送等功能
 */
public interface IWeChatOfficialAccountService {
    
    /**
     * 模板消息数据项
     */
    class TemplateDataItem {
        private String value;
        private String color;
        
        public TemplateDataItem() {}
        
        public TemplateDataItem(String value) {
            this.value = value;
            this.color = "#173177"; // 默认颜色
        }
        
        public TemplateDataItem(String value, String color) {
            this.value = value;
            this.color = color;
        }
        
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
        public String getColor() { return color; }
        public void setColor(String color) { this.color = color; }
    }
    
    /**
     * 获取微信服务号 Access Token（带缓存）
     * @return access_token
     */
    String getAccessToken();
    
    /**
     * 发送模板消息
     * @param openId 接收者 openid
     * @param templateId 模板 ID
     * @param url 点击消息跳转的 URL（可为空）
     * @param data 模板数据
     * @return 消息 ID
     */
    String sendTemplateMessage(String openId, String templateId, String url, 
                              Map<String, TemplateDataItem> data);
    
    /**
     * 批量发送模板消息
     * @param openIds 接收者 openid 列表
     * @param templateId 模板 ID
     * @param url 点击消息跳转的 URL（可为空）
     * @param data 模板数据
     * @return 成功发送数量
     */
    int batchSendTemplateMessage(List<String> openIds, String templateId, String url, 
                                Map<String, TemplateDataItem> data);
}
