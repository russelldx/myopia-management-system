package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.ScheduleRelease;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 放号信息表 Mapper 接口
 */
@Mapper
public interface ScheduleReleaseMapper extends BaseMapper<ScheduleRelease> {
    /**
     * 查询可预约号源(全部时间段)
     *
     * @param institutionId 机构ID
     * @param date          预约日期
     * @param timeSlot      时间段(可选)
     * @return 可预约号源数量列表
     */
    List<ScheduleRelease> getReservableNumbers(String institutionId, LocalDate date, Integer timeSlot);

}