package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.annotation.NotifyMessage;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.mapper.FollowupRecordMapper;
import com.swpu.myopia_management.model.entity.FollowupRecord;
import com.swpu.myopia_management.model.entity.GrowthRecord;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.service.FollowupRecordService;
import com.swpu.myopia_management.service.GrowthRecordService;
import com.swpu.myopia_management.service.PatientService;
import com.swpu.myopia_management.model.dto.FollowupRecordCreateDTO;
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
public class FollowupRecordServiceImpl extends ServiceImpl<FollowupRecordMapper, FollowupRecord> implements FollowupRecordService {

    @Resource
  private PatientService patientService;

    @Resource
  private GrowthRecordService growthRecordService;
    
    @Resource
    private RedisService redisService;

    @Override
  @Transactional(rollbackFor = Exception.class)
    @NotifyMessage(MessageEnum.REPORT_GENERATE)
   public String createFollowupRecord(FollowupRecordCreateDTO createDTO) {
        FollowupRecord record = new FollowupRecord();
        
        // 基本信息
        record.setPatientId(createDTO.getPatientId());
        record.setRecordDate(createDTO.getRecordDate());
        record.setPatientComplaints(createDTO.getPatientComplaints());
        record.setOsDominantEye(createDTO.getOsDominantEye());
        record.setOdDominantEye(createDTO.getOdDominantEye());
        record.setFrameLensInspection(createDTO.getFrameLensInspection());
        record.setVisualFunction(createDTO.getVisualFunction());
        record.setOldGlassesBrand(createDTO.getOldGlassesBrand());
        record.setLensType(createDTO.getLensType());
        record.setWorth4Dot(createDTO.getWorth4Dot());
        record.setEyePosition(createDTO.getEyePosition());
        record.setNpc(createDTO.getNpc());
        record.setOtherVisualTests(createDTO.getOtherVisualTests());
        
        // 左眼数据
        if (createDTO.getLeftEye() != null) {
            record.setLeftUncorrectedDistant(createDTO.getLeftEye().getUncorrectedDistant());
            record.setLeftUncorrectedDistantSign(createDTO.getLeftEye().getUncorrectedDistantSign());
            record.setLeftUncorrectedNear(createDTO.getLeftEye().getUncorrectedNear());
            record.setLeftUncorrectedNearSign(createDTO.getLeftEye().getUncorrectedNearSign());
            record.setLeftCorrectedVision(createDTO.getLeftEye().getCorrectedVision());
            record.setLeftCorrectedVisionSign(createDTO.getLeftEye().getCorrectedVisionSign());
            record.setLeftPreviousPrescriptionS(createDTO.getLeftEye().getPreviousPrescriptionS());
            record.setLeftPreviousPrescriptionC(createDTO.getLeftEye().getPreviousPrescriptionC());
            record.setLeftPreviousPrescriptionA(createDTO.getLeftEye().getPreviousPrescriptionA());
            record.setLeftEyePressure(createDTO.getLeftEye().getEyePressure());
            record.setLeftAxialLength(createDTO.getLeftEye().getAxialLength());
            record.setLeftAutoRefractionS(createDTO.getLeftEye().getAutoRefractionS());
            record.setLeftAutoRefractionC(createDTO.getLeftEye().getAutoRefractionC());
            record.setLeftAutoRefractionA(createDTO.getLeftEye().getAutoRefractionA());
            record.setLeftSubjectiveRefractionS(createDTO.getLeftEye().getSubjectiveRefractionS());
            record.setLeftSubjectiveRefractionC(createDTO.getLeftEye().getSubjectiveRefractionC());
            record.setLeftSubjectiveRefractionA(createDTO.getLeftEye().getSubjectiveRefractionA());
            record.setLeftDilatedAutoRefractionS(createDTO.getLeftEye().getDilatedAutoRefractionS());
            record.setLeftDilatedAutoRefractionC(createDTO.getLeftEye().getDilatedAutoRefractionC());
            record.setLeftDilatedAutoRefractionA(createDTO.getLeftEye().getDilatedAutoRefractionA());
            record.setLeftDilatedSubjectiveRefractionS(createDTO.getLeftEye().getDilatedSubjectiveRefractionS());
            record.setLeftDilatedSubjectiveRefractionC(createDTO.getLeftEye().getDilatedSubjectiveRefractionC());
            record.setLeftDilatedSubjectiveRefractionA(createDTO.getLeftEye().getDilatedSubjectiveRefractionA());
            record.setLeftFundusExam(createDTO.getLeftEye().getFundusExam());
            record.setLeftSlitLampExam(createDTO.getLeftEye().getSlitLampExam());
            record.setLeftKeratometry(createDTO.getLeftEye().getKeratometry());
        }
        
        // 右眼数据
        if (createDTO.getRightEye() != null) {
            record.setRightUncorrectedDistant(createDTO.getRightEye().getUncorrectedDistant());
            record.setRightUncorrectedDistantSign(createDTO.getRightEye().getUncorrectedDistantSign());
            record.setRightUncorrectedNear(createDTO.getRightEye().getUncorrectedNear());
            record.setRightUncorrectedNearSign(createDTO.getRightEye().getUncorrectedNearSign());
            record.setRightCorrectedVision(createDTO.getRightEye().getCorrectedVision());
            record.setRightCorrectedVisionSign(createDTO.getRightEye().getCorrectedVisionSign());
            record.setRightPreviousPrescriptionS(createDTO.getRightEye().getPreviousPrescriptionS());
            record.setRightPreviousPrescriptionC(createDTO.getRightEye().getPreviousPrescriptionC());
            record.setRightPreviousPrescriptionA(createDTO.getRightEye().getPreviousPrescriptionA());
            record.setRightEyePressure(createDTO.getRightEye().getEyePressure());
            record.setRightAxialLength(createDTO.getRightEye().getAxialLength());
            record.setRightAutoRefractionS(createDTO.getRightEye().getAutoRefractionS());
            record.setRightAutoRefractionC(createDTO.getRightEye().getAutoRefractionC());
            record.setRightAutoRefractionA(createDTO.getRightEye().getAutoRefractionA());
            record.setRightSubjectiveRefractionS(createDTO.getRightEye().getSubjectiveRefractionS());
            record.setRightSubjectiveRefractionC(createDTO.getRightEye().getSubjectiveRefractionC());
            record.setRightSubjectiveRefractionA(createDTO.getRightEye().getSubjectiveRefractionA());
            record.setRightDilatedAutoRefractionS(createDTO.getRightEye().getDilatedAutoRefractionS());
            record.setRightDilatedAutoRefractionC(createDTO.getRightEye().getDilatedAutoRefractionC());
            record.setRightDilatedAutoRefractionA(createDTO.getRightEye().getDilatedAutoRefractionA());
            record.setRightDilatedSubjectiveRefractionS(createDTO.getRightEye().getDilatedSubjectiveRefractionS());
            record.setRightDilatedSubjectiveRefractionC(createDTO.getRightEye().getDilatedSubjectiveRefractionC());
            record.setRightDilatedSubjectiveRefractionA(createDTO.getRightEye().getDilatedSubjectiveRefractionA());
            record.setRightFundusExam(createDTO.getRightEye().getFundusExam());
            record.setRightSlitLampExam(createDTO.getRightEye().getSlitLampExam());
            record.setRightKeratometry(createDTO.getRightEye().getKeratometry());
        }
        
        this.save(record);
        
        // 同步到患者表
        syncToPatient(createDTO.getPatientId(), record);
        
        // 同步到生长记录表
        syncToGrowthRecord(createDTO.getPatientId(), record);
        
        // 清理相关缓存（眼轴数据和报告）
        redisService.delete(GrowthRecordPrefix.AXIAL_LENGTH_CHART, createDTO.getPatientId());
        redisService.delete(ReportPrefix.PARENT_REPORT, createDTO.getPatientId());
        redisService.delete(ReportPrefix.DOCTOR_REPORT, createDTO.getPatientId());
        log.info("已清除患者{}的眼轴图表和报告缓存", createDTO.getPatientId());
        
        return record.getId();
    }
    
