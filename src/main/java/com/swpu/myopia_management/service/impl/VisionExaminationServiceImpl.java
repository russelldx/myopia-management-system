package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.annotation.NotifyMessage;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.mapper.VisionExaminationMapper;
import com.swpu.myopia_management.model.entity.GrowthRecord;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.VisionExamination;
import com.swpu.myopia_management.service.GrowthRecordService;
import com.swpu.myopia_management.service.PatientService;
import com.swpu.myopia_management.service.VisionExaminationService;
import com.swpu.myopia_management.model.dto.VisionExaminationCreateDTO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.GrowthRecordPrefix;
import com.swpu.myopia_management.redis.key.ReportPrefix;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;


@Service
@Slf4j
public class VisionExaminationServiceImpl extends ServiceImpl<VisionExaminationMapper, VisionExamination> implements VisionExaminationService {

    @Resource
  private PatientService patientService;

    @Resource
  private GrowthRecordService growthRecordService;
    
    @Resource
    private RedisService redisService;

    @Override
  @Transactional(rollbackFor = Exception.class)
    @NotifyMessage(MessageEnum.REPORT_GENERATE)
   public String createVisionExamination(VisionExaminationCreateDTO createDTO) {
        VisionExamination examination = new VisionExamination();
        
        // 基本信息
        examination.setPatientId(createDTO.getPatientId());
        examination.setExaminationDate(createDTO.getExaminationDate());
        examination.setExamType(createDTO.getExamType());
        examination.setDiagnosis(createDTO.getDiagnosis());
        examination.setRecommendations(createDTO.getRecommendations());
        examination.setExaminer(createDTO.getExaminer());
        examination.setDiagnosisSuggestions(createDTO.getDiagnosisSuggestions());
        examination.setRemarks(createDTO.getRemarks());
        examination.setAxisRatioCalculation(createDTO.getAxisRatioCalculation());
        examination.setWorth4Dot(createDTO.getWorth4Dot());
        examination.setStereopsis(createDTO.getStereopsis());
        examination.setDistancePhoria(createDTO.getDistancePhoria());
        examination.setNearPhoria(createDTO.getNearPhoria());
        examination.setNpc(createDTO.getNpc());
        examination.setOtherVisualFunction(createDTO.getOtherVisualFunction());
        
        // 左眼数据
        if (createDTO.getLeftEye() != null) {
            examination.setLeftUncorrectedDistant(createDTO.getLeftEye().getUncorrectedDistant());
            examination.setLeftUncorrectedDistantSign(createDTO.getLeftEye().getUncorrectedDistantSign());
            examination.setLeftUncorrectedNear(createDTO.getLeftEye().getUncorrectedNear());
            examination.setLeftUncorrectedNearSign(createDTO.getLeftEye().getUncorrectedNearSign());
            examination.setLeftCorrectedVision(createDTO.getLeftEye().getCorrectedVision());
            examination.setLeftCorrectedVisionSign(createDTO.getLeftEye().getCorrectedVisionSign());
            examination.setLeftPreviousPrescriptionS(createDTO.getLeftEye().getPreviousPrescriptionS());
            examination.setLeftPreviousPrescriptionC(createDTO.getLeftEye().getPreviousPrescriptionC());
            examination.setLeftPreviousPrescriptionA(createDTO.getLeftEye().getPreviousPrescriptionA());
            examination.setLeftPd(createDTO.getLeftEye().getPd());
            examination.setLeftEyePressure(createDTO.getLeftEye().getEyePressure());
            examination.setLeftAxialLength(createDTO.getLeftEye().getAxialLength());
            examination.setLeftAutoRefractionS(createDTO.getLeftEye().getAutoRefractionS());
            examination.setLeftAutoRefractionC(createDTO.getLeftEye().getAutoRefractionC());
            examination.setLeftAutoRefractionA(createDTO.getLeftEye().getAutoRefractionA());
            examination.setLeftSubjectiveRefractionS(createDTO.getLeftEye().getSubjectiveRefractionS());
            examination.setLeftSubjectiveRefractionC(createDTO.getLeftEye().getSubjectiveRefractionC());
            examination.setLeftSubjectiveRefractionA(createDTO.getLeftEye().getSubjectiveRefractionA());
            examination.setLeftSubjectiveRefractionVa(createDTO.getLeftEye().getSubjectiveRefractionVa());
            examination.setLeftDilatedAutoRefractionS(createDTO.getLeftEye().getDilatedAutoRefractionS());
            examination.setLeftDilatedAutoRefractionC(createDTO.getLeftEye().getDilatedAutoRefractionC());
            examination.setLeftDilatedAutoRefractionA(createDTO.getLeftEye().getDilatedAutoRefractionA());
            examination.setLeftDilatedSubjectiveRefractionS(createDTO.getLeftEye().getDilatedSubjectiveRefractionS());
            examination.setLeftDilatedSubjectiveRefractionC(createDTO.getLeftEye().getDilatedSubjectiveRefractionC());
            examination.setLeftDilatedSubjectiveRefractionA(createDTO.getLeftEye().getDilatedSubjectiveRefractionA());
            examination.setLeftDilatedSubjectiveRefractionVa(createDTO.getLeftEye().getDilatedSubjectiveRefractionVa());
            examination.setLeftSlitLampExam(createDTO.getLeftEye().getSlitLampExam());
            examination.setLeftFundusExam(createDTO.getLeftEye().getFundusExam());
            examination.setLeftKeratometryFlatK(createDTO.getLeftEye().getKeratometryFlatK());
            examination.setLeftKeratometrySteepK(createDTO.getLeftEye().getKeratometrySteepK());
            examination.setLeftKeratometryCornealAstigmatism(createDTO.getLeftEye().getKeratometryCornealAstigmatism());
            examination.setLeftPrescriptionS(createDTO.getLeftEye().getPrescriptionS());
            examination.setLeftPrescriptionC(createDTO.getLeftEye().getPrescriptionC());
            examination.setLeftPrescriptionA(createDTO.getLeftEye().getPrescriptionA());
            examination.setLeftPupilHeight(createDTO.getLeftEye().getPupilHeight());
        }
        
        // 右眼数据
        if (createDTO.getRightEye() != null) {
            examination.setRightUncorrectedDistant(createDTO.getRightEye().getUncorrectedDistant());
            examination.setRightUncorrectedDistantSign(createDTO.getRightEye().getUncorrectedDistantSign());
            examination.setRightUncorrectedNear(createDTO.getRightEye().getUncorrectedNear());
            examination.setRightUncorrectedNearSign(createDTO.getRightEye().getUncorrectedNearSign());
            examination.setRightCorrectedVision(createDTO.getRightEye().getCorrectedVision());
            examination.setRightCorrectedVisionSign(createDTO.getRightEye().getCorrectedVisionSign());
            examination.setRightPreviousPrescriptionS(createDTO.getRightEye().getPreviousPrescriptionS());
            examination.setRightPreviousPrescriptionC(createDTO.getRightEye().getPreviousPrescriptionC());
            examination.setRightPreviousPrescriptionA(createDTO.getRightEye().getPreviousPrescriptionA());
            examination.setRightPd(createDTO.getRightEye().getPd());
            examination.setRightEyePressure(createDTO.getRightEye().getEyePressure());
            examination.setRightAxialLength(createDTO.getRightEye().getAxialLength());
            examination.setRightAutoRefractionS(createDTO.getRightEye().getAutoRefractionS());
            examination.setRightAutoRefractionC(createDTO.getRightEye().getAutoRefractionC());
            examination.setRightAutoRefractionA(createDTO.getRightEye().getAutoRefractionA());
            examination.setRightSubjectiveRefractionS(createDTO.getRightEye().getSubjectiveRefractionS());
            examination.setRightSubjectiveRefractionC(createDTO.getRightEye().getSubjectiveRefractionC());
            examination.setRightSubjectiveRefractionA(createDTO.getRightEye().getSubjectiveRefractionA());
            examination.setRightSubjectiveRefractionVa(createDTO.getRightEye().getSubjectiveRefractionVa());
            examination.setRightDilatedAutoRefractionS(createDTO.getRightEye().getDilatedAutoRefractionS());
            examination.setRightDilatedAutoRefractionC(createDTO.getRightEye().getDilatedAutoRefractionC());
            examination.setRightDilatedAutoRefractionA(createDTO.getRightEye().getDilatedAutoRefractionA());
            examination.setRightDilatedSubjectiveRefractionS(createDTO.getRightEye().getDilatedSubjectiveRefractionS());
            examination.setRightDilatedSubjectiveRefractionC(createDTO.getRightEye().getDilatedSubjectiveRefractionC());
            examination.setRightDilatedSubjectiveRefractionA(createDTO.getRightEye().getDilatedSubjectiveRefractionA());
            examination.setRightDilatedSubjectiveRefractionVa(createDTO.getRightEye().getDilatedSubjectiveRefractionVa());
            examination.setRightSlitLampExam(createDTO.getRightEye().getSlitLampExam());
            examination.setRightFundusExam(createDTO.getRightEye().getFundusExam());
            examination.setRightKeratometryFlatK(createDTO.getRightEye().getKeratometryFlatK());
            examination.setRightKeratometrySteepK(createDTO.getRightEye().getKeratometrySteepK());
            examination.setRightKeratometryCornealAstigmatism(createDTO.getRightEye().getKeratometryCornealAstigmatism());
            examination.setRightPrescriptionS(createDTO.getRightEye().getPrescriptionS());
            examination.setRightPrescriptionC(createDTO.getRightEye().getPrescriptionC());
            examination.setRightPrescriptionA(createDTO.getRightEye().getPrescriptionA());
            examination.setRightPupilHeight(createDTO.getRightEye().getPupilHeight());
        }

        
        this.save(examination);
        
        // 同步到患者表
        syncToPatient(createDTO.getPatientId(), examination);
        
        // 同步到生长记录表
        syncToGrowthRecord(createDTO.getPatientId(), examination);
        
        // 清理相关缓存（眼轴数据和报告）
        redisService.delete(GrowthRecordPrefix.AXIAL_LENGTH_CHART, createDTO.getPatientId());
        redisService.delete(ReportPrefix.PARENT_REPORT, createDTO.getPatientId());
        redisService.delete(ReportPrefix.DOCTOR_REPORT, createDTO.getPatientId());
        log.info("已清除患者{}的眼轴图表和报告缓存", createDTO.getPatientId());
        
        return examination.getId();
    }
    
