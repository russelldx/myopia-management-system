package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.InstitutionDTO;
import com.swpu.myopia_management.model.dto.InstitutionPageQueryDTO;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.vo.InstitutionPageVO;

/**
 * 机构表（学校和医院）服务接口
 */
public interface InstitutionService extends IService<Institution> {

    /**
     * 分页查询机构
     *
     * @param queryDTO 查询条件
     * @return 机构分页结果
     */
    IPage<InstitutionPageVO> getInstitutionPage(InstitutionPageQueryDTO queryDTO);

    /**
     * 添加机构
     *
     * @param institutionDTO 机构DTO
     * @return 添加结果
     */
    String addInstitution(InstitutionDTO institutionDTO);

    /**
     * 更新机构
     *
     * @param institutionDTO 机构DTO
     * @return 更新结果
     */
    String updateInstitution(InstitutionDTO institutionDTO);

    /**
     * 删除机构
     *
     * @param id 机构ID
     * @return 删除结果
     */
    String deleteInstitution(String id);

    /**
     * 批量删除机构
     *
     * @param ids 机构ID列表
     * @return 删除结果
     */
    String batchDeleteInstitutions(java.util.List<String> ids);

    /**
     * 分页查询所有机构（支持按区域代码筛选）
     *
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param areaCode 区域代码（可选，用于筛选）
     * @return 机构分页结果
     */
    IPage<Institution> getAllInstitutionsPage(Integer pageNum, Integer pageSize, String areaCode);
}