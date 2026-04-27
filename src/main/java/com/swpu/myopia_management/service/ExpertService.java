package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swpu.myopia_management.model.dto.ExpertCreateDTO;
import com.swpu.myopia_management.model.dto.ExpertQueryDTO;
import com.swpu.myopia_management.model.dto.ExpertUpdateDTO;
import com.swpu.myopia_management.model.vo.ExpertVO;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.web.multipart.MultipartFile;

/**
 * 专家风采服务接口
 */
public interface ExpertService {

    /**
     * 创建专家风采记录
     *
     * @param createDTO 创建请求 DTO
     * @return 专家 ID
     */
    String createExpert(ExpertCreateDTO createDTO);

    /**
     * 更新专家风采记录
     *
     * @param updateDTO 更新请求 DTO
     * @return 更新结果
     */
    String updateExpert(ExpertUpdateDTO updateDTO);

    /**
     * 删除专家风采记录
     * @param expertId 专家 ID
     * @return 删除结果
     */
    String deleteExpert(String expertId);

    /**
     * 批量删除专家风采记录
     * @param expertIds 专家 ID列表
     * @return 删除结果
     */
    String batchDeleteExperts(java.util.List<String> expertIds);

    /**
     * 分页查询专家风采
     * @param queryDTO 查询条件
     * @return 专家分页结果
     */
    IPage<ExpertVO> getExpertPage(ExpertQueryDTO queryDTO);

    /**
     * 根据 ID 获取专家详情
     * @param expertId 专家 ID
     * @return 专家详情
     */
    ExpertVO getExpertById(String expertId);

    /**
     * 上传专家图片到 OSS
     *
     * @param image 图片文件
     * @param id
     * @return 上传后的文件信息（包含 URL）
     */
    FileInfo uploadImageForExpert(MultipartFile image, String id);
}
