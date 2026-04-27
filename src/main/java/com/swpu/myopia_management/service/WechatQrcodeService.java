package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.model.dto.WechatQrcodeDTO;
import com.swpu.myopia_management.model.vo.WechatQrcodeVO;

import java.util.List;

/**
 * 咨询企微二维码服务接口
 */
public interface WechatQrcodeService {
    
    /**
     * 分页查询企微二维码列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param areaCode 区域代码（可选）
     * @return 分页结果
     */
    Page<WechatQrcodeVO> pageList(Integer pageNum, Integer pageSize, String areaCode);
    
    /**
     * 获取所有启用的企微二维码列表
     * @return 二维码列表
     */
    List<WechatQrcodeVO> getAllEnabled();
    
    /**
     * 根据区域代码获取二维码
     * @param areaCode 区域代码
     * @return 二维码信息，不存在返回 null
     */
    WechatQrcodeVO getByAreaCode(String areaCode);
    
    /**
     * 根据 ID 获取二维码详情
     * @param id 二维码 ID
     * @return 二维码信息
     */
    WechatQrcodeVO getById(String id);
    
    /**
     * 检查区域代码是否已存在（排除当前 ID）
     * @param areaCode 区域代码
     * @param excludeId 排除的 ID
     * @return true-已存在，false-不存在
     */
    boolean existsByAreaCode(String areaCode, String excludeId);
    
    /**
     * 创建企微二维码
     * @param dto 二维码 DTO
     * @return 创建的二维码 ID
     */
    String create(WechatQrcodeDTO dto);
    
    /**
     * 更新企微二维码
     * @param dto 二维码 DTO
     */
    void update(WechatQrcodeDTO dto);
    
    /**
     * 删除企微二维码
     * @param id 二维码 ID
     */
    void delete(String id);
    
    /**
     * 批量删除企微二维码
     * @param ids 二维码 ID 列表
     */
    void batchDelete(List<String> ids);
}
