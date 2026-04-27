package com.swpu.myopia_management.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 咨询企微二维码实体类
 */
@Data
@TableName("wechat_qrcode")
public class WechatQrcode implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键 ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    
    /**
     * 二维码 URL（OSS 地址）
     */
    private String qrcodeUrl;
    
    /**
     * 区域代码列表（逗号分隔的 6 位行政区划代码）
     */
    private String areaCodes;
    
    /**
     * 区域名称列表（逗号分隔）
     */
    private String areaNames;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
