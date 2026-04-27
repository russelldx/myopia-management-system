package com.swpu.myopia_management.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.annotation.NotifyMessage;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.mapper.VisualFunctionTestMapper;
import com.swpu.myopia_management.model.entity.VisualFunctionTest;
import com.swpu.myopia_management.service.VisualFunctionTestService;
import com.swpu.myopia_management.model.dto.VisualFunctionTestCreateDTO;
import org.springframework.stereotype.Service;



@Service
public class VisualFunctionTestServiceImpl extends ServiceImpl<VisualFunctionTestMapper, VisualFunctionTest> implements VisualFunctionTestService {

    @Override
    @NotifyMessage(MessageEnum.REPORT_GENERATE)
    public String createVisualFunctionTest(VisualFunctionTestCreateDTO createDTO) {
        VisualFunctionTest test = new VisualFunctionTest();
        
        // 基本信息
        test.setPatientId(createDTO.getPatientId());
        test.setExamDate(createDTO.getExamDate());
        test.setWorth4DotDistant(createDTO.getWorth4DotDistant());
        test.setWorth4DotNear(createDTO.getWorth4DotNear());
        test.setDistantStereoVision(createDTO.getDistantStereoVision());
        test.setNearStereoVision(createDTO.getNearStereoVision());
        test.setCoverTest(createDTO.getCoverTest());
        test.setDistancePhoria(createDTO.getDistancePhoria());
        test.setNearPhoria(createDTO.getNearPhoria());
        test.setNpc(createDTO.getNpc());
        test.setDistanceBi(createDTO.getDistanceBi());
        test.setDistanceBo(createDTO.getDistanceBo());
        test.setNearBi(createDTO.getNearBi());
        test.setNearBo(createDTO.getNearBo());
        test.setAddPlus100(createDTO.getAddPlus100());
        test.setAddMinus100(createDTO.getAddMinus100());
        test.setAcaRatio(createDTO.getAcaRatio());
        test.setNra(createDTO.getNra());
        test.setBcc(createDTO.getBcc());
        test.setPra(createDTO.getPra());
        test.setOdAccommodationAmplitude(createDTO.getOdAccommodationAmplitude());
        test.setOsAccommodationAmplitude(createDTO.getOsAccommodationAmplitude());
        test.setOuAccommodationAmplitude(createDTO.getOuAccommodationAmplitude());
        test.setOdAccommodationFacility(createDTO.getOdAccommodationFacility());
        test.setOsAccommodationFacility(createDTO.getOsAccommodationFacility());
        test.setOuAccommodationFacility(createDTO.getOuAccommodationFacility());
        test.setVisualFunctionDiagnosis(createDTO.getVisualFunctionDiagnosis());
        
        this.save(test);
        return test.getId();
    }
}