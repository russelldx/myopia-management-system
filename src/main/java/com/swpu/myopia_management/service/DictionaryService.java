package com.swpu.myopia_management.service;

import com.swpu.myopia_management.model.vo.DictionaryVO;

import java.util.List;

/**
 * DictionaryService
 * 字典服务
 */
public interface DictionaryService {
    List<DictionaryVO> getDiagnosisTypeDictionary();


    List<DictionaryVO> getOpticalDictionaryWithMyopia();

    List<DictionaryVO> getOpticalDictionaryWithoutMyopia();

    List<DictionaryVO> getDrugDictionary();

    List<DictionaryVO> getVisualTrainingDictionary();

    List<DictionaryVO> getEnvironmentDictionary();


    List<DictionaryVO> getReviewTimeDictionary();

    List<DictionaryVO> getTreatmentTypeDictionary();
}
