package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.AddServiceTypeDTO;
import com.swpu.myopia_management.model.dto.UpdateServiceTypeDTO;
import com.swpu.myopia_management.model.entity.Gift;
import com.swpu.myopia_management.model.vo.ServiceTypeVO;
import com.swpu.myopia_management.model.vo.PatientServiceTypeVO;
import com.swpu.myopia_management.model.vo.AreaPatientWithGroupVO;

import java.util.List;

/**
 * 公益礼包表服务接口
 */
public interface GiftService extends IService<Gift> {

    /**
     * 添加公益礼包
     *
     * @param dto 添加公益礼包的DTO对象
     * @return 添加的公益礼包的id
     */
    Long addGift(AddServiceTypeDTO dto);

    /**
     * 分页查询服务类型列表
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param groupId   分组ID（可选，为null时查询全部）
     * @return 服务类型分页列表
     */
    Page<ServiceTypeVO> pageServiceTypes(Integer pageNum, Integer pageSize, String groupId);

    /**
     * 根据ID查询服务类型
     *
     * @param id 服务类型ID
     * @return 服务类型详情
     */
    ServiceTypeVO getServiceTypeById(Long id);

    /**
     * 修改服务类型
     *
     * @param dto 修改服务类型DTO
     */
    void updateServiceType(UpdateServiceTypeDTO dto);

    /**
     * 禁用/启用服务类型
     *
     * @param id     服务类型ID
     * @param status 状态（0-禁用，1-启用）
     */
    void updateStatus(Long id, Integer status);

    /**
     * 删除服务类型
     *
     * @param id 服务类型ID
     */
    void deleteServiceType(Long id);

    /**
     * 批量删除服务类型
     *
     * @param ids 服务类型ID集合
     */
    void batchDeleteServiceTypes(List<Long> ids);

    /**
     * 根据患者ID获取可领取服务类型列表（医生/区域管理端使用，包含是否已发放标记）
     * @param patientId 患者ID
     * @return 服务类型列表（含是否已发放标记）
     */
    List<PatientServiceTypeVO> getPatientServiceTypes(String patientId);

    /**
     * 管理员按区域分页查询患者列表（含研究分组）
     * @param areaCode 区域代码（null表示超级管理员查看全部）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 患者分页列表（含分组名称）
     */
    com.baomidou.mybatisplus.core.metadata.IPage<AreaPatientWithGroupVO> getPatientListByArea(String areaCode, int pageNum, int pageSize);
}