    /**
     * 同步复查记录到患者表
     */
  private void syncToPatient(String patientId, FollowupRecord record) {
        try {
            Patient patient = patientService.getById(patientId);
            if (patient == null) {
                return;
            }
            
            // 同步裸眼视力等关键字段（根据实际需求选择需要同步的字段）
            if (record.getRightUncorrectedDistant() != null) {
                patient.setRightBareVision(record.getRightUncorrectedDistant());
            }
            if (record.getLeftUncorrectedDistant() != null) {
                patient.setLeftBareVision(record.getLeftUncorrectedDistant());
            }
            // 可以添加更多需要同步的字段
            
            patientService.updateById(patient);
        } catch (Exception e) {
            // 记录日志但不影响主流程
        }
    }
    
    /**
     * 同步眼轴数据到生长记录表
     */
  private void syncToGrowthRecord(String patientId, FollowupRecord record) {
        try {
            // 只有当眼轴数据存在时才同步
            if (record.getRightAxialLength() == null && record.getLeftAxialLength() == null) {
                return;
            }
            
            GrowthRecord growthRecord = new GrowthRecord();
            growthRecord.setPatientId(patientId);
            growthRecord.setRecordDate(record.getRecordDate());
            growthRecord.setOdAxialLength(record.getRightAxialLength());
            growthRecord.setOsAxialLength(record.getLeftAxialLength());
            
            // 构建详情描述
            StringBuilder details = new StringBuilder("复诊记录 - ");
            if (record.getRightAxialLength() != null) {
                details.append("OD:").append(record.getRightAxialLength()).append("mm ");
            }
            if (record.getLeftAxialLength() != null) {
                details.append("OS:").append(record.getLeftAxialLength()).append("mm");
            }
            growthRecord.setDetails(details.toString());
            
            growthRecordService.save(growthRecord);
        } catch (Exception e) {
            // 记录日志但不影响主流程
        }
    }
}
