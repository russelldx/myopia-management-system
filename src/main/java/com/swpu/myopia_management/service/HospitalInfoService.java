package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.UpdateHospitalInfoDTO;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.vo.*;
import org.dromara.x.file.storage.core.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

/**
 * HospitalInfoService
 * 医院信息维护和数据统计
 */
public interface HospitalInfoService extends IService<Institution> {
    /**
     * 获取医院信息
     * @param hospitalId 医院ID
     * @return 医院信息
     */
    HospitalInfoVO getInfo(String hospitalId);

    /**
     * 更新医院信息
     * @param updateHospitalInfoDTO 更新医院信息DTO
     * @return 更新结果
     */
    HospitalInfoVO updateInfo(UpdateHospitalInfoDTO updateHospitalInfoDTO);

    /**
     * 上传logo
     *
     * @param file logo图片
     * @return 地址
     */
    FileInfo uploadLogo(MultipartFile file);

    /**
     * 获取今日预约人数
     *
     * @return 今日预约人数
     */
    Long getTodayAppointmentCount(String hospitalId);

    Long getMonthlyInterventionCountMonthly(String hospitalId);


    List<AppointmentTrendVO> getAppointmentTrendByPeriod(String hospitalId, LocalDate startDate, LocalDate endDate);

    Long getTodayVisitCount(String hospitalId);

    Long getAppointmentCountByDate(String hospitalId, LocalDate date);

    Long getMonthlyInterventionCountDaily(String hospitalId, LocalDate date);

    List<InterventionVO> getMonthlyInterventionDetail(String hospitalId);

    List<AppointmentVO> getTodayAppointmentDetail(String hospitalId);

    /**
     * 查询优惠券使用统计（今日）
     * @return 优惠券使用统计
     */
    VoucherUsageCountVO getVoucherUsageCount();

    /**
     * 查询优惠券使用统计（本月）
     * @return 优惠券使用统计
     */
    VoucherUsageCountVO getVoucherUsageCountMonthly();

    /**
     * 查询优惠券使用统计（总计）
     * @return 优惠券使用统计
     */
    VoucherUsageCountVO getVoucherUsageCountTotal();

}
