package com.swpu.myopia_management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swpu.myopia_management.model.entity.AppointmentSchedule;
import com.swpu.myopia_management.model.vo.VoucherUsageCountVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * 预约挂号信息表 Mapper 接口
 */
@Mapper
public interface AppointmentScheduleMapper extends BaseMapper<AppointmentSchedule> {

    /**
     * 创建预约挂号记录
     * @param appointmentSchedule 预约挂号记录
     */
    void create(AppointmentSchedule appointmentSchedule);

    /**
     * 统计医院优惠券使用次数（支持时间范围）
     * @param institutionId 机构ID
     * @param startDate 开始日期（含），为null表示不限制
     * @param endDate 结束日期（含），为null表示不限制
     * @return 优惠券使用统计
     * @deprecated 优惠券功能已废弃
     */
    @Deprecated
    VoucherUsageCountVO getVoucherUsageCountByDateRange(
            @Param("institutionId") String institutionId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}