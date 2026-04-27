package com.swpu.myopia_management.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.swpu.myopia_management.constant.DiagnosisType;
import com.swpu.myopia_management.constant.TreatmentCodeEnum;
import com.swpu.myopia_management.constant.TreatmentTypeEnum;
import com.swpu.myopia_management.model.vo.DictionaryVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.DictionaryPrefix;
import com.swpu.myopia_management.service.DictionaryService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DictionaryServiceImpl
 * 字典服务实现类
 * @author russell
 * @date 2026/2/5
 */
@Service
public class DictionaryServiceImpl implements DictionaryService {
    @Resource
    private RedisService redisService;

    @PostConstruct
    public void initCache() {
        loadDiagnosisTypeDictionary();
        loadOpticalDictionaryWithMyopia();
        loadOpticalDictionaryWithoutMyopia();
        loadDrugDictionary();
        loadVisualTrainingDictionary();
        loadEnvironmentDictionary();
        loadReviewTimeDictionary();
        loadTreatmentTypeDictionary();
    }

    /**
     * 获取复查时间字典
     * @return 复查时间字典
     */
    @Override
    public List<DictionaryVO> getReviewTimeDictionary() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "review:time", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadReviewTimeDictionary();
    }

    /**
     * 获取干预类型字典
     * @return 干预类型字典
     */
    @Override
    public List<DictionaryVO> getTreatmentTypeDictionary() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "type", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadTreatmentTypeDictionary();
    }

    /**
     * 获取诊断类型字典
     * @return 诊断类型字典
     */
    @Override
    public List<DictionaryVO> getDiagnosisTypeDictionary() {
        // 查缓存
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.DEFAULT, "diagnosis:type", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadDiagnosisTypeDictionary();
    }

    /**
     * 光学干预(有近视)字典
     */
    @Override
    public List<DictionaryVO> getOpticalDictionaryWithMyopia() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "with:myopia", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadOpticalDictionaryWithMyopia();
    }

    /**
     * 光学干预(无近视)字典
     */
    @Override
    public List<DictionaryVO> getOpticalDictionaryWithoutMyopia() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "without:myopia", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadOpticalDictionaryWithoutMyopia();
    }

    /**
     * 药物干预字典
     */
    @Override
    public List<DictionaryVO> getDrugDictionary() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "drug", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadDrugDictionary();
    }

    /**
     * 视力训练字典
     */
    @Override
    public List<DictionaryVO> getVisualTrainingDictionary() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "visual:training", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadVisualTrainingDictionary();
    }

    /**
     * 环境干预字典
     */
    @Override
    public List<DictionaryVO> getEnvironmentDictionary() {
        List<DictionaryVO> list = redisService.getList(DictionaryPrefix.TREATMENT, "environment", DictionaryVO.class);
        if (list != null) {
            return list;
        }
        return loadEnvironmentDictionary();
    }

    private List<DictionaryVO> loadDiagnosisTypeDictionary() {
        List<DictionaryVO> list = Arrays.stream(DiagnosisType.values())
                .map(d -> new DictionaryVO(d.getCode(), d.getDescription()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.DEFAULT, "diagnosis:type", list);
        return list;
    }

    private List<DictionaryVO> loadOpticalDictionaryWithMyopia() {
        List<DictionaryVO> list = Arrays.stream(TreatmentCodeEnum.values())
                .filter(t -> t.getIsMyopiaGlasses() != null && t.getIsMyopiaGlasses())
                .map(t -> new DictionaryVO(t.getCode(),
                        TreatmentCodeEnum.Node.builder()
                                .name(t.getName())
                                .treatmentType(t.getTreatmentTypeEnum().getDescription())
                                .reviewRule(t.getReviewRule())
                                .defaultRemark(t.getDefaultRemark())
                                .build()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "with:myopia", list);
        return list;
    }

    private List<DictionaryVO> loadOpticalDictionaryWithoutMyopia() {
        List<DictionaryVO> list = Arrays.stream(TreatmentCodeEnum.values())
                .filter(t -> t.getIsMyopiaGlasses() != null && !t.getIsMyopiaGlasses())
                .map(t -> new DictionaryVO(t.getCode(),
                        TreatmentCodeEnum.Node.builder()
                                .name(t.getName())
                                .treatmentType(t.getTreatmentTypeEnum().getDescription())
                                .reviewRule(t.getReviewRule())
                                .defaultRemark(t.getDefaultRemark())
                                .build()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "without:myopia", list);
        return list;
    }


    private List<DictionaryVO> loadDrugDictionary() {
        List<DictionaryVO> list = Arrays.stream(TreatmentCodeEnum.values())
                .filter(t -> t.getTreatmentTypeEnum().equals(TreatmentTypeEnum.DRUG_INTERVENTION))
                .map(t -> new DictionaryVO(t.getCode(),
                        TreatmentCodeEnum.Node.builder()
                                .name(t.getName())
                                .treatmentType(t.getTreatmentTypeEnum().getDescription())
                                .reviewRule(t.getReviewRule())
                                .defaultRemark(t.getDefaultRemark())
                                .build()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "drug", list);
        return list;
    }

    private List<DictionaryVO> loadVisualTrainingDictionary() {
        List<DictionaryVO> list = Arrays.stream(TreatmentCodeEnum.values())
                .filter(t -> t.getTreatmentTypeEnum().equals(TreatmentTypeEnum.VISUAL_TRAINING))
                .map(t -> new DictionaryVO(t.getCode(),
                        TreatmentCodeEnum.Node.builder()
                                .name(t.getName())
                                .treatmentType(t.getTreatmentTypeEnum().getDescription())
                                .reviewRule(t.getReviewRule())
                                .defaultRemark(t.getDefaultRemark())
                                .build()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "visual:training", list);
        return list;
    }

    private List<DictionaryVO> loadEnvironmentDictionary() {
        List<DictionaryVO> list = Arrays.stream(TreatmentCodeEnum.values())
                .filter(t -> t.getTreatmentTypeEnum().equals(TreatmentTypeEnum.ENVIRONMENTAL_INTERVENTION))
                .map(t -> new DictionaryVO(t.getCode(),
                        TreatmentCodeEnum.Node.builder()
                                .name(t.getName())
                                .treatmentType(t.getTreatmentTypeEnum().getDescription())
                                .reviewRule(t.getReviewRule())
                                .defaultRemark(t.getDefaultRemark())
                                .build()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "environment", list);
        return list;
    }

    private List<DictionaryVO> loadReviewTimeDictionary() {
        List<DictionaryVO> list = Arrays.stream(TreatmentCodeEnum.DefaultReviewRule.values())
                .map(r -> new DictionaryVO(r.getCode(), r.getMessage()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "review:time", list);
        return list;
    }

    private List<DictionaryVO> loadTreatmentTypeDictionary() {
        List<DictionaryVO> list = Arrays.stream(TreatmentTypeEnum.values())
                .map(t -> new DictionaryVO(t.getCode(), t.getDescription()))
                .collect(Collectors.toList());
        redisService.setList(DictionaryPrefix.TREATMENT, "type", list);
        return list;
    }
}
