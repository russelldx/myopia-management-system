package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.WechatQrcode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 咨询企微二维码 Mapper
 */
@Mapper
public interface WechatQrcodeMapper extends BaseMapper<WechatQrcode> {
}