    /**
     * 同步视力检查到患者表
     */
  private void syncToPatient(String patientId, VisionExamination examination) {
        try {
            Patient patient = patientService.getById(patientId);
            if (patient == null) {
                return;
            }
            
            // 同步裸眼视力等关键字段
            if (examination.getRightUncorrectedDistant() != null) {
                patient.setRightBareVision(examination.getRightUncorrectedDistant());
            }
            if (examination.getLeftUncorrectedDistant() != null) {
                patient.setLeftBareVision(examination.getLeftUncorrectedDistant());
            }
            
            patientService.updateById(patient);
        } catch (Exception e) {
            // 记录日志但不影响主流程
        }
    }
    
    /**
     * 同步眼轴数据到生长记录表
     */
  private void syncToGrowthRecord(String patientId, VisionExamination examination) {
        try {
            // 只有当眼轴数据存在时才同步
            if (examination.getRightAxialLength() == null && examination.getLeftAxialLength() == null) {
                return;
            }
            
            GrowthRecord growthRecord = new GrowthRecord();
            growthRecord.setPatientId(patientId);
            growthRecord.setRecordDate(examination.getExaminationDate());
            growthRecord.setOdAxialLength(examination.getRightAxialLength());
            growthRecord.setOsAxialLength(examination.getLeftAxialLength());
            
            // 构建详情描述
            StringBuilder details = new StringBuilder("视力检查 - ");
            if (examination.getRightAxialLength() != null) {
                details.append("OD:").append(examination.getRightAxialLength()).append("mm ");
            }
            if (examination.getLeftAxialLength() != null) {
                details.append("OS:").append(examination.getLeftAxialLength()).append("mm");
            }
            growthRecord.setDetails(details.toString());
            
            growthRecordService.save(growthRecord);
        } catch (Exception e) {
            // 记录日志但不影响主流程
        }
    }
}
