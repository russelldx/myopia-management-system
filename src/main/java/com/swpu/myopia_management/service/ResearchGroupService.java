package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.model.dto.ResearchGroupDTO;
import com.swpu.myopia_management.model.vo.ResearchGroupVO;

import java.util.List;

/**
 * 研究分组服务接口
 */
public interface ResearchGroupService {
    
    /**
     * 获取所有研究分组
     * @return 研究分组列表
     */
    List<ResearchGroupVO> getAllGroups();
    
    /**
     * 分页查询研究分组
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @return 研究分组分页列表
     */
    Page<ResearchGroupVO> pageGroups(Integer pageNum, Integer pageSize);
    
    /**
     * 创建研究分组
     * @param dto 研究分组 DTO
     * @return 创建的分组 ID
     */
    String createGroup(ResearchGroupDTO dto);
    
    /**
     * 更新研究分组
     * @param dto 研究分组 DTO
     */
    void updateGroup(ResearchGroupDTO dto);
    
    /**
     * 删除研究分组
     * @param id 分组 ID
     */
    void deleteGroup(String id);
}
