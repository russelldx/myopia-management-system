package com.swpu.myopia_management.service;

import com.swpu.myopia_management.model.dto.OpticalArchiveCreateDTO;
import com.swpu.myopia_management.model.dto.OpticalArchiveQueryDTO;
import com.swpu.myopia_management.model.dto.OpticalArchiveUpdateDTO;
import com.swpu.myopia_management.model.vo.OpticalArchiveDetailVO;

/**
 * 视光档案服务接口
 */
public interface OpticalArchiveService {

    /**
     * 保存视光档案（有则更新，无则创建）
     * 针对四个表进行操作：视光档案主表、视力检查表、视功能检查表、复诊记录表
     *
     * @param createDTO 视光档案数据 DTO
     * @return 档案 ID
     */
    String saveOpticalArchive(OpticalArchiveCreateDTO createDTO);

    /**
     * 查询视光档案详情
     * 主表和视力检查表查询一条记录，复查记录和视功能检查记录查询所有记录并用列表存储
     *
     * @param queryDTO 查询条件
     * @return 视光档案详情
     */
    OpticalArchiveDetailVO getOpticalArchiveDetail(OpticalArchiveQueryDTO queryDTO);

    /**
     * 根据患者 ID 查询当日视功能检查和复诊记录（用于回显）
     * 如果没有记录则返回空字段，不报错
     *
     * @param patientId 患者 ID
     * @param currentDate 当前日期
     * @return 包含当日检查记录的 VO
     */
    OpticalArchiveDetailVO getTodayExaminationRecords(String patientId, java.time.LocalDate currentDate);

    /**
     * 根据各表 ID 更新历史记录（用于历史档案修改）
     *
     * @param updateDTO 更新数据 DTO
     */
    void updateHistoricalRecords(OpticalArchiveUpdateDTO updateDTO);

    /**
     * 删除视光档案
     *
     * @param patientId 患者 ID
     * @return 是否成功
     */
    boolean deleteOpticalArchive(String patientId);

    /**
     * 根据 ID 查询复诊记录详情
     *
     * @param recordId 复诊记录 ID
     * @return 复诊记录详情 VO
     */
    OpticalArchiveDetailVO.FollowupRecordVO getFollowupRecordById(String recordId);

    /**
     * 根据 ID 查询视功能检查记录详情
     *
     * @param testId 视功能检查记录 ID
     * @return 视功能检查记录详情 VO
     */
    OpticalArchiveDetailVO.VisualFunctionTestVO getVisualFunctionTestById(String testId);

    /**
     * 开始诊疗
     * @param patientId 患者 id
     * @param appointmentId 预约记录 id
     */
    void startTreatment(String patientId, String appointmentId);
}
