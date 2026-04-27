package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.NumberSourceAddRequestDTO;
import com.swpu.myopia_management.model.dto.NumberSourceBatchDeleteDTO;
import com.swpu.myopia_management.model.dto.NumberSourceDeleteDTO;
import com.swpu.myopia_management.model.dto.NumberSourceListRequestDTO;
import com.swpu.myopia_management.model.entity.ScheduleRelease;
import com.swpu.myopia_management.model.vo.NumberSourceVO;

import java.util.List;

public interface NumberSourceService extends IService<ScheduleRelease> {
    /**
     * 添加号源
     *
     * @param numberSourceAddRequestDTO 号源添加请求DTO
     */
    void addNumberSource(NumberSourceAddRequestDTO numberSourceAddRequestDTO);

     /**
      * 查询号源列表
      *
      * @param numberSourceListRequestDTO 号源查询请求DTO
      * @return 号源列表
      */
    List<NumberSourceVO> list(NumberSourceListRequestDTO numberSourceListRequestDTO);

    /**
     * 删除号源
     * @param numberSourceDeleteDTO 号源删除DTO
     */
    void deleteNumberSource(NumberSourceDeleteDTO numberSourceDeleteDTO);

    /**
     * 批量删除号源
     * @param batchDeleteDTO 批量删除DTO
     */
    void deleteBatchByIds(NumberSourceBatchDeleteDTO batchDeleteDTO);
}
