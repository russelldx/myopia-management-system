package com.swpu.myopia_management.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swpu.myopia_management.model.dto.PatientQueryCommonDTO;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.dto.PatientListQueryDTO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swpu.myopia_management.model.vo.*;

import java.util.List;

/**
 * 患者服务接口
 */
public interface PatientService extends IService<Patient> {

    /**
     * 分页查询医院所有已接诊的患者列表（通过预约记录作为中间表，去重）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<PatientSimpleVO> getAdmittedPatients(PatientListQueryDTO queryDTO);

    /**
     * 查询学校列表
     * @return 学校列表
     */
    List<SchoolVO> getSchoolList();

    /**
     * 查询患者列表
     * @param queryDTO 查询条件
     * @return 患者分页列表
     */
    Page<PatientVO> getPatientList(PatientQueryCommonDTO queryDTO);

    /**
     * 查询优惠券使用详情
     * @param appointmentId 预约记录ID
     * @return 优惠券使用详情
     */
    VoucherUsagelVO getVoucherUsageDetail(String appointmentId);

    /**
     * 根据患者IDs批量获取最近检查日期
     * @param patientIds 患者ID列表
     * @return Map<患者ID, 最近检查日期>
     */
    java.util.Map<String, java.time.LocalDate> getLastCheckupDates(java.util.List<String> patientIds);
}