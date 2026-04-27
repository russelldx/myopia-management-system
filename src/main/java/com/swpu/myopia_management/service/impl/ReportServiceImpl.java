package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.*;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.AxialLengthDataPointVO;
import com.swpu.myopia_management.model.vo.DoctorReportVO;
import com.swpu.myopia_management.model.vo.OpticalArchiveDetailVO;
import com.swpu.myopia_management.model.vo.ParentReportVO;
import com.swpu.myopia_management.service.*;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

/**
 * 综合报告服务实现类
 *
 */
@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Resource
    private PatientMapper patientMapper;

    @Resource
    private VisionExaminationMapper visionExaminationMapper;

    @Resource
    private VisualFunctionTestMapper visualFunctionTestMapper;

    @Resource
    private FollowupRecordMapper followupRecordMapper;

    @Resource
    private TreatmentPlanMapper treatmentPlanMapper;

    @Resource
    private TreatmentDetailMapper treatmentDetailMapper;

    @Resource
    private InstitutionMapper institutionMapper;

    @Resource
    private DoctorMapper doctorMapper;
    @Autowired
    private StudentService studentService;
    @Autowired
    private GrowthRecordService growthRecordService;
    @Autowired
    private InstitutionService institutionService;
    @Autowired
    private OpticalArchiveService opticalArchiveService;
    @Autowired
    private PatientResearchGroupService patientResearchGroupService;

    @Override
    public ParentReportVO getParentReport(String patientId) {
        // 查询患者基本信息
        Patient patient = patientMapper.selectById(patientId);

        if (patient == null) {
            throw new BusinessException("患者信息不存在");
        }
        Student student = studentService.getById(patient.getStudentId());
        ParentReportVO reportVO = new ParentReportVO();
        reportVO.setSchool(institutionService.getById(student.getSchoolId()).getName());
        reportVO.setPhone(student.getPhone());
        reportVO.setPatientId(patientId);
        reportVO.setPatientName(patient.getName());
        reportVO.setGender(patient.getGender());
        
        // 计算年龄
        if (patient.getBirthDate() != null) {
            reportVO.setAge(Period.between(patient.getBirthDate(), LocalDate.now()).getYears());
            reportVO.setBirthDate(patient.getBirthDate().atStartOfDay());
        }
        
        // 从患者实体获取基本信息
        reportVO.setSchool(getSchoolName(patient.getSchoolId()));
        reportVO.setClazz(patient.getClassName());

        List<AxialLengthDataPointVO> chartPoint = growthRecordService.getAxialLengthChartData(patientId);
        reportVO.setChartPoints(chartPoint);


        // 获取防控方案信息
        String interventionMeasures = getLatestInterventionMeasures(patientId);
        reportVO.setInterventionMeasures(interventionMeasures);

        // 设置风险分析：调用最新一次复查记录诊断建议和最新一条视功能检查的诊断建议
        reportVO.setAnalysis(generateRiskAnalysis(patientId));
        
        // 获取视光档案详情
        try {
            OpticalArchiveDetailVO archiveDetail = getOpticalArchiveDetail(patientId);
            reportVO.setArchiveDetail(archiveDetail);
        } catch (Exception e) {
            log.warn("患者 {} 的视光档案不存在或未创建", patientId);
            // 如果档案不存在，不设置 archiveDetail，保持为 null
        }
        
        // 获取患者的研究分组列表
        try {
            var groupsVO = patientResearchGroupService.getPatientResearchGroups(patientId);
            if (groupsVO != null && groupsVO.getResearchGroupNames() != null && !groupsVO.getResearchGroupNames().isEmpty()) {
                reportVO.setResearchGroupNames(groupsVO.getResearchGroupNames());
            } else {
                // 如果没有分组，设置首个为“未分组”
                reportVO.setResearchGroupNames(List.of("未分组"));
            }
        } catch (Exception e) {
            log.warn("获取患者 {} 的研究分组失败", patientId, e);
            reportVO.setResearchGroupNames(List.of("未分组"));
        }

        log.info("生成家长端综合报告成功：患者 ID={}", patientId);
        return reportVO;
    }

    @Override
    public DoctorReportVO getDoctorReport(String patientId) {
        // 查询患者基本信息
        Patient patient = patientMapper.selectById(patientId);
        if (patient == null) {
            throw new BusinessException("患者信息不存在");
        }

        DoctorReportVO reportVO = new DoctorReportVO();
        reportVO.setPatientId(patientId);
        reportVO.setPatientName(patient.getName());
        reportVO.setGender(patient.getGender());
        
        // 计算年龄
        if (patient.getBirthDate() != null) {
            reportVO.setAge(Period.between(patient.getBirthDate(), LocalDate.now()).getYears());
            reportVO.setBirthDate(patient.getBirthDate().atStartOfDay());
        }
        
        reportVO.setCheckDate(LocalDateTime.now());
        reportVO.setReportTime(LocalDateTime.now());

        // 获取医生信息
        reportVO.setAttendingDoctor("张医生"); // TODO: 从实际数据获取

        // 获取最新的视力检查数据
        VisionExamination latestExam = getLatestVisionExamination(patientId);
        if (latestExam != null) {
            // 设置详细视力检查信息
            DoctorReportVO.DetailedVisionInfo detailedVision = new DoctorReportVO.DetailedVisionInfo();
            // 使用扁平化字段
            detailedVision.setLeftUncorrectedDistant(formatVision(latestExam.getLeftUncorrectedDistant()));
            detailedVision.setLeftCorrectedDistant(formatVision(latestExam.getLeftCorrectedVision()));
            detailedVision.setLeftUncorrectedNear(formatVision(latestExam.getLeftUncorrectedNear()));
            detailedVision.setRightUncorrectedDistant(formatVision(latestExam.getRightUncorrectedDistant()));
            detailedVision.setRightCorrectedDistant(formatVision(latestExam.getRightCorrectedVision()));
            detailedVision.setRightUncorrectedNear(formatVision(latestExam.getRightUncorrectedNear()));
            reportVO.setDetailedVision(detailedVision);

            // 设置电脑验光信息
            DoctorReportVO.AutoRefractionInfo autoRefraction = new DoctorReportVO.AutoRefractionInfo();
            // 使用扁平化字段（这里暂时用固定值，实际应该从字段获取）
            autoRefraction.setLeftSphere(BigDecimal.valueOf(-2.50));
            autoRefraction.setLeftCylinder(BigDecimal.valueOf(-0.75));
            autoRefraction.setLeftAxis(180);
            autoRefraction.setRightSphere(BigDecimal.valueOf(-2.25));
            autoRefraction.setRightCylinder(BigDecimal.valueOf(-1.00));
            autoRefraction.setRightAxis(175);
            reportVO.setAutoRefraction(autoRefraction);

            // 设置眼生物测量信息
            DoctorReportVO.BiometryInfo biometry = new DoctorReportVO.BiometryInfo();
            // 使用扁平化字段
            biometry.setLeftAxialLength(latestExam.getLeftAxialLength());
            biometry.setRightAxialLength(latestExam.getRightAxialLength());
            reportVO.setBiometry(biometry);
        }

        // 获取视功能检查数据
        VisualFunctionTest latestVisualTest = getLatestVisualFunctionTest(patientId);
        if (latestVisualTest != null) {
            DoctorReportVO.VisualFunctionInfo visualFunction = new DoctorReportVO.VisualFunctionInfo();
            visualFunction.setLeftAccommodationAmplitude(latestVisualTest.getOdAccommodationAmplitude());
            visualFunction.setRightAccommodationAmplitude(latestVisualTest.getOsAccommodationAmplitude());
            visualFunction.setNearPointConvergence(latestVisualTest.getNpc());
            visualFunction.setPositiveRelativeAccommodation(latestVisualTest.getNra());
            visualFunction.setNegativeRelativeAccommodation(latestVisualTest.getBcc());
            visualFunction.setAcARatio(latestVisualTest.getAcaRatio());
            visualFunction.setStereoVision(parseStereoVision(latestVisualTest.getDistantStereoVision()));
            visualFunction.setWorth4DotDistant(latestVisualTest.getWorth4DotDistant());
            visualFunction.setWorth4DotNear(latestVisualTest.getWorth4DotNear());
            reportVO.setVisualFunction(visualFunction);
        }

        // 获取诊断信息
        DoctorReportVO.DiagnosisInfo diagnosis = new DoctorReportVO.DiagnosisInfo();
        diagnosis.setPrimaryDiagnosis("近视"); // TODO: 从实际数据获取
        reportVO.setDiagnosis(diagnosis);

        log.info("生成医生端综合报告成功: 患者ID={}", patientId);
        return reportVO;
    }

    /**
     * 生成风险分析：基于最新复查记录诊断建议和最新视功能检查诊断建议
     */
    private String generateRiskAnalysis(String patientId) {
        StringBuilder analysis = new StringBuilder();
        
        // 获取最新一次复查记录的诊断建议
        FollowupRecord latestFollowup = getLatestFollowupRecord(patientId);
        String followupDiagnosis = latestFollowup != null ? latestFollowup.getDiagnosisSuggestions() : null;
        
        // 获取最新一条视功能检查的诊断建议
        VisualFunctionTest latestVisualTest = getLatestVisualFunctionTest(patientId);
        String visualFunctionDiagnosis = latestVisualTest != null ? latestVisualTest.getVisualFunctionDiagnosis() : null;
        
        // 组合风险分析
        if (followupDiagnosis != null && !followupDiagnosis.trim().isEmpty()) {
            analysis.append(followupDiagnosis);
        }
        
        if (visualFunctionDiagnosis != null && !visualFunctionDiagnosis.trim().isEmpty()) {
            if (analysis.length() > 0) {
                analysis.append(" ");
            }
            analysis.append(visualFunctionDiagnosis);
        }
        
        // 如果都没有数据，返回默认提示
        if (analysis.length() == 0) {
            analysis.append("根据当前检查结果，孩子近视发展处于正常范围内，建议继续保持良好的用眼习惯。");
        }
        
        return analysis.toString();
    }

    /**
     * 获取最新的复查记录
     */
    private FollowupRecord getLatestFollowupRecord(String patientId) {
        LambdaQueryWrapper<FollowupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowupRecord::getPatientId, patientId)
               .orderByDesc(FollowupRecord::getRecordDate)
               .last("LIMIT 1");
        return followupRecordMapper.selectOne(wrapper);
    }

    /**
     * 获取最新的防控措施描述
     */
    private String getLatestInterventionMeasures(String patientId) {
        LambdaQueryWrapper<TreatmentPlan> planWrapper = new LambdaQueryWrapper<>();
        planWrapper.eq(TreatmentPlan::getPatientId, patientId)
                  .orderByDesc(TreatmentPlan::getPlanDate)
                  .last("LIMIT 1");
        TreatmentPlan treatmentPlan = treatmentPlanMapper.selectOne(planWrapper);
        
        if (treatmentPlan != null) {
            LambdaQueryWrapper<TreatmentDetail> detailWrapper = new LambdaQueryWrapper<>();
            detailWrapper.eq(TreatmentDetail::getPlanId, treatmentPlan.getId());
            List<TreatmentDetail> details = treatmentDetailMapper.selectList(detailWrapper);
            
            if (!details.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (TreatmentDetail detail : details) {
                    sb.append(detail.getSpecificDetails()).append(";");
                }
                return sb.toString();
            }
        }
        return "暂无防控方案";
    }

    /**
     * 获取最新的视力检查记录
     */
    private VisionExamination getLatestVisionExamination(String patientId) {
        LambdaQueryWrapper<VisionExamination> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisionExamination::getPatientId, patientId)
               .orderByDesc(VisionExamination::getExaminationDate)
               .last("LIMIT 1");
        return visionExaminationMapper.selectOne(wrapper);
    }

    /**
     * 获取最新的视功能检查记录
     */
    private VisualFunctionTest getLatestVisualFunctionTest(String patientId) {
        LambdaQueryWrapper<VisualFunctionTest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisualFunctionTest::getPatientId, patientId)
               .orderByDesc(VisualFunctionTest::getExamDate)
               .last("LIMIT 1");
        return visualFunctionTestMapper.selectOne(wrapper);
    }

    /**
     * 获取学校名称
     */
    private String getSchoolName(String schoolId) {
        if (schoolId != null) {
            Institution institution = institutionMapper.selectById(schoolId);
            return institution != null ? institution.getName() : "";
        }
        return "";
    }

    /**
     * 获取视光档案详情
     */
    private OpticalArchiveDetailVO getOpticalArchiveDetail(String patientId) {
        try {
            // 构建查询条件
            com.swpu.myopia_management.model.dto.OpticalArchiveQueryDTO queryDTO = 
                new com.swpu.myopia_management.model.dto.OpticalArchiveQueryDTO();
            queryDTO.setPatientId(patientId);
            queryDTO.setIncludeVisionExamination(true);
            queryDTO.setIncludeVisualFunctionTest(true);
            queryDTO.setIncludeFollowupRecord(true);
            
            // 调用服务查询档案详情
            return opticalArchiveService.getOpticalArchiveDetail(queryDTO);
        } catch (Exception e) {
            log.warn("查询患者 {} 的视光档案详情失败：{}", patientId, e.getMessage());
            return null;
        }
    }

    /**
     * 格式化视力数据
     */
    private String formatVision(Object vision) {
        if (vision == null) return "";
        return vision.toString();
    }

    /**
     * 解析立体视觉数据
     */
    private Integer parseStereoVision(String stereoVision) {
        if (stereoVision == null || stereoVision.isEmpty()) return null;
        try {
            return Integer.parseInt(stereoVision.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}