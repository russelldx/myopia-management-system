package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.mapper.EyeglassPrescriptionMapper;
import com.swpu.myopia_management.model.entity.EyeglassPrescription;
import com.swpu.myopia_management.model.dto.PrescriptionGenerateDTO;
import com.swpu.myopia_management.service.EyeglassPrescriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 配镜处方服务实现类
 */
@Service
@Slf4j
public class EyeglassPrescriptionServiceImpl extends ServiceImpl<EyeglassPrescriptionMapper, EyeglassPrescription> implements EyeglassPrescriptionService {

    @Override
    public String generatePrescription(PrescriptionGenerateDTO generateDTO) {
        // 创建右眼处方
        if (generateDTO.getRightSphere() != null) {
            EyeglassPrescription rightPrescription = new EyeglassPrescription();
            rightPrescription.setPatientId(generateDTO.getPatientId());
            rightPrescription.setEyeSide("R");
            rightPrescription.setSphere(generateDTO.getRightSphere());
            rightPrescription.setCylinder(generateDTO.getRightCylinder());
            rightPrescription.setAxis(generateDTO.getRightAxis());
            rightPrescription.setVisualAcuity(generateDTO.getRightVisualAcuity());
            rightPrescription.setAddition(generateDTO.getRightAdd());

            
            this.save(rightPrescription);
            log.info("右眼处方生成成功，ID: {}", rightPrescription.getId());
        }
        
        // 创建左眼处方
        if (generateDTO.getLeftSphere() != null) {
            EyeglassPrescription leftPrescription = new EyeglassPrescription();
            leftPrescription.setPatientId(generateDTO.getPatientId());
            leftPrescription.setEyeSide("L");
            leftPrescription.setSphere(generateDTO.getLeftSphere());
            leftPrescription.setCylinder(generateDTO.getLeftCylinder());
            leftPrescription.setAxis(generateDTO.getLeftAxis());
            leftPrescription.setVisualAcuity(generateDTO.getLeftVisualAcuity());
            leftPrescription.setAddition(generateDTO.getLeftAdd());
            
            this.save(leftPrescription);
            log.info("左眼处方生成成功，ID: {}", leftPrescription.getId());
        }
        
        return "处方生成成功";
    }

    @Override
    public List<EyeglassPrescription> getByEyeglassRecordId(String eyeglassRecordId) {
        LambdaQueryWrapper<EyeglassPrescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EyeglassPrescription::getEyeglassRecordId, eyeglassRecordId)
                   .orderByAsc(EyeglassPrescription::getEyeSide);
        
        return this.list(queryWrapper);
    }
}