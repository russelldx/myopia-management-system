package com.swpu.myopia_management.service;

import com.swpu.myopia_management.model.vo.DoctorReportVO;
import com.swpu.myopia_management.model.vo.ParentReportVO;

/**
 * 综合报告服务接口
 *
 */
public interface ReportService {

    /**
     * 获取家长端综合报告
     *
     * @param patientId 患者ID
     * @return 家长端综合报告VO
     */
    ParentReportVO getParentReport(String patientId);

    /**
     * 获取医生端综合报告
     *
     * @param patientId 患者ID
     * @return 医生端综合报告VO
     */
    DoctorReportVO getDoctorReport(String patientId);
}