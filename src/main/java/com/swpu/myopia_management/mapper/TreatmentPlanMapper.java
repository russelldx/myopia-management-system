package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.TreatmentPlan;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;

/**
 * 干预治疗方案主表 Mapper 接口
 */
@Mapper
public interface TreatmentPlanMapper extends BaseMapper<TreatmentPlan> {
    /**
     * 统计指定日期内干预次数
     * @param hospitalId 医院Id
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 干预次数
     */
    Long countIntervention(String hospitalId, LocalDate startTime, LocalDate endTime);
}