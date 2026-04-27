package com.swpu.myopia_management.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.EyeglassRecordMapper;
import com.swpu.myopia_management.model.entity.EyeglassRecord;
import com.swpu.myopia_management.model.entity.EyeglassPrescription;
import com.swpu.myopia_management.model.dto.EyeglassRecordDTO;
import com.swpu.myopia_management.model.vo.EyeglassRecordVO;
import com.swpu.myopia_management.model.vo.EyeglassStatisticsVO;
import com.swpu.myopia_management.service.DoctorService;
import com.swpu.myopia_management.service.EyeglassPrescriptionService;
import com.swpu.myopia_management.service.EyeglassRecordService;
import com.swpu.myopia_management.service.InstitutionService;
import com.swpu.myopia_management.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 配镜记录服务实现类
 */
@Service
@Slf4j
public class EyeglassRecordServiceImpl extends ServiceImpl<EyeglassRecordMapper, EyeglassRecord> implements EyeglassRecordService {

    @Resource
    private EyeglassPrescriptionService eyeglassPrescriptionService;
    @Autowired
    private InstitutionService institutionService;
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private PatientService patientService;

    @Override
    public List<EyeglassRecordVO> getEyeglassRecordsByPatientId(String patientId) {
        LambdaQueryWrapper<EyeglassRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeglassRecord::getPatientId, patientId)
                   .orderByDesc(EyeglassRecord::getPrescriptionDate);
        
        List<EyeglassRecord> records = this.list(queryWrapper);
        
        return records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createEyeglassRecord(EyeglassRecordDTO recordDTO) {
        String doctorId = doctorService.getUserDetailIdByPhone(StpUtil.getLoginIdAsString());
        String institutionId = doctorService.getById(doctorId).getInstitutionId();
        recordDTO.setInstitutionId(institutionId);
        // 创建配镜记录
        EyeglassRecord record = new EyeglassRecord();
        BeanUtils.copyProperties(recordDTO, record);
        record.setPrescriptionDate(LocalDateTime.now());
        
        this.save(record);
        
        // 创建左右眼处方
        if (recordDTO.getRightPrescription() != null) {
            EyeglassPrescription rightPrescription = new EyeglassPrescription();
            rightPrescription.setPatientId(recordDTO.getPatientId());
            rightPrescription.setEyeglassRecordId(record.getId());
            rightPrescription.setEyeSide("R");
            rightPrescription.setSphere(recordDTO.getRightPrescription().getSphere());
            rightPrescription.setCylinder(recordDTO.getRightPrescription().getCylinder());
            rightPrescription.setAxis(recordDTO.getRightPrescription().getAxis());
            rightPrescription.setVisualAcuity(recordDTO.getRightPrescription().getVisualAcuity());
            rightPrescription.setAddition(recordDTO.getRightPrescription().getAdd());

            eyeglassPrescriptionService.save(rightPrescription);
        }
        
        if (recordDTO.getLeftPrescription() != null) {
            EyeglassPrescription leftPrescription = new EyeglassPrescription();
            leftPrescription.setPatientId(recordDTO.getPatientId());
            leftPrescription.setEyeglassRecordId(record.getId());
            leftPrescription.setEyeSide("L");
            leftPrescription.setSphere(recordDTO.getLeftPrescription().getSphere());
            leftPrescription.setCylinder(recordDTO.getLeftPrescription().getCylinder());
            leftPrescription.setAxis(recordDTO.getLeftPrescription().getAxis());
            leftPrescription.setVisualAcuity(recordDTO.getLeftPrescription().getVisualAcuity());
            leftPrescription.setAddition(recordDTO.getLeftPrescription().getAdd());
            eyeglassPrescriptionService.save(leftPrescription);
        }
        
        log.info("配镜记录创建成功，ID: {}", record.getId());
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEyeglassRecord(String id, EyeglassRecordDTO recordDTO) {
        EyeglassRecord record = this.getById(id);
        if (record == null) {
            throw new RuntimeException("配镜记录不存在");
        }
        
        // 更新配镜记录基本信息
        BeanUtils.copyProperties(recordDTO, record);
        this.updateById(record);
        
        // 删除原有处方
        LambdaQueryWrapper<EyeglassPrescription> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(EyeglassPrescription::getEyeglassRecordId, id);
        eyeglassPrescriptionService.remove(deleteWrapper);
        
        // 重新创建处方
        if (recordDTO.getRightPrescription() != null) {
            EyeglassPrescription rightPrescription = new EyeglassPrescription();
            rightPrescription.setPatientId(recordDTO.getPatientId());
            rightPrescription.setEyeglassRecordId(id);
            rightPrescription.setEyeSide("R");
            rightPrescription.setSphere(recordDTO.getRightPrescription().getSphere());
            rightPrescription.setCylinder(recordDTO.getRightPrescription().getCylinder());
            rightPrescription.setAxis(recordDTO.getRightPrescription().getAxis());
            rightPrescription.setVisualAcuity(recordDTO.getRightPrescription().getVisualAcuity());
            rightPrescription.setAddition(recordDTO.getRightPrescription().getAdd());
            
            eyeglassPrescriptionService.save(rightPrescription);
        }
        
        if (recordDTO.getLeftPrescription() != null) {
            EyeglassPrescription leftPrescription = new EyeglassPrescription();
            leftPrescription.setPatientId(recordDTO.getPatientId());
            leftPrescription.setEyeglassRecordId(id);
            leftPrescription.setEyeSide("L");
            leftPrescription.setSphere(recordDTO.getLeftPrescription().getSphere());
            leftPrescription.setCylinder(recordDTO.getLeftPrescription().getCylinder());
            leftPrescription.setAxis(recordDTO.getLeftPrescription().getAxis());
            leftPrescription.setVisualAcuity(recordDTO.getLeftPrescription().getVisualAcuity());
            leftPrescription.setAddition(recordDTO.getLeftPrescription().getAdd());
            
            eyeglassPrescriptionService.save(leftPrescription);
        }
        
        log.info("配镜记录更新成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEyeglassRecord(String id) {
        EyeglassRecord record = this.getById(id);
        if (record == null) {
            throw new RuntimeException("配镜记录不存在");
        }

        this.updateById(record);
        
        // 软删除相关处方
        LambdaQueryWrapper<EyeglassPrescription> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(EyeglassPrescription::getEyeglassRecordId, id);
        List<EyeglassPrescription> prescriptions = eyeglassPrescriptionService.list(deleteWrapper);
        prescriptions.forEach(prescription -> {
            eyeglassPrescriptionService.updateById(prescription);
        });
        
        log.info("配镜记录删除成功，ID: {}", id);
    }

    @Override
    public EyeglassRecordVO getCurrentEyeglass(String patientId) {
        LambdaQueryWrapper<EyeglassRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeglassRecord::getPatientId, patientId)
                   .orderByDesc(EyeglassRecord::getPrescriptionDate)
                   .last("LIMIT 1");
        
        EyeglassRecord record = this.getOne(queryWrapper);
        if (record == null) {
            return null;
        }
        
        return convertToVO(record);
    }

    @Override
    public EyeglassStatisticsVO getEyeglassStatistics(String patientId) {
        EyeglassStatisticsVO statistics = new EyeglassStatisticsVO();
        statistics.setPatientId(patientId);
        
        // 获取所有配镜记录
        List<EyeglassRecordVO> records = getEyeglassRecordsByPatientId(patientId);
        statistics.setTotalRecords(records.size());
        
        if (!records.isEmpty()) {
            // 最近一次配镜日期
            statistics.setLastPrescriptionDate(records.get(0).getPrescriptionDate());
            
            // 计算平均更换周期
            if (records.size() > 1) {
                long totalDays = 0;
                for (int i = 0; i < records.size() - 1; i++) {
                    totalDays += ChronoUnit.DAYS.between(
                        records.get(i + 1).getPrescriptionDate(),
                        records.get(i).getPrescriptionDate()
                    );
                }
                BigDecimal averageDays = new BigDecimal(totalDays).divide(
                    new BigDecimal(records.size() - 1), 2, BigDecimal.ROUND_HALF_UP);
                statistics.setAverageReplacementCycle(averageDays.divide(new BigDecimal(30), 2, BigDecimal.ROUND_HALF_UP));
            }
            
            // 累计花费
            BigDecimal totalSpent = records.stream()
                .map(EyeglassRecordVO::getTotalPrice)
                .filter(price -> price != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.setTotalSpent(totalSpent);
            
            // 最新度数
            EyeglassRecordVO latestRecord = records.get(0);
            statistics.setLatestRightPrescription(formatPrescription(
                latestRecord.getRightSphere(), latestRecord.getRightCylinder(), latestRecord.getRightAxis()));
            statistics.setLatestLeftPrescription(formatPrescription(
                latestRecord.getLeftSphere(), latestRecord.getLeftCylinder(), latestRecord.getLeftAxis()));
            
            // 建议下次检查时间（默认3个月后）
            statistics.setSuggestedNextCheck(latestRecord.getPrescriptionDate().plusMonths(3));
        }
        
        return statistics;
    }

    @Override
    public void exportEyeglassRecords(List<EyeglassRecordVO> records, OutputStream outputStream) {
        // TODO: 实现 Excel 导出功能
        log.info("导出配镜记录，记录数：{}", records.size());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPickUp(String patientId) {
        // 查询患者信息
        com.swpu.myopia_management.model.entity.Patient patient = patientService.getById(patientId);
        if (patient == null) {
            throw new RuntimeException("患者不存在");
        }
            
        // 将 isGlasses 字段设置为 0（未配镜）
        patient.setIsGlasses(0);
        patientService.updateById(patient);
            
        log.info("确认取镜成功，患者 ID: {}, isGlasses 已设置为 0", patientId);
    }

    /**
     * 将Entity转换为VO
     */
    private EyeglassRecordVO convertToVO(EyeglassRecord record) {
        EyeglassRecordVO vo = new EyeglassRecordVO();
        BeanUtils.copyProperties(record, vo);
        
        // 获取对应的处方信息
        List<EyeglassPrescription> prescriptions = eyeglassPrescriptionService.getByEyeglassRecordId(record.getId());
        for (EyeglassPrescription prescription : prescriptions) {
            if ("R".equals(prescription.getEyeSide())) {
                vo.setRightSphere(prescription.getSphere());
                vo.setRightCylinder(prescription.getCylinder());
                vo.setRightAxis(prescription.getAxis());
                vo.setRightVisualAcuity(prescription.getVisualAcuity());
                vo.setRightAdd(prescription.getAddition());
            } else if ("L".equals(prescription.getEyeSide())) {
                vo.setLeftSphere(prescription.getSphere());
                vo.setLeftCylinder(prescription.getCylinder());
                vo.setLeftAxis(prescription.getAxis());
                vo.setLeftVisualAcuity(prescription.getVisualAcuity());
                vo.setLeftAdd(prescription.getAddition());
            }
        }
        
        return vo;
    }

    /**
     * 格式化处方显示
     */
    private String formatPrescription(BigDecimal sphere, BigDecimal cylinder, Integer axis) {
        if (sphere == null) return "";
        
        StringBuilder sb = new StringBuilder();
        sb.append("S:").append(sphere);
        
        if (cylinder != null && cylinder.compareTo(BigDecimal.ZERO) != 0) {
            sb.append(" C:").append(cylinder);
            if (axis != null) {
                sb.append(" A:").append(axis);
            }
        }
        
        return sb.toString();
    }
}