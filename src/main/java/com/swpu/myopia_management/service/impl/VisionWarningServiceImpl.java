package com.swpu.myopia_management.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.service.MessageService;
import com.swpu.myopia_management.service.VisionWarningService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * VisionWarningServiceImpl
 * 视力预警服务实现类
 * @author russell
 * @date 2026/2/28
 */
@Service
@Slf4j
public class VisionWarningServiceImpl implements VisionWarningService {
    @Resource
    private PatientMapper patientMapper;

    @Resource
    private MessageService messageService;

    /**
     * 系统启动 或者 导入学生患者信息时，查询待预警学生
     */
    @PostConstruct
    @Override
    @Async
    public void warning() {
        log.info("查询待预警学生");
        List<Patient> patients = patientMapper.selectList(new LambdaQueryWrapper<Patient>()
                .select(Patient::getId)
                .eq(Patient::getNeedWarning, 1)
                .eq(Patient::getIsWarning, 0));
        if (CollectionUtil.isEmpty(patients)) {
            log.info("无待预警学生");
        } else {
            log.info("待预警学生数量：{}", patients.size());
        }
        for (Patient patient : patients) {
            String id = patient.getId();
            messageService.sendNotification(null, id, MessageEnum.VISION_WARNING);
            patientMapper.update(new LambdaUpdateWrapper<Patient>()
                    .eq(Patient::getId, id).set(Patient::getIsWarning, 1));
        }
    }
}
