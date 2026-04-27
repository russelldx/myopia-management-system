package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.annotation.NotifyMessage;
import com.swpu.myopia_management.constant.MessageEnum;
import com.swpu.myopia_management.constant.AppointmentStateEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.*;
import com.swpu.myopia_management.model.dto.OpticalArchiveCreateDTO;
import com.swpu.myopia_management.model.dto.OpticalArchiveQueryDTO;
import com.swpu.myopia_management.model.dto.OpticalArchiveUpdateDTO;
import com.swpu.myopia_management.model.entity.*;
import com.swpu.myopia_management.model.vo.OpticalArchiveDetailVO;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.PatientLastCheckupPrefix;
import com.swpu.myopia_management.redis.key.PatientPagePrefix;
import com.swpu.myopia_management.redis.key.ReportPrefix;
import com.swpu.myopia_management.redis.key.ReservationRecordKey;

import com.swpu.myopia_management.service.*;
import com.swpu.myopia_management.service.IWeChatNotificationService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 视光档案服务实现类
 */
@Slf4j
@Service
public class OpticalArchiveServiceImpl extends ServiceImpl<VisionArchiveMapper, VisionArchive> implements OpticalArchiveService {

    @Resource
    private VisionArchiveService visionArchiveService;

    @Resource
    private VisionExaminationService visionExaminationService;

    @Resource
    private VisualFunctionTestService visualFunctionTestService;

    @Resource
    private FollowupRecordService followupRecordService;

    @Resource
    private PatientService patientService;

    @Resource
    private InstitutionService institutionService;

    @Resource
    private ParentService parentService;

    @Resource
    private AppointmentScheduleMapper appointmentScheduleMapper;

    @Resource
    private RedisService redisService;

    @Resource
    private GrowthRecordService growthRecordService;

    @Resource
    private IWeChatNotificationService weChatNotificationService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startTreatment(String patientId, String appointmentId) {
        int update = appointmentScheduleMapper.update(new LambdaUpdateWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getId, appointmentId)
                .eq(AppointmentSchedule::getPatientId, patientId)
                .eq(AppointmentSchedule::getStatus, AppointmentStateEnum.WAITING.getCode())
                .set(AppointmentSchedule::getStatus, AppointmentStateEnum.IN_PROGRESS.getCode()));
        if (update <= 0) {
            return;
        }
        
        // 创建基础视光档案
        createBasicOpticalArchive(patientId);
        
        redisService.delete(ReservationRecordKey.getByPatientId, patientId);
        redisService.delete(ReservationRecordKey.getByRecordId, appointmentId);
        // 删除患者分页缓存
        redisService.deleteByPattern(PatientPagePrefix.PATIENT_PAGE);
    }

    /**
     * 创建基础视光档案
     * @param patientId 患者ID
     */
    private void createBasicOpticalArchive(String patientId) {
        try {
            // 先查询患者基本信息
            Patient patient = patientService.getById(patientId);
            if (patient == null) {
                System.err.println("未找到患者信息: " + patientId);
                return;
            }
            
            // 构建基础档案创建DTO
            OpticalArchiveCreateDTO createDTO = new OpticalArchiveCreateDTO();
            createDTO.setPatientId(patientId);
            
            // 从患者信息中填充档案主表数据
            createDTO.setLastCheckupDate(java.time.LocalDate.now());
            createDTO.setVisitReason("初诊检查");
            
            // 计算年龄（如果需要的话）
            if (patient.getBirthDate() != null) {
                // 可以在这里添加年龄相关的字段填充逻辑
            }

            
            // 调用档案服务创建档案（走同一个通道）
            this.saveOpticalArchive(createDTO);
            
            System.out.println("为患者" + patientId + "创建基础视光档案成功");
        } catch (Exception e) {
            System.err.println("为患者" + patientId + "创建基础视光档案失败: " + e.getMessage());
            // 不中断主流程，只是记录警告
        }
    }
    
    /**
     * 格式化屈光度数据
     * @param sphere 球镜
     * @param cylinder 柱镜
     * @param axis 轴位
     * @return 格式化的屈光度字符串
     */
    private String formatRefractionData(BigDecimal sphere, BigDecimal cylinder, Integer axis) {
        if (sphere == null && cylinder == null) {
            return null;
        }
        
        StringBuilder sb = new StringBuilder();
        if (sphere != null) {
            sb.append("S:").append(sphere);
        }
        if (cylinder != null) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("C:").append(cylinder);
        }
        if (axis != null) {
            if (sb.length() > 0) sb.append(" ");
            sb.append("A:").append(axis);
        }
        
        return sb.toString();
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    @NotifyMessage(MessageEnum.REPORT_GENERATE)
    public String saveOpticalArchive(OpticalArchiveCreateDTO createDTO) {
        log.info("开始保存视光档案，患者 ID: {}", createDTO.getPatientId());
    
        // 验证患者是否存在
        Patient patient = patientService.getById(createDTO.getPatientId());
        if (patient == null) {
            throw new BusinessException("患者不存在");
        }
    
        // 检查是否已存在档案
        VisionArchive existingArchive = getVisionArchiveByPatientId(createDTO.getPatientId());
            
        try {
            String archiveId;
            
            if (existingArchive != null) {
                // 更新模式
                log.info("检测到已有档案，执行更新操作，档案 ID: {}", existingArchive.getId());
                updateExistingArchive(existingArchive, createDTO);
                archiveId = existingArchive.getId();
            } else {
                // 创建模式
                log.info("未检测到档案，执行创建操作");
                archiveId = createNewArchive(createDTO);
            }
            
            // 清理该患者的报告缓存（因为检查数据已更新）
            redisService.delete(ReportPrefix.PARENT_REPORT, createDTO.getPatientId());
            redisService.delete(ReportPrefix.DOCTOR_REPORT, createDTO.getPatientId());
            log.info("已清除患者{}的报告缓存", createDTO.getPatientId());
                
            return archiveId;
        } catch (Exception e) {
            log.error("保存视光档案失败", e);
            throw new BusinessException("保存视光档案失败：" + e.getMessage());
        }
    }

    /**
     * 创建新的视光档案
     */
    private String createNewArchive(OpticalArchiveCreateDTO createDTO) {
        // 1. 创建视光档案主表记录
        VisionArchive visionArchive = new VisionArchive();
        BeanUtil.copyProperties(createDTO, visionArchive);
            
        // 设置检查日期相关字段
        if (createDTO.getVisionExamination() != null && createDTO.getVisionExamination().getExaminationDate() != null) {
            // 首次创建时，最后检查日期设置为本次检查日期
            visionArchive.setLastCheckupDate(createDTO.getVisionExamination().getExaminationDate());
            log.info("创建档案，设置最后检查日期：{}", visionArchive.getLastCheckupDate());
            
            // 清除该患者的最近检查日期缓存（因为创建了新的检查记录）
            redisService.delete(PatientLastCheckupPrefix.PATIENT_LAST_CHECKUP, createDTO.getPatientId());
            log.info("已清除患者{}的最近检查日期缓存", createDTO.getPatientId());
        }
            
        visionArchiveService.save(visionArchive);
        log.info("视光档案主表创建成功，ID: {}", visionArchive.getId());
    
        // 2. 创建视力检查记录
        if (createDTO.getVisionExamination() != null) {
            VisionExamination visionExam = buildVisionExamination(createDTO.getVisionExamination(), createDTO.getPatientId());
            visionExaminationService.save(visionExam);
            log.info("视力检查记录创建成功，ID: {}", visionExam.getId());
            
            // 同步更新患者表和眼轴变化表
            LocalDate checkupDate = createDTO.getVisionExamination().getExaminationDate();
            syncUpdatePatientAndGrowthRecord(createDTO.getPatientId(), visionExam, checkupDate);
        }
    
        // 3. 创建视功能检查记录（如果存在）
        if (createDTO.getVisualFunctionTest() != null) {
            VisualFunctionTest visualFuncTest = buildVisualFunctionTest(createDTO.getVisualFunctionTest(), createDTO.getPatientId());
            visualFunctionTestService.save(visualFuncTest);
            log.info("视功能检查记录创建成功，ID: {}", visualFuncTest.getId());
        }
    
        // 4. 创建复诊记录（如果存在）
        if (createDTO.getFollowupRecord() != null) {
            FollowupRecord followupRecord = buildFollowupRecord(createDTO.getFollowupRecord(), createDTO.getPatientId());
            followupRecordService.save(followupRecord);
            log.info("复诊记录创建成功，ID: {}", followupRecord.getId());
            
            // 同步更新患者表和眼轴变化表
            LocalDate recordDate = createDTO.getFollowupRecord().getRecordDate();
            syncUpdatePatientAndGrowthRecordFromFollowup(createDTO.getPatientId(), followupRecord, recordDate);
        }
    
        log.info("视光档案创建完成，档案 ID: {}", visionArchive.getId());
        return visionArchive.getId();
    }

    /**
     * 更新已存在的视光档案
     */
    private void updateExistingArchive(VisionArchive existingArchive, OpticalArchiveCreateDTO createDTO) {
        String archiveId = existingArchive.getId();
            
        // 获取最新的视力检查记录，用于更新检查日期字段
        VisionExamination latestVisionExam = getLatestVisionExamination(createDTO.getPatientId());
        LocalDate currentCheckupDate = null;
            
        // 如果本次提交包含视力检查数据，使用本次检查日期
        if (createDTO.getVisionExamination() != null && createDTO.getVisionExamination().getExaminationDate() != null) {
            currentCheckupDate = createDTO.getVisionExamination().getExaminationDate();
        } else if (latestVisionExam != null && latestVisionExam.getExaminationDate() != null) {
            // 否则使用已有最新检查日期
            currentCheckupDate = latestVisionExam.getExaminationDate();
        }
            
        // 更新检查日期相关字段
        if (currentCheckupDate != null) {
            // 将当前的 lastCheckupDate 保存为 previousCheckupDate（上次检查日期）
            existingArchive.setPreviousCheckupDate(existingArchive.getLastCheckupDate());
            // 更新 lastCheckupDate 为当前检查日期
            existingArchive.setLastCheckupDate(currentCheckupDate);
            log.info("更新检查日期字段：上次检查日期={}, 最后检查日期={}", existingArchive.getPreviousCheckupDate(), existingArchive.getLastCheckupDate());
            
            // 清除该患者的最近检查日期缓存（因为lastCheckupDate被修改了）
            redisService.delete(PatientLastCheckupPrefix.PATIENT_LAST_CHECKUP, createDTO.getPatientId());
            log.info("已清除患者{}的最近检查日期缓存", createDTO.getPatientId());
        }
            
        // 1. 更新视光档案主表
        BeanUtil.copyProperties(createDTO, existingArchive);
        existingArchive.setUpdatedAt(LocalDateTime.now());
        visionArchiveService.updateById(existingArchive);
        log.info("视光档案主表更新成功，ID: {}", archiveId);
    
        // 2. 更新或创建视力检查记录
        if (createDTO.getVisionExamination() != null) {
            VisionExamination existingVisionExam = getLatestVisionExamination(createDTO.getPatientId());
            
            if (existingVisionExam != null) {
                // 更新现有记录
                updateVisionExamination(existingVisionExam, createDTO.getVisionExamination());
                visionExaminationService.updateById(existingVisionExam);
                log.info("视力检查记录更新成功，ID: {}", existingVisionExam.getId());
                
                // 同步更新患者表和眼轴变化表
                syncUpdatePatientAndGrowthRecord(createDTO.getPatientId(), existingVisionExam, currentCheckupDate);
            } else {
                // 创建新记录
                VisionExamination visionExam = buildVisionExamination(createDTO.getVisionExamination(), createDTO.getPatientId());
                visionExaminationService.save(visionExam);
                log.info("视力检查记录创建成功，ID: {}", visionExam.getId());
                
                // 同步更新患者表和眼轴变化表
                syncUpdatePatientAndGrowthRecord(createDTO.getPatientId(), visionExam, currentCheckupDate);
            }
        }
    
        // 3. 智能处理视功能检查记录：根据检查日期判断是更新还是创建
        if (createDTO.getVisualFunctionTest() != null) {
            handleVisualFunctionTest(createDTO.getPatientId(), 
                    createDTO.getVisualFunctionTest());
        }
    
        // 4. 智能处理复诊记录：根据复诊日期判断是更新还是创建
        if (createDTO.getFollowupRecord() != null) {
            handleFollowupRecord(createDTO.getPatientId(), 
                    createDTO.getFollowupRecord());
        }
    
        log.info("视光档案更新完成，档案 ID: {}", archiveId);
    }

    @Override
    public OpticalArchiveDetailVO getOpticalArchiveDetail(OpticalArchiveQueryDTO queryDTO) {
        log.info("查询视光档案详情，患者ID: {}", queryDTO.getPatientId());

        // 查询视光档案主表
        VisionArchive visionArchive = getVisionArchiveByPatientId(queryDTO.getPatientId());
        if (visionArchive == null) {
            //返回空对象
            log.info("未找到该患者对应的视光档案");
            return new OpticalArchiveDetailVO();
        }

        OpticalArchiveDetailVO detailVO = new OpticalArchiveDetailVO();
        BeanUtil.copyProperties(visionArchive, detailVO);
        
        // 填充患者基本信息
        fillPatientBasicInfo(detailVO, queryDTO.getPatientId());
        
        if (visionArchive.getCreatedAt() != null) {
            detailVO.setCreatedAt(visionArchive.getCreatedAt().format(DATE_FORMATTER));
        }
        if (visionArchive.getUpdatedAt() != null) {
            detailVO.setUpdatedAt(visionArchive.getUpdatedAt().format(DATE_FORMATTER));
        }

        // 查询最新的视力检查记录（只查一条）
        if (Boolean.TRUE.equals(queryDTO.getIncludeVisionExamination())) {
            VisionExamination latestVisionExam = getLatestVisionExamination(queryDTO.getPatientId());
            if (latestVisionExam != null) {
                OpticalArchiveDetailVO.VisionExaminationVO visionExamVO = convertToVisionExamVO(latestVisionExam);
                detailVO.setVisionExaminations(visionExamVO);
            }
        }

        // 查询所有视功能检查记录
        if (Boolean.TRUE.equals(queryDTO.getIncludeVisualFunctionTest())) {
            LambdaQueryWrapper<VisualFunctionTest> visualFuncWrapper = new LambdaQueryWrapper<>();
            visualFuncWrapper.eq(VisualFunctionTest::getPatientId, queryDTO.getPatientId())
                    .orderByDesc(VisualFunctionTest::getExamDate);
            List<VisualFunctionTest> visualFuncTests = visualFunctionTestService.list(visualFuncWrapper);
            
            List<OpticalArchiveDetailVO.VisualFunctionTestVO> visualFuncVOs = visualFuncTests.stream()
                    .map(this::convertToVisualFuncVO)
                    .collect(Collectors.toList());
            detailVO.setVisualFunctionTests(visualFuncVOs);
        }

        // 查询所有复诊记录
        if (Boolean.TRUE.equals(queryDTO.getIncludeFollowupRecord())) {
            LambdaQueryWrapper<FollowupRecord> followupWrapper = new LambdaQueryWrapper<>();
            followupWrapper.eq(FollowupRecord::getPatientId, queryDTO.getPatientId())
                    .orderByDesc(FollowupRecord::getRecordDate);
            List<FollowupRecord> followupRecords = followupRecordService.list(followupWrapper);
            
            List<OpticalArchiveDetailVO.FollowupRecordVO> followupVOs = followupRecords.stream()
                    .map(this::convertToFollowupVO)
                    .collect(Collectors.toList());
            detailVO.setFollowupRecords(followupVOs);
        }

        log.info("视光档案详情查询完成");
        return detailVO;
    }



    @Override
    public OpticalArchiveDetailVO.FollowupRecordVO getFollowupRecordById(String recordId) {
        log.info("根据 ID 查询复诊记录，recordId: {}", recordId);
        
        // 查询复诊记录
        FollowupRecord followupRecord = followupRecordService.getById(recordId);
        if (followupRecord == null) {
            throw new BusinessException("复诊记录不存在");
        }
        
        // 转换为 VO
        OpticalArchiveDetailVO.FollowupRecordVO followupVO = convertToFollowupVO(followupRecord);
        
        log.info("复诊记录详情查询成功，recordId: {}", recordId);
        return followupVO;
    }

    @Override
    public OpticalArchiveDetailVO.VisualFunctionTestVO getVisualFunctionTestById(String testId) {
        log.info("根据 ID 查询视功能检查记录，testId: {}", testId);
        
        // 查询视功能检查记录
        VisualFunctionTest visualFunctionTest = visualFunctionTestService.getById(testId);
        if (visualFunctionTest == null) {
            throw new BusinessException("视功能检查记录不存在");
        }
        
        // 转换为 VO
        OpticalArchiveDetailVO.VisualFunctionTestVO testVO = convertToVisualFuncVO(visualFunctionTest);
        
        log.info("视功能检查记录详情查询成功，testId: {}", testId);
        return testVO;
    }

    @Override
    public OpticalArchiveDetailVO getTodayExaminationRecords(String patientId, LocalDate currentDate) {
        log.info("查询患者{}的检查记录", patientId);
        
        // 创建返回对象
        OpticalArchiveDetailVO result = new OpticalArchiveDetailVO();
        result.setPatientId(patientId);
        
        // 1. 查询档案主表信息（唯一数据，不需要按日期过滤）
        VisionArchive archive = getVisionArchiveByPatientId(patientId);
        if (archive != null) {
            // 填充档案主表字段
            fillArchiveInfo(result, archive);
            log.info("查询到档案主表信息，ID: {}", archive.getId());
        } else {
            log.info("未查询到档案主表信息");
        }
        
        // 2. 查询初诊检查表数据（唯一数据，取最新的检查记录）
        VisionExamination latestExamination = getLatestVisionExamination(patientId);
        if (latestExamination != null) {
            OpticalArchiveDetailVO.VisionExaminationVO examVO = convertToVisionExamVO(latestExamination);
            result.setVisionExaminations(examVO);
            log.info("查询到初诊检查表数据，ID: {}", latestExamination.getId());
        } else {
            log.info("未查询到初诊检查表数据");
        }
        
        // 3. 查询当日的视功能检查记录
        if (currentDate != null) {
            LambdaQueryWrapper<VisualFunctionTest> visualFuncWrapper = new LambdaQueryWrapper<>();
            visualFuncWrapper.eq(VisualFunctionTest::getPatientId, patientId)
                    .eq(VisualFunctionTest::getExamDate, currentDate)
                    .orderByDesc(VisualFunctionTest::getCreatedAt)
                    .last("LIMIT 1");
            VisualFunctionTest visualFunctionTest = visualFunctionTestService.getOne(visualFuncWrapper);
            
            if (visualFunctionTest != null) {
                OpticalArchiveDetailVO.VisualFunctionTestVO testVO = convertToVisualFuncVO(visualFunctionTest);
                result.setVisualFunctionTests(List.of(testVO));
                log.info("查询到当日视功能检查记录，ID: {}", visualFunctionTest.getId());
            } else {
                log.info("未查询到当日视功能检查记录");
            }
            
            // 4. 查询当日的复诊记录
            LambdaQueryWrapper<FollowupRecord> followupWrapper = new LambdaQueryWrapper<>();
            followupWrapper.eq(FollowupRecord::getPatientId, patientId)
                    .eq(FollowupRecord::getRecordDate, currentDate)
                    .orderByDesc(FollowupRecord::getCreatedAt)
                    .last("LIMIT 1");
            FollowupRecord followupRecord = followupRecordService.getOne(followupWrapper);
            
            if (followupRecord != null) {
                OpticalArchiveDetailVO.FollowupRecordVO followupVO = convertToFollowupVO(followupRecord);
                result.setFollowupRecords(List.of(followupVO));
                log.info("查询到当日复诊记录，ID: {}", followupRecord.getId());
            } else {
                log.info("未查询到当日复诊记录");
            }
        }
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateHistoricalRecords(OpticalArchiveUpdateDTO updateDTO) {
        log.info("开始更新历史记录，档案 ID: {}", updateDTO.getArchiveId());
        
        // 验证档案是否存在
        VisionArchive archive = visionArchiveService.getById(updateDTO.getArchiveId());
        if (archive == null) {
            throw new BusinessException("视光档案不存在");
        }
        
        try {
            // 更新视力检查记录
            if (updateDTO.getVisionExaminationId() != null && updateDTO.getVisionExamination() != null) {
                VisionExamination existingVisionExam = visionExaminationService.getById(updateDTO.getVisionExaminationId());
                if (existingVisionExam != null) {
                    updateVisionExamination(existingVisionExam, updateDTO.getVisionExamination());
                    visionExaminationService.updateById(existingVisionExam);
                    log.info("视力检查记录更新成功，ID: {}", updateDTO.getVisionExaminationId());
                } else {
                    log.warn("视力检查记录不存在，跳过更新，ID: {}", updateDTO.getVisionExaminationId());
                }
            }
            
            // 更新视功能检查记录
            if (updateDTO.getVisualFunctionTestId() != null && updateDTO.getVisualFunctionTest() != null) {
                VisualFunctionTest existingTest = visualFunctionTestService.getById(updateDTO.getVisualFunctionTestId());
                if (existingTest != null) {
                    updateVisualFunctionTest(existingTest, updateDTO.getVisualFunctionTest());
                    visualFunctionTestService.updateById(existingTest);
                    log.info("视功能检查记录更新成功，ID: {}", updateDTO.getVisualFunctionTestId());
                } else {
                    log.warn("视功能检查记录不存在，跳过更新，ID: {}", updateDTO.getVisualFunctionTestId());
                }
            }
            
            // 更新复诊记录
            if (updateDTO.getFollowupRecordId() != null && updateDTO.getFollowupRecord() != null) {
                FollowupRecord existingRecord = followupRecordService.getById(updateDTO.getFollowupRecordId());
                if (existingRecord != null) {
                    updateFollowupRecord(existingRecord, updateDTO.getFollowupRecord());
                    followupRecordService.updateById(existingRecord);
                    log.info("复诊记录更新成功，ID: {}", updateDTO.getFollowupRecordId());
                } else {
                    log.warn("复诊记录不存在，跳过更新，ID: {}", updateDTO.getFollowupRecordId());
                }
            }
            
            log.info("历史记录更新完成");
        } catch (Exception e) {
            log.error("更新历史记录失败", e);
            throw new BusinessException("更新历史记录失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOpticalArchive(String patientId) {
        log.info("删除视光档案，患者ID: {}", patientId);

        VisionArchive existingArchive = getVisionArchiveByPatientId(patientId);
        if (existingArchive == null) {
            throw new BusinessException("视光档案不存在");
        }

        try {
            // 删除相关检查记录
            visionExaminationService.remove(new LambdaQueryWrapper<VisionExamination>()
                    .eq(VisionExamination::getPatientId, patientId));
            
            visualFunctionTestService.remove(new LambdaQueryWrapper<VisualFunctionTest>()
                    .eq(VisualFunctionTest::getPatientId, patientId));
            
            followupRecordService.remove(new LambdaQueryWrapper<FollowupRecord>()
                    .eq(FollowupRecord::getPatientId, patientId));

            // 删除档案主表
            visionArchiveService.removeById(existingArchive.getId());

            log.info("视光档案删除成功");
            return true;
        } catch (Exception e) {
            log.error("删除视光档案失败", e);
            throw new BusinessException("删除视光档案失败: " + e.getMessage());
        }
    }

    /**
     * 根据患者ID获取视光档案
     */
    private VisionArchive getVisionArchiveByPatientId(String patientId) {
        LambdaQueryWrapper<VisionArchive> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisionArchive::getPatientId, patientId);
        return visionArchiveService.getOne(wrapper);
    }

    /**
     * 获取最新的视力检查记录
     */
    private VisionExamination getLatestVisionExamination(String patientId) {
        LambdaQueryWrapper<VisionExamination> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisionExamination::getPatientId, patientId)
               .orderByDesc(VisionExamination::getExaminationDate)
               .last("LIMIT 1");
        return visionExaminationService.getOne(wrapper);
    }

    /**
     * 更新视力检查记录
     */
   private void updateVisionExamination(VisionExamination existing, OpticalArchiveCreateDTO.VisionExaminationDTO dto) {
        // 更新基本字段
        existing.setExaminationDate(dto.getExaminationDate());
        existing.setExamType(dto.getExamType());
        existing.setDiagnosis(dto.getDiagnosis());
        existing.setRecommendations(dto.getRecommendations());
        existing.setExaminer(dto.getExaminer());
        existing.setDiagnosisSuggestions(dto.getDiagnosisSuggestions());
        existing.setRemarks(dto.getRemarks());
        existing.setAxisRatioCalculation(dto.getAxisRatioCalculation());
        existing.setWorth4Dot(dto.getWorth4Dot());
        existing.setStereopsis(dto.getStereopsis());
        existing.setDistancePhoria(dto.getDistancePhoria());
        existing.setNearPhoria(dto.getNearPhoria());
        existing.setNpc(dto.getNpc());
        existing.setOtherVisualFunction(dto.getOtherVisualFunction());
        existing.setUpdatedAt(LocalDateTime.now());

        // 更新左眼数据
        if (dto.getLeftEye() != null) {
            existing.setLeftUncorrectedDistant(dto.getLeftEye().getUncorrectedDistant());
            existing.setLeftUncorrectedDistantSign(dto.getLeftEye().getUncorrectedDistantSign());
            existing.setLeftUncorrectedNear(dto.getLeftEye().getUncorrectedNear());
            existing.setLeftUncorrectedNearSign(dto.getLeftEye().getUncorrectedNearSign());
            existing.setLeftCorrectedVision(dto.getLeftEye().getCorrectedVision());
            existing.setLeftCorrectedVisionSign(dto.getLeftEye().getCorrectedVisionSign());
            existing.setLeftPreviousPrescriptionS(dto.getLeftEye().getPreviousPrescriptionS());
            existing.setLeftPreviousPrescriptionC(dto.getLeftEye().getPreviousPrescriptionC());
            existing.setLeftPreviousPrescriptionA(dto.getLeftEye().getPreviousPrescriptionA());
            existing.setLeftPd(dto.getLeftEye().getPd());
            existing.setLeftEyePressure(dto.getLeftEye().getEyePressure());
            existing.setLeftAxialLength(dto.getLeftEye().getAxialLength());
            existing.setLeftAutoRefractionS(dto.getLeftEye().getAutoRefractionS());
            existing.setLeftAutoRefractionC(dto.getLeftEye().getAutoRefractionC());
            existing.setLeftAutoRefractionA(dto.getLeftEye().getAutoRefractionA());
            existing.setLeftSubjectiveRefractionS(dto.getLeftEye().getSubjectiveRefractionS());
            existing.setLeftSubjectiveRefractionC(dto.getLeftEye().getSubjectiveRefractionC());
            existing.setLeftSubjectiveRefractionA(dto.getLeftEye().getSubjectiveRefractionA());
            existing.setLeftSubjectiveRefractionVa(dto.getLeftEye().getSubjectiveRefractionVa());
            existing.setLeftDilatedAutoRefractionS(dto.getLeftEye().getDilatedAutoRefractionS());
            existing.setLeftDilatedAutoRefractionC(dto.getLeftEye().getDilatedAutoRefractionC());
            existing.setLeftDilatedAutoRefractionA(dto.getLeftEye().getDilatedAutoRefractionA());
            existing.setLeftDilatedSubjectiveRefractionS(dto.getLeftEye().getDilatedSubjectiveRefractionS());
            existing.setLeftDilatedSubjectiveRefractionC(dto.getLeftEye().getDilatedSubjectiveRefractionC());
            existing.setLeftDilatedSubjectiveRefractionA(dto.getLeftEye().getDilatedSubjectiveRefractionA());
            existing.setLeftDilatedSubjectiveRefractionVa(dto.getLeftEye().getDilatedSubjectiveRefractionVa());
            existing.setLeftSlitLampExam(dto.getLeftEye().getSlitLampExam());
            existing.setLeftFundusExam(dto.getLeftEye().getFundusExam());
            existing.setLeftKeratometryFlatK(dto.getLeftEye().getKeratometryFlatK());
            existing.setLeftKeratometrySteepK(dto.getLeftEye().getKeratometrySteepK());
            existing.setLeftKeratometryCornealAstigmatism(dto.getLeftEye().getKeratometryCornealAstigmatism());
            existing.setLeftPrescriptionS(dto.getLeftEye().getPrescriptionS());
            existing.setLeftPrescriptionC(dto.getLeftEye().getPrescriptionC());
            existing.setLeftPrescriptionA(dto.getLeftEye().getPrescriptionA());
            existing.setLeftPupilHeight(dto.getLeftEye().getPupilHeight());
        }

        // 更新右眼数据
        if (dto.getRightEye() != null) {
            existing.setRightUncorrectedDistant(dto.getRightEye().getUncorrectedDistant());
            existing.setRightUncorrectedDistantSign(dto.getRightEye().getUncorrectedDistantSign());
            existing.setRightUncorrectedNear(dto.getRightEye().getUncorrectedNear());
            existing.setRightUncorrectedNearSign(dto.getRightEye().getUncorrectedNearSign());
            existing.setRightCorrectedVision(dto.getRightEye().getCorrectedVision());
            existing.setRightCorrectedVisionSign(dto.getRightEye().getCorrectedVisionSign());
            existing.setRightPreviousPrescriptionS(dto.getRightEye().getPreviousPrescriptionS());
            existing.setRightPreviousPrescriptionC(dto.getRightEye().getPreviousPrescriptionC());
            existing.setRightPreviousPrescriptionA(dto.getRightEye().getPreviousPrescriptionA());
            existing.setRightPd(dto.getRightEye().getPd());
            existing.setRightEyePressure(dto.getRightEye().getEyePressure());
            existing.setRightAxialLength(dto.getRightEye().getAxialLength());
            existing.setRightAutoRefractionS(dto.getRightEye().getAutoRefractionS());
            existing.setRightAutoRefractionC(dto.getRightEye().getAutoRefractionC());
            existing.setRightAutoRefractionA(dto.getRightEye().getAutoRefractionA());
            existing.setRightSubjectiveRefractionS(dto.getRightEye().getSubjectiveRefractionS());
            existing.setRightSubjectiveRefractionC(dto.getRightEye().getSubjectiveRefractionC());
            existing.setRightSubjectiveRefractionA(dto.getRightEye().getSubjectiveRefractionA());
            existing.setRightSubjectiveRefractionVa(dto.getRightEye().getSubjectiveRefractionVa());
            existing.setRightDilatedAutoRefractionS(dto.getRightEye().getDilatedAutoRefractionS());
            existing.setRightDilatedAutoRefractionC(dto.getRightEye().getDilatedAutoRefractionC());
            existing.setRightDilatedAutoRefractionA(dto.getRightEye().getDilatedAutoRefractionA());
            existing.setRightDilatedSubjectiveRefractionS(dto.getRightEye().getDilatedSubjectiveRefractionS());
            existing.setRightDilatedSubjectiveRefractionC(dto.getRightEye().getDilatedSubjectiveRefractionC());
            existing.setRightDilatedSubjectiveRefractionA(dto.getRightEye().getDilatedSubjectiveRefractionA());
            existing.setRightDilatedSubjectiveRefractionVa(dto.getRightEye().getDilatedSubjectiveRefractionVa());
            existing.setRightSlitLampExam(dto.getRightEye().getSlitLampExam());
            existing.setRightFundusExam(dto.getRightEye().getFundusExam());
            existing.setRightKeratometryFlatK(dto.getRightEye().getKeratometryFlatK());
            existing.setRightKeratometrySteepK(dto.getRightEye().getKeratometrySteepK());
            existing.setRightKeratometryCornealAstigmatism(dto.getRightEye().getKeratometryCornealAstigmatism());
            existing.setRightPrescriptionS(dto.getRightEye().getPrescriptionS());
            existing.setRightPrescriptionC(dto.getRightEye().getPrescriptionC());
            existing.setRightPrescriptionA(dto.getRightEye().getPrescriptionA());
            existing.setRightPupilHeight(dto.getRightEye().getPupilHeight());
        }
    }

    /**
     * 构建视力检查实体
     */
   private VisionExamination buildVisionExamination(OpticalArchiveCreateDTO.VisionExaminationDTO dto, String patientId) {
        VisionExamination examination = new VisionExamination();
        examination.setPatientId(patientId);
        
        // 设置检查基本信息
        examination.setExaminationDate(dto.getExaminationDate());
        examination.setExamType(dto.getExamType());
        examination.setDiagnosis(dto.getDiagnosis());
        examination.setRecommendations(dto.getRecommendations());
        examination.setExaminer(dto.getExaminer());
        examination.setDiagnosisSuggestions(dto.getDiagnosisSuggestions());
        examination.setRemarks(dto.getRemarks());
        examination.setAxisRatioCalculation(dto.getAxisRatioCalculation());
        examination.setWorth4Dot(dto.getWorth4Dot());
        examination.setStereopsis(dto.getStereopsis());
        examination.setDistancePhoria(dto.getDistancePhoria());
        examination.setNearPhoria(dto.getNearPhoria());
        examination.setNpc(dto.getNpc());
        examination.setOtherVisualFunction(dto.getOtherVisualFunction());

        // 设置左眼数据
        if (dto.getLeftEye() != null) {
            examination.setLeftUncorrectedDistant(dto.getLeftEye().getUncorrectedDistant());
            examination.setLeftUncorrectedDistantSign(dto.getLeftEye().getUncorrectedDistantSign());
            examination.setLeftUncorrectedNear(dto.getLeftEye().getUncorrectedNear());
            examination.setLeftUncorrectedNearSign(dto.getLeftEye().getUncorrectedNearSign());
            examination.setLeftCorrectedVision(dto.getLeftEye().getCorrectedVision());
            examination.setLeftCorrectedVisionSign(dto.getLeftEye().getCorrectedVisionSign());
            examination.setLeftPreviousPrescriptionS(dto.getLeftEye().getPreviousPrescriptionS());
            examination.setLeftPreviousPrescriptionC(dto.getLeftEye().getPreviousPrescriptionC());
            examination.setLeftPreviousPrescriptionA(dto.getLeftEye().getPreviousPrescriptionA());
            examination.setLeftPd(dto.getLeftEye().getPd());
            examination.setLeftEyePressure(dto.getLeftEye().getEyePressure());
            examination.setLeftAxialLength(dto.getLeftEye().getAxialLength());
            examination.setLeftAutoRefractionS(dto.getLeftEye().getAutoRefractionS());
            examination.setLeftAutoRefractionC(dto.getLeftEye().getAutoRefractionC());
            examination.setLeftAutoRefractionA(dto.getLeftEye().getAutoRefractionA());
            examination.setLeftSubjectiveRefractionS(dto.getLeftEye().getSubjectiveRefractionS());
            examination.setLeftSubjectiveRefractionC(dto.getLeftEye().getSubjectiveRefractionC());
            examination.setLeftSubjectiveRefractionA(dto.getLeftEye().getSubjectiveRefractionA());
            examination.setLeftSubjectiveRefractionVa(dto.getLeftEye().getSubjectiveRefractionVa());
            examination.setLeftDilatedAutoRefractionS(dto.getLeftEye().getDilatedAutoRefractionS());
            examination.setLeftDilatedAutoRefractionC(dto.getLeftEye().getDilatedAutoRefractionC());
            examination.setLeftDilatedAutoRefractionA(dto.getLeftEye().getDilatedAutoRefractionA());
            examination.setLeftDilatedSubjectiveRefractionS(dto.getLeftEye().getDilatedSubjectiveRefractionS());
            examination.setLeftDilatedSubjectiveRefractionC(dto.getLeftEye().getDilatedSubjectiveRefractionC());
            examination.setLeftDilatedSubjectiveRefractionA(dto.getLeftEye().getDilatedSubjectiveRefractionA());
            examination.setLeftDilatedSubjectiveRefractionVa(dto.getLeftEye().getDilatedSubjectiveRefractionVa());
            examination.setLeftSlitLampExam(dto.getLeftEye().getSlitLampExam());
            examination.setLeftFundusExam(dto.getLeftEye().getFundusExam());
            examination.setLeftKeratometryFlatK(dto.getLeftEye().getKeratometryFlatK());
            examination.setLeftKeratometrySteepK(dto.getLeftEye().getKeratometrySteepK());
            examination.setLeftKeratometryCornealAstigmatism(dto.getLeftEye().getKeratometryCornealAstigmatism());
            examination.setLeftPrescriptionS(dto.getLeftEye().getPrescriptionS());
            examination.setLeftPrescriptionC(dto.getLeftEye().getPrescriptionC());
            examination.setLeftPrescriptionA(dto.getLeftEye().getPrescriptionA());
            examination.setLeftPupilHeight(dto.getLeftEye().getPupilHeight());
        }

        // 设置右眼数据
        if (dto.getRightEye() != null) {
            examination.setRightUncorrectedDistant(dto.getRightEye().getUncorrectedDistant());
            examination.setRightUncorrectedDistantSign(dto.getRightEye().getUncorrectedDistantSign());
            examination.setRightUncorrectedNear(dto.getRightEye().getUncorrectedNear());
            examination.setRightUncorrectedNearSign(dto.getRightEye().getUncorrectedNearSign());
            examination.setRightCorrectedVision(dto.getRightEye().getCorrectedVision());
            examination.setRightCorrectedVisionSign(dto.getRightEye().getCorrectedVisionSign());
            examination.setRightPreviousPrescriptionS(dto.getRightEye().getPreviousPrescriptionS());
            examination.setRightPreviousPrescriptionC(dto.getRightEye().getPreviousPrescriptionC());
            examination.setRightPreviousPrescriptionA(dto.getRightEye().getPreviousPrescriptionA());
            examination.setRightPd(dto.getRightEye().getPd());
            examination.setRightEyePressure(dto.getRightEye().getEyePressure());
            examination.setRightAxialLength(dto.getRightEye().getAxialLength());
            examination.setRightAutoRefractionS(dto.getRightEye().getAutoRefractionS());
            examination.setRightAutoRefractionC(dto.getRightEye().getAutoRefractionC());
            examination.setRightAutoRefractionA(dto.getRightEye().getAutoRefractionA());
            examination.setRightSubjectiveRefractionS(dto.getRightEye().getSubjectiveRefractionS());
            examination.setRightSubjectiveRefractionC(dto.getRightEye().getSubjectiveRefractionC());
            examination.setRightSubjectiveRefractionA(dto.getRightEye().getSubjectiveRefractionA());
            examination.setRightSubjectiveRefractionVa(dto.getRightEye().getSubjectiveRefractionVa());
            examination.setRightDilatedAutoRefractionS(dto.getRightEye().getDilatedAutoRefractionS());
            examination.setRightDilatedAutoRefractionC(dto.getRightEye().getDilatedAutoRefractionC());
            examination.setRightDilatedAutoRefractionA(dto.getRightEye().getDilatedAutoRefractionA());
            examination.setRightDilatedSubjectiveRefractionS(dto.getRightEye().getDilatedSubjectiveRefractionS());
            examination.setRightDilatedSubjectiveRefractionC(dto.getRightEye().getDilatedSubjectiveRefractionC());
            examination.setRightDilatedSubjectiveRefractionA(dto.getRightEye().getDilatedSubjectiveRefractionA());
            examination.setRightDilatedSubjectiveRefractionVa(dto.getRightEye().getDilatedSubjectiveRefractionVa());
            examination.setRightSlitLampExam(dto.getRightEye().getSlitLampExam());
            examination.setRightFundusExam(dto.getRightEye().getFundusExam());
            examination.setRightKeratometryFlatK(dto.getRightEye().getKeratometryFlatK());
            examination.setRightKeratometrySteepK(dto.getRightEye().getKeratometrySteepK());
            examination.setRightKeratometryCornealAstigmatism(dto.getRightEye().getKeratometryCornealAstigmatism());
            examination.setRightPrescriptionS(dto.getRightEye().getPrescriptionS());
            examination.setRightPrescriptionC(dto.getRightEye().getPrescriptionC());
            examination.setRightPrescriptionA(dto.getRightEye().getPrescriptionA());
            examination.setRightPupilHeight(dto.getRightEye().getPupilHeight());
        }

        return examination;
    }

    /**
     * 构建视功能检查实体
     */
    private VisualFunctionTest buildVisualFunctionTest(OpticalArchiveCreateDTO.VisualFunctionTestDTO dto, String patientId) {
        VisualFunctionTest visualFunctionTest = new VisualFunctionTest();
        visualFunctionTest.setPatientId(patientId);
        BeanUtil.copyProperties(dto, visualFunctionTest);
        visualFunctionTest.setExamDate(dto.getExamDate());
        return visualFunctionTest;
    }

    /**
     * 智能处理视功能检查记录：根据日期判断更新或创建
     * @param patientId 患者 ID
     * @param dto 视功能检查 DTO
     * @return 视功能检查记录 ID
     */
    private String handleVisualFunctionTest(String patientId, OpticalArchiveCreateDTO.VisualFunctionTestDTO dto) {
        // 如果检查日期为空，直接创建新记录
        if (dto.getExamDate() == null) {
            VisualFunctionTest visualFuncTest = buildVisualFunctionTest(dto, patientId);
            visualFunctionTestService.save(visualFuncTest);
            log.info("视功能检查记录创建成功（无检查日期），ID: {}", visualFuncTest.getId());
            return visualFuncTest.getId();
        }
        
        // 根据患者 ID 和检查日期查询是否已存在记录
        VisualFunctionTest existingTest = getVisualFunctionTestByDate(patientId, dto.getExamDate());
        
        if (existingTest != null) {
            // 更新现有记录
            log.info("检测到已有视功能检查记录，执行更新，日期：{}, ID: {}", dto.getExamDate(), existingTest.getId());
            updateVisualFunctionTest(existingTest, dto);
            visualFunctionTestService.updateById(existingTest);
            return existingTest.getId();
        } else {
            // 创建新记录
            log.info("未检测到视功能检查记录，执行创建，日期：{}", dto.getExamDate());
            VisualFunctionTest visualFuncTest = buildVisualFunctionTest(dto, patientId);
            visualFunctionTestService.save(visualFuncTest);
            log.info("视功能检查记录创建成功，ID: {}", visualFuncTest.getId());
            return visualFuncTest.getId();
        }
    }

    /**
     * 更新视功能检查记录
     */
    private void updateVisualFunctionTest(VisualFunctionTest existing, OpticalArchiveCreateDTO.VisualFunctionTestDTO dto) {
        existing.setExamDate(dto.getExamDate());
        existing.setWorth4DotDistant(dto.getWorth4DotDistant());
        existing.setWorth4DotNear(dto.getWorth4DotNear());
        existing.setDistantStereoVision(dto.getDistantStereoVision());
        existing.setNearStereoVision(dto.getNearStereoVision());
        existing.setCoverTest(dto.getCoverTest());
        existing.setDistancePhoria(dto.getDistancePhoria());
        existing.setNearPhoria(dto.getNearPhoria());
        existing.setNpc(dto.getNpc());
        existing.setDistanceBi(dto.getDistanceBi());
        existing.setDistanceBo(dto.getDistanceBo());
        existing.setNearBi(dto.getNearBi());
        existing.setNearBo(dto.getNearBo());
        existing.setAddPlus100(dto.getAddPlus100());
        existing.setAddMinus100(dto.getAddMinus100());
        existing.setAcaRatio(dto.getAcaRatio());
        existing.setNra(dto.getNra());
        existing.setBcc(dto.getBcc());
        existing.setPra(dto.getPra());
        existing.setOdAccommodationAmplitude(dto.getOdAccommodationAmplitude());
        existing.setOsAccommodationAmplitude(dto.getOsAccommodationAmplitude());
        existing.setOuAccommodationAmplitude(dto.getOuAccommodationAmplitude());
        existing.setOdAccommodationFacility(dto.getOdAccommodationFacility());
        existing.setOsAccommodationFacility(dto.getOsAccommodationFacility());
        existing.setOuAccommodationFacility(dto.getOuAccommodationFacility());
        existing.setVisualFunctionDiagnosis(dto.getVisualFunctionDiagnosis());
        existing.setDiagnosingDoctor(dto.getDiagnosingDoctor());
        existing.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * 根据日期获取视功能检查记录
     */
    private VisualFunctionTest getVisualFunctionTestByDate(String patientId, LocalDate examDate) {
        LambdaQueryWrapper<VisualFunctionTest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VisualFunctionTest::getPatientId, patientId)
               .eq(VisualFunctionTest::getExamDate, examDate)
               .last("LIMIT 1");
        return visualFunctionTestService.getOne(wrapper);
    }

    /**
     * 构建复诊记录实体
     */
    private FollowupRecord buildFollowupRecord(OpticalArchiveCreateDTO.FollowupRecordDTO dto, String patientId) {
        FollowupRecord followupRecord = new FollowupRecord();
        followupRecord.setPatientId(patientId);
        
        // 设置基本信息
        followupRecord.setRecordDate(dto.getRecordDate());
        followupRecord.setPatientComplaints(dto.getPatientComplaints());
        followupRecord.setOdDominantEye(dto.getOdDominantEye());
        followupRecord.setOsDominantEye(dto.getOsDominantEye());
        followupRecord.setFrameLensInspection(dto.getFrameLensInspection());
        followupRecord.setVisualFunction(dto.getVisualFunction());
        followupRecord.setWorth4Dot(dto.getWorth4Dot());
        followupRecord.setEyePosition(dto.getEyePosition());
        followupRecord.setNpc(dto.getNpc());
        followupRecord.setOtherVisualTests(dto.getOtherVisualTests());
        followupRecord.setDiagnosisSuggestions(dto.getDiagnosisSuggestions());
        followupRecord.setDiagnosingDoctor(dto.getDoctorSignature());
        followupRecord.setOldGlassesBrand(dto.getOldGlassesBrand());
        // 设置左眼数据
        if (dto.getLeftEye() != null) {
            followupRecord.setLeftUncorrectedDistant(dto.getLeftEye().getUncorrectedDistant());
            followupRecord.setLeftUncorrectedDistantSign(dto.getLeftEye().getUncorrectedDistantSign());
            followupRecord.setLeftUncorrectedNear(dto.getLeftEye().getUncorrectedNear());
            followupRecord.setLeftUncorrectedNearSign(dto.getLeftEye().getUncorrectedNearSign());
            followupRecord.setLeftCorrectedVision(dto.getLeftEye().getCorrectedVision());
            followupRecord.setLeftCorrectedVisionSign(dto.getLeftEye().getCorrectedVisionSign());
            followupRecord.setLeftPreviousPrescriptionS(dto.getLeftEye().getPreviousPrescriptionS());
            followupRecord.setLeftPreviousPrescriptionC(dto.getLeftEye().getPreviousPrescriptionC());
            followupRecord.setLeftPreviousPrescriptionA(dto.getLeftEye().getPreviousPrescriptionA());
            followupRecord.setLeftEyePressure(dto.getLeftEye().getEyePressure());
            followupRecord.setLeftAxialLength(dto.getLeftEye().getAxialLength());
            followupRecord.setLeftAutoRefractionS(dto.getLeftEye().getAutoRefractionS());
            followupRecord.setLeftAutoRefractionC(dto.getLeftEye().getAutoRefractionC());
            followupRecord.setLeftAutoRefractionA(dto.getLeftEye().getAutoRefractionA());
            followupRecord.setLeftSubjectiveRefractionS(dto.getLeftEye().getSubjectiveRefractionS());
            followupRecord.setLeftSubjectiveRefractionC(dto.getLeftEye().getSubjectiveRefractionC());
            followupRecord.setLeftSubjectiveRefractionA(dto.getLeftEye().getSubjectiveRefractionA());
            followupRecord.setLeftDilatedAutoRefractionS(dto.getLeftEye().getDilatedAutoRefractionS());
            followupRecord.setLeftDilatedAutoRefractionC(dto.getLeftEye().getDilatedAutoRefractionC());
            followupRecord.setLeftDilatedAutoRefractionA(dto.getLeftEye().getDilatedAutoRefractionA());
            followupRecord.setLeftDilatedSubjectiveRefractionS(dto.getLeftEye().getDilatedSubjectiveRefractionS());
            followupRecord.setLeftDilatedSubjectiveRefractionC(dto.getLeftEye().getDilatedSubjectiveRefractionC());
            followupRecord.setLeftDilatedSubjectiveRefractionA(dto.getLeftEye().getDilatedSubjectiveRefractionA());
            followupRecord.setLeftFundusExam(dto.getLeftEye().getFundusExam());
            followupRecord.setLeftSlitLampExam(dto.getLeftEye().getSlitLampExam());
            followupRecord.setLeftKeratometry(dto.getLeftEye().getKeratometry());
            followupRecord.setLeftCorrectDegreeD(dto.getLeftEye().getCorrectDegreeD());
            followupRecord.setLeftCorrectDegreeN(dto.getLeftEye().getCorrectDegreeN());
        }

        // 设置右眼数据
        if (dto.getRightEye() != null) {
            followupRecord.setRightUncorrectedDistant(dto.getRightEye().getUncorrectedDistant());
            followupRecord.setRightUncorrectedDistantSign(dto.getRightEye().getUncorrectedDistantSign());
            followupRecord.setRightUncorrectedNear(dto.getRightEye().getUncorrectedNear());
            followupRecord.setRightUncorrectedNearSign(dto.getRightEye().getUncorrectedNearSign());
            followupRecord.setRightCorrectedVision(dto.getRightEye().getCorrectedVision());
            followupRecord.setRightCorrectedVisionSign(dto.getRightEye().getCorrectedVisionSign());
            followupRecord.setRightPreviousPrescriptionS(dto.getRightEye().getPreviousPrescriptionS());
            followupRecord.setRightPreviousPrescriptionC(dto.getRightEye().getPreviousPrescriptionC());
            followupRecord.setRightPreviousPrescriptionA(dto.getRightEye().getPreviousPrescriptionA());
            followupRecord.setRightEyePressure(dto.getRightEye().getEyePressure());
            followupRecord.setRightAxialLength(dto.getRightEye().getAxialLength());
            followupRecord.setRightAutoRefractionS(dto.getRightEye().getAutoRefractionS());
            followupRecord.setRightAutoRefractionC(dto.getRightEye().getAutoRefractionC());
            followupRecord.setRightAutoRefractionA(dto.getRightEye().getAutoRefractionA());
            followupRecord.setRightSubjectiveRefractionS(dto.getRightEye().getSubjectiveRefractionS());
            followupRecord.setRightSubjectiveRefractionC(dto.getRightEye().getSubjectiveRefractionC());
            followupRecord.setRightSubjectiveRefractionA(dto.getRightEye().getSubjectiveRefractionA());
            followupRecord.setRightDilatedAutoRefractionS(dto.getRightEye().getDilatedAutoRefractionS());
            followupRecord.setRightDilatedAutoRefractionC(dto.getRightEye().getDilatedAutoRefractionC());
            followupRecord.setRightDilatedAutoRefractionA(dto.getRightEye().getDilatedAutoRefractionA());
            followupRecord.setRightDilatedSubjectiveRefractionS(dto.getRightEye().getDilatedSubjectiveRefractionS());
            followupRecord.setRightDilatedSubjectiveRefractionC(dto.getRightEye().getDilatedSubjectiveRefractionC());
            followupRecord.setRightDilatedSubjectiveRefractionA(dto.getRightEye().getDilatedSubjectiveRefractionA());
            followupRecord.setRightFundusExam(dto.getRightEye().getFundusExam());
            followupRecord.setRightSlitLampExam(dto.getRightEye().getSlitLampExam());
            followupRecord.setRightKeratometry(dto.getRightEye().getKeratometry());
            followupRecord.setRightCorrectDegreeD(dto.getRightEye().getCorrectDegreeD());
            followupRecord.setRightCorrectDegreeN(dto.getRightEye().getCorrectDegreeN());
        }

        return followupRecord;
    }

    /**
     * 智能处理复诊记录：根据日期判断更新或创建
     * @param patientId 患者 ID
     * @param dto 复诊记录 DTO
     * @return 复诊记录 ID
     */
    private String handleFollowupRecord(String patientId, OpticalArchiveCreateDTO.FollowupRecordDTO dto) {
        // 如果复诊日期为空，直接创建新记录
        if (dto.getRecordDate() == null) {
            FollowupRecord followupRecord = buildFollowupRecord(dto, patientId);
            followupRecordService.save(followupRecord);
            log.info("复诊记录创建成功（无复诊日期），ID: {}", followupRecord.getId());
            return followupRecord.getId();
        }
        
        // 根据患者 ID 和复诊日期查询是否已存在记录
        FollowupRecord existingRecord = getFollowupRecordByDate(patientId, dto.getRecordDate());
        
        if (existingRecord != null) {
            // 更新现有记录
            log.info("检测到已有复诊记录，执行更新，日期：{}, ID: {}", dto.getRecordDate(), existingRecord.getId());
            updateFollowupRecord(existingRecord, dto);
            followupRecordService.updateById(existingRecord);
            
            // 同步更新患者表和眼轴变化表
            syncUpdatePatientAndGrowthRecordFromFollowup(patientId, existingRecord, dto.getRecordDate());
            
            return existingRecord.getId();
        } else {
            // 创建新记录
            log.info("未检测到复诊记录，执行创建，日期：{}", dto.getRecordDate());
            FollowupRecord followupRecord = buildFollowupRecord(dto, patientId);
            followupRecordService.save(followupRecord);
            
            // 同步更新患者表和眼轴变化表
            syncUpdatePatientAndGrowthRecordFromFollowup(patientId, followupRecord, dto.getRecordDate());
            
            log.info("复诊记录创建成功，ID: {}", followupRecord.getId());
            return followupRecord.getId();
        }
    }

    /**
     * 更新复诊记录
     */
    private void updateFollowupRecord(FollowupRecord existing, OpticalArchiveCreateDTO.FollowupRecordDTO dto) {
        // 更新基本信息
        existing.setRecordDate(dto.getRecordDate());
        existing.setPatientComplaints(dto.getPatientComplaints());
        existing.setOdDominantEye(dto.getOdDominantEye());
        existing.setOsDominantEye(dto.getOsDominantEye());
        existing.setFrameLensInspection(dto.getFrameLensInspection());
        existing.setVisualFunction(dto.getVisualFunction());
        existing.setWorth4Dot(dto.getWorth4Dot());
        existing.setEyePosition(dto.getEyePosition());
        existing.setNpc(dto.getNpc());
        existing.setOtherVisualTests(dto.getOtherVisualTests());
        existing.setDiagnosisSuggestions(dto.getDiagnosisSuggestions());
        existing.setDiagnosingDoctor(dto.getDoctorSignature());
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setOldGlassesBrand(dto.getOldGlassesBrand());

        // 更新左眼数据
        if (dto.getLeftEye() != null) {
            existing.setLeftUncorrectedDistant(dto.getLeftEye().getUncorrectedDistant());
            existing.setLeftUncorrectedDistantSign(dto.getLeftEye().getUncorrectedDistantSign());
            existing.setLeftUncorrectedNear(dto.getLeftEye().getUncorrectedNear());
            existing.setLeftUncorrectedNearSign(dto.getLeftEye().getUncorrectedNearSign());
            existing.setLeftCorrectedVision(dto.getLeftEye().getCorrectedVision());
            existing.setLeftCorrectedVisionSign(dto.getLeftEye().getCorrectedVisionSign());
            existing.setLeftPreviousPrescriptionS(dto.getLeftEye().getPreviousPrescriptionS());
            existing.setLeftPreviousPrescriptionC(dto.getLeftEye().getPreviousPrescriptionC());
            existing.setLeftPreviousPrescriptionA(dto.getLeftEye().getPreviousPrescriptionA());
            existing.setLeftEyePressure(dto.getLeftEye().getEyePressure());
            existing.setLeftAxialLength(dto.getLeftEye().getAxialLength());
            existing.setLeftAutoRefractionS(dto.getLeftEye().getAutoRefractionS());
            existing.setLeftAutoRefractionC(dto.getLeftEye().getAutoRefractionC());
            existing.setLeftAutoRefractionA(dto.getLeftEye().getAutoRefractionA());
            existing.setLeftSubjectiveRefractionS(dto.getLeftEye().getSubjectiveRefractionS());
            existing.setLeftSubjectiveRefractionC(dto.getLeftEye().getSubjectiveRefractionC());
            existing.setLeftSubjectiveRefractionA(dto.getLeftEye().getSubjectiveRefractionA());
            existing.setLeftDilatedAutoRefractionS(dto.getLeftEye().getDilatedAutoRefractionS());
            existing.setLeftDilatedAutoRefractionC(dto.getLeftEye().getDilatedAutoRefractionC());
            existing.setLeftDilatedAutoRefractionA(dto.getLeftEye().getDilatedAutoRefractionA());
            existing.setLeftDilatedSubjectiveRefractionS(dto.getLeftEye().getDilatedSubjectiveRefractionS());
            existing.setLeftDilatedSubjectiveRefractionC(dto.getLeftEye().getDilatedSubjectiveRefractionC());
            existing.setLeftDilatedSubjectiveRefractionA(dto.getLeftEye().getDilatedSubjectiveRefractionA());
            existing.setLeftFundusExam(dto.getLeftEye().getFundusExam());
            existing.setLeftSlitLampExam(dto.getLeftEye().getSlitLampExam());
            existing.setLeftKeratometry(dto.getLeftEye().getKeratometry());
            existing.setLeftCorrectDegreeD(dto.getLeftEye().getCorrectDegreeD());
            existing.setLeftCorrectDegreeN(dto.getLeftEye().getCorrectDegreeN());
        }

        // 更新右眼数据
        if (dto.getRightEye() != null) {
            existing.setRightUncorrectedDistant(dto.getRightEye().getUncorrectedDistant());
            existing.setRightUncorrectedDistantSign(dto.getRightEye().getUncorrectedDistantSign());
            existing.setRightUncorrectedNear(dto.getRightEye().getUncorrectedNear());
            existing.setRightUncorrectedNearSign(dto.getRightEye().getUncorrectedNearSign());
            existing.setRightCorrectedVision(dto.getRightEye().getCorrectedVision());
            existing.setRightCorrectedVisionSign(dto.getRightEye().getCorrectedVisionSign());
            existing.setRightPreviousPrescriptionS(dto.getRightEye().getPreviousPrescriptionS());
            existing.setRightPreviousPrescriptionC(dto.getRightEye().getPreviousPrescriptionC());
            existing.setRightPreviousPrescriptionA(dto.getRightEye().getPreviousPrescriptionA());
            existing.setRightEyePressure(dto.getRightEye().getEyePressure());
            existing.setRightAxialLength(dto.getRightEye().getAxialLength());
            existing.setRightAutoRefractionS(dto.getRightEye().getAutoRefractionS());
            existing.setRightAutoRefractionC(dto.getRightEye().getAutoRefractionC());
            existing.setRightAutoRefractionA(dto.getRightEye().getAutoRefractionA());
            existing.setRightSubjectiveRefractionS(dto.getRightEye().getSubjectiveRefractionS());
            existing.setRightSubjectiveRefractionC(dto.getRightEye().getSubjectiveRefractionC());
            existing.setRightSubjectiveRefractionA(dto.getRightEye().getSubjectiveRefractionA());
            existing.setRightDilatedAutoRefractionS(dto.getRightEye().getDilatedAutoRefractionS());
            existing.setRightDilatedAutoRefractionC(dto.getRightEye().getDilatedAutoRefractionC());
            existing.setRightDilatedAutoRefractionA(dto.getRightEye().getDilatedAutoRefractionA());
            existing.setRightDilatedSubjectiveRefractionS(dto.getRightEye().getDilatedSubjectiveRefractionS());
            existing.setRightDilatedSubjectiveRefractionC(dto.getRightEye().getDilatedSubjectiveRefractionC());
            existing.setRightDilatedSubjectiveRefractionA(dto.getRightEye().getDilatedSubjectiveRefractionA());
            existing.setRightFundusExam(dto.getRightEye().getFundusExam());
            existing.setRightSlitLampExam(dto.getRightEye().getSlitLampExam());
            existing.setRightKeratometry(dto.getRightEye().getKeratometry());
            existing.setRightCorrectDegreeD(dto.getRightEye().getCorrectDegreeD());
            existing.setRightCorrectDegreeN(dto.getRightEye().getCorrectDegreeN());
        }
    }

    /**
     * 根据日期获取复诊记录
     */
    private FollowupRecord getFollowupRecordByDate(String patientId, LocalDate recordDate) {
        LambdaQueryWrapper<FollowupRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FollowupRecord::getPatientId, patientId)
               .eq(FollowupRecord::getRecordDate, recordDate)
               .last("LIMIT 1");
        return followupRecordService.getOne(wrapper);
    }

    /**
     * 转换视力检查为VO
     */
    private OpticalArchiveDetailVO.VisionExaminationVO convertToVisionExamVO(VisionExamination examination) {
        OpticalArchiveDetailVO.VisionExaminationVO vo = new OpticalArchiveDetailVO.VisionExaminationVO();
        BeanUtil.copyProperties(examination, vo);
        
        if (examination.getCreatedAt() != null) {
            vo.setCreatedAt(examination.getCreatedAt().format(DATE_FORMATTER));
        }

        // 设置视功能检查字段（如果 BeanUtil 未复制）
        vo.setWorth4Dot(examination.getWorth4Dot());
        vo.setStereopsis(examination.getStereopsis());
        vo.setDistancePhoria(examination.getDistancePhoria());
        vo.setNearPhoria(examination.getNearPhoria());
        vo.setNpc(examination.getNpc());
        vo.setOtherVisualFunction(examination.getOtherVisualFunction());

        // 转换左眼数据
        OpticalArchiveDetailVO.EyeDataVO leftEyeVO = new OpticalArchiveDetailVO.EyeDataVO();
        leftEyeVO.setUncorrectedDistant(examination.getLeftUncorrectedDistant());
        leftEyeVO.setUncorrectedDistantSign(examination.getLeftUncorrectedDistantSign());
        leftEyeVO.setUncorrectedNear(examination.getLeftUncorrectedNear());
        leftEyeVO.setUncorrectedNearSign(examination.getLeftUncorrectedNearSign());
        leftEyeVO.setCorrectedVision(examination.getLeftCorrectedVision());
        leftEyeVO.setCorrectedVisionSign(examination.getLeftCorrectedVisionSign());
        leftEyeVO.setPreviousPrescriptionS(examination.getLeftPreviousPrescriptionS());
        leftEyeVO.setPreviousPrescriptionC(examination.getLeftPreviousPrescriptionC());
        leftEyeVO.setPreviousPrescriptionA(examination.getLeftPreviousPrescriptionA());
        leftEyeVO.setPd(examination.getLeftPd());
        leftEyeVO.setEyePressure(examination.getLeftEyePressure());
        leftEyeVO.setAxialLength(examination.getLeftAxialLength());
        leftEyeVO.setAutoRefractionS(examination.getLeftAutoRefractionS());
        leftEyeVO.setAutoRefractionC(examination.getLeftAutoRefractionC());
        leftEyeVO.setAutoRefractionA(examination.getLeftAutoRefractionA());
        leftEyeVO.setSubjectiveRefractionS(examination.getLeftSubjectiveRefractionS());
        leftEyeVO.setSubjectiveRefractionC(examination.getLeftSubjectiveRefractionC());
        leftEyeVO.setSubjectiveRefractionA(examination.getLeftSubjectiveRefractionA());
        leftEyeVO.setSubjectiveRefractionVa(examination.getLeftSubjectiveRefractionVa());
        leftEyeVO.setDilatedAutoRefractionS(examination.getLeftDilatedAutoRefractionS());
        leftEyeVO.setDilatedAutoRefractionC(examination.getLeftDilatedAutoRefractionC());
        leftEyeVO.setDilatedAutoRefractionA(examination.getLeftDilatedAutoRefractionA());
        leftEyeVO.setDilatedSubjectiveRefractionS(examination.getLeftDilatedSubjectiveRefractionS());
        leftEyeVO.setDilatedSubjectiveRefractionC(examination.getLeftDilatedSubjectiveRefractionC());
        leftEyeVO.setDilatedSubjectiveRefractionA(examination.getLeftDilatedSubjectiveRefractionA());
        leftEyeVO.setDilatedSubjectiveRefractionVa(examination.getLeftDilatedSubjectiveRefractionVa());
        leftEyeVO.setSlitLampExam(examination.getLeftSlitLampExam());
        leftEyeVO.setFundusExam(examination.getLeftFundusExam());
        leftEyeVO.setPrescriptionS(examination.getLeftPrescriptionS());
        leftEyeVO.setPrescriptionC(examination.getLeftPrescriptionC());
        leftEyeVO.setPrescriptionA(examination.getLeftPrescriptionA());
        leftEyeVO.setPupilHeight(examination.getLeftPupilHeight());
        leftEyeVO.setKeratometryFlatK(examination.getLeftKeratometryFlatK());
        leftEyeVO.setKeratometrySteepK(examination.getLeftKeratometrySteepK());
        leftEyeVO.setKeratometryCornealAstigmatism(examination.getLeftKeratometryCornealAstigmatism());
        vo.setLeftEye(leftEyeVO);

        // 转换右眼数据
        OpticalArchiveDetailVO.EyeDataVO rightEyeVO = new OpticalArchiveDetailVO.EyeDataVO();
        rightEyeVO.setUncorrectedDistant(examination.getRightUncorrectedDistant());
        rightEyeVO.setUncorrectedDistantSign(examination.getRightUncorrectedDistantSign());
        rightEyeVO.setUncorrectedNear(examination.getRightUncorrectedNear());
        rightEyeVO.setUncorrectedNearSign(examination.getRightUncorrectedNearSign());
        rightEyeVO.setCorrectedVision(examination.getRightCorrectedVision());
        rightEyeVO.setCorrectedVisionSign(examination.getRightCorrectedVisionSign());
        rightEyeVO.setPreviousPrescriptionS(examination.getRightPreviousPrescriptionS());
        rightEyeVO.setPreviousPrescriptionC(examination.getRightPreviousPrescriptionC());
        rightEyeVO.setPreviousPrescriptionA(examination.getRightPreviousPrescriptionA());
        rightEyeVO.setPd(examination.getRightPd());
        rightEyeVO.setEyePressure(examination.getRightEyePressure());
        rightEyeVO.setAxialLength(examination.getRightAxialLength());
        rightEyeVO.setAutoRefractionS(examination.getRightAutoRefractionS());
        rightEyeVO.setAutoRefractionC(examination.getRightAutoRefractionC());
        rightEyeVO.setAutoRefractionA(examination.getRightAutoRefractionA());
        rightEyeVO.setSubjectiveRefractionS(examination.getRightSubjectiveRefractionS());
        rightEyeVO.setSubjectiveRefractionC(examination.getRightSubjectiveRefractionC());
        rightEyeVO.setSubjectiveRefractionA(examination.getRightSubjectiveRefractionA());
        rightEyeVO.setSubjectiveRefractionVa(examination.getRightSubjectiveRefractionVa());
        rightEyeVO.setDilatedAutoRefractionS(examination.getRightDilatedAutoRefractionS());
        rightEyeVO.setDilatedAutoRefractionC(examination.getRightDilatedAutoRefractionC());
        rightEyeVO.setDilatedAutoRefractionA(examination.getRightDilatedAutoRefractionA());
        rightEyeVO.setDilatedSubjectiveRefractionS(examination.getRightDilatedSubjectiveRefractionS());
        rightEyeVO.setDilatedSubjectiveRefractionC(examination.getRightDilatedSubjectiveRefractionC());
        rightEyeVO.setDilatedSubjectiveRefractionA(examination.getRightDilatedSubjectiveRefractionA());
        rightEyeVO.setDilatedSubjectiveRefractionVa(examination.getRightDilatedSubjectiveRefractionVa());
        rightEyeVO.setSlitLampExam(examination.getRightSlitLampExam());
        rightEyeVO.setFundusExam(examination.getRightFundusExam());
        rightEyeVO.setPrescriptionS(examination.getRightPrescriptionS());
        rightEyeVO.setPrescriptionC(examination.getRightPrescriptionC());
        rightEyeVO.setPrescriptionA(examination.getRightPrescriptionA());
        rightEyeVO.setPupilHeight(examination.getRightPupilHeight());
        rightEyeVO.setKeratometryFlatK(examination.getRightKeratometryFlatK());
        rightEyeVO.setKeratometrySteepK(examination.getRightKeratometrySteepK());
        rightEyeVO.setKeratometryCornealAstigmatism(examination.getRightKeratometryCornealAstigmatism());
        vo.setRightEye(rightEyeVO);

        return vo;
    }

    /**
     * 转换视功能检查为VO
     */
    private OpticalArchiveDetailVO.VisualFunctionTestVO convertToVisualFuncVO(VisualFunctionTest visualFunctionTest) {
        OpticalArchiveDetailVO.VisualFunctionTestVO vo = new OpticalArchiveDetailVO.VisualFunctionTestVO();
        BeanUtil.copyProperties(visualFunctionTest, vo);
        
        if (visualFunctionTest.getCreatedAt() != null) {
            vo.setCreatedAt(visualFunctionTest.getCreatedAt().format(DATE_FORMATTER));
        }
        
        return vo;
    }

    /**
     * 转换复诊记录为VO
     */
    private OpticalArchiveDetailVO.FollowupRecordVO convertToFollowupVO(FollowupRecord followupRecord) {
        OpticalArchiveDetailVO.FollowupRecordVO vo = new OpticalArchiveDetailVO.FollowupRecordVO();
        BeanUtil.copyProperties(followupRecord, vo);
        vo.setDoctorSignature(followupRecord.getDiagnosingDoctor());
        if (followupRecord.getCreatedAt() != null) {
            vo.setCreatedAt(followupRecord.getCreatedAt().format(DATE_FORMATTER));
        }

        // 转换眼部数据 - 左眼
        OpticalArchiveDetailVO.FollowupEyeDataVO leftEyeVO = new OpticalArchiveDetailVO.FollowupEyeDataVO();
        leftEyeVO.setUncorrectedDistant(followupRecord.getLeftUncorrectedDistant());
        leftEyeVO.setUncorrectedDistantSign(followupRecord.getLeftUncorrectedDistantSign());
        leftEyeVO.setUncorrectedNear(followupRecord.getLeftUncorrectedNear());
        leftEyeVO.setUncorrectedNearSign(followupRecord.getLeftUncorrectedNearSign());
        leftEyeVO.setCorrectedVision(followupRecord.getLeftCorrectedVision());
        leftEyeVO.setCorrectedVisionSign(followupRecord.getLeftCorrectedVisionSign());
        leftEyeVO.setPreviousPrescriptionS(followupRecord.getLeftPreviousPrescriptionS());
        leftEyeVO.setPreviousPrescriptionC(followupRecord.getLeftPreviousPrescriptionC());
        leftEyeVO.setPreviousPrescriptionA(followupRecord.getLeftPreviousPrescriptionA());
        leftEyeVO.setEyePressure(followupRecord.getLeftEyePressure());
        leftEyeVO.setAxialLength(followupRecord.getLeftAxialLength());
        leftEyeVO.setAutoRefractionS(followupRecord.getLeftAutoRefractionS());
        leftEyeVO.setAutoRefractionC(followupRecord.getLeftAutoRefractionC());
        leftEyeVO.setAutoRefractionA(followupRecord.getLeftAutoRefractionA());
        leftEyeVO.setSubjectiveRefractionS(followupRecord.getLeftSubjectiveRefractionS());
        leftEyeVO.setSubjectiveRefractionC(followupRecord.getLeftSubjectiveRefractionC());
        leftEyeVO.setSubjectiveRefractionA(followupRecord.getLeftSubjectiveRefractionA());
        leftEyeVO.setDilatedAutoRefractionS(followupRecord.getLeftDilatedAutoRefractionS());
        leftEyeVO.setDilatedAutoRefractionC(followupRecord.getLeftDilatedAutoRefractionC());
        leftEyeVO.setDilatedAutoRefractionA(followupRecord.getLeftDilatedAutoRefractionA());
        leftEyeVO.setDilatedSubjectiveRefractionS(followupRecord.getLeftDilatedSubjectiveRefractionS());
        leftEyeVO.setDilatedSubjectiveRefractionC(followupRecord.getLeftDilatedSubjectiveRefractionC());
        leftEyeVO.setDilatedSubjectiveRefractionA(followupRecord.getLeftDilatedSubjectiveRefractionA());
        leftEyeVO.setFundusExam(followupRecord.getLeftFundusExam());
        leftEyeVO.setSlitLampExam(followupRecord.getLeftSlitLampExam());
        leftEyeVO.setKeratometry(followupRecord.getLeftKeratometry());
        leftEyeVO.setCorrectDegreeD(followupRecord.getLeftCorrectDegreeD());
        leftEyeVO.setCorrectDegreeN(followupRecord.getLeftCorrectDegreeN());
        vo.setLeftEye(leftEyeVO);

        // 转换眼部数据 - 右眼
        OpticalArchiveDetailVO.FollowupEyeDataVO rightEyeVO = new OpticalArchiveDetailVO.FollowupEyeDataVO();
        rightEyeVO.setUncorrectedDistant(followupRecord.getRightUncorrectedDistant());
        rightEyeVO.setUncorrectedDistantSign(followupRecord.getRightUncorrectedDistantSign());
        rightEyeVO.setUncorrectedNear(followupRecord.getRightUncorrectedNear());
        rightEyeVO.setUncorrectedNearSign(followupRecord.getRightUncorrectedNearSign());
        rightEyeVO.setCorrectedVision(followupRecord.getRightCorrectedVision());
        rightEyeVO.setCorrectedVisionSign(followupRecord.getRightCorrectedVisionSign());
        rightEyeVO.setPreviousPrescriptionS(followupRecord.getRightPreviousPrescriptionS());
        rightEyeVO.setPreviousPrescriptionC(followupRecord.getRightPreviousPrescriptionC());
        rightEyeVO.setPreviousPrescriptionA(followupRecord.getRightPreviousPrescriptionA());
        rightEyeVO.setEyePressure(followupRecord.getRightEyePressure());
        rightEyeVO.setAxialLength(followupRecord.getRightAxialLength());
        rightEyeVO.setAutoRefractionS(followupRecord.getRightAutoRefractionS());
        rightEyeVO.setAutoRefractionC(followupRecord.getRightAutoRefractionC());
        rightEyeVO.setAutoRefractionA(followupRecord.getRightAutoRefractionA());
        rightEyeVO.setSubjectiveRefractionS(followupRecord.getRightSubjectiveRefractionS());
        rightEyeVO.setSubjectiveRefractionC(followupRecord.getRightSubjectiveRefractionC());
        rightEyeVO.setSubjectiveRefractionA(followupRecord.getRightSubjectiveRefractionA());
        rightEyeVO.setDilatedAutoRefractionS(followupRecord.getRightDilatedAutoRefractionS());
        rightEyeVO.setDilatedAutoRefractionC(followupRecord.getRightDilatedAutoRefractionC());
        rightEyeVO.setDilatedAutoRefractionA(followupRecord.getRightDilatedAutoRefractionA());
        rightEyeVO.setDilatedSubjectiveRefractionS(followupRecord.getRightDilatedSubjectiveRefractionS());
        rightEyeVO.setDilatedSubjectiveRefractionC(followupRecord.getRightDilatedSubjectiveRefractionC());
        rightEyeVO.setDilatedSubjectiveRefractionA(followupRecord.getRightDilatedSubjectiveRefractionA());
        rightEyeVO.setFundusExam(followupRecord.getRightFundusExam());
        rightEyeVO.setSlitLampExam(followupRecord.getRightSlitLampExam());
        rightEyeVO.setKeratometry(followupRecord.getRightKeratometry());
        rightEyeVO.setCorrectDegreeD(followupRecord.getRightCorrectDegreeD());
        rightEyeVO.setCorrectDegreeN(followupRecord.getRightCorrectDegreeN());
        vo.setRightEye(rightEyeVO);

        return vo;
    }

    /**
     * 填充患者基本信息
     */
  private void fillPatientBasicInfo(OpticalArchiveDetailVO detailVO, String patientId) {
        try {
            // 查询患者信息
            Patient patient = patientService.getById(patientId);
            if (patient == null) {
                return;
            }

            // 设置基本信息
            detailVO.setPatientName(patient.getName());
            detailVO.setGender(patient.getGender());
            detailVO.setBirthDate(patient.getBirthDate());
            detailVO.setClassName(patient.getClassName());

            // 计算年龄
            if (patient.getBirthDate() != null) {
                detailVO.setAge(calculateAge(patient.getBirthDate()));
            }

            // 查询学校名称
            if (patient.getSchoolId() != null) {
                Institution school = institutionService.getById(patient.getSchoolId());
                if (school != null) {
                    detailVO.setSchoolName(school.getName());
                }
            }

            // 查询家长电话
            if (patient.getParentId() != null) {
                Parent parent = parentService.getById(patient.getParentId());
                if (parent != null) {
                    detailVO.setParentPhone(parent.getPhone());
                }
            }
        } catch (Exception e) {
            log.warn("填充患者基本信息失败：{}", e.getMessage());
        }
    }


    /**
     * 填充档案主表信息
     */
    private void fillArchiveInfo(OpticalArchiveDetailVO detailVO, VisionArchive archive) {
        try {
            // 复制档案主表的基本字段
            detailVO.setId(archive.getId());
            detailVO.setArchiveNumber(archive.getArchiveNumber());
            detailVO.setLastCheckupDate(archive.getLastCheckupDate());
            detailVO.setNextFollowupDate(archive.getNextFollowupDate());
            detailVO.setFatherMyopia(archive.getFatherMyopia());
            detailVO.setFatherRefraction(archive.getFatherRefraction());
            detailVO.setMotherMyopia(archive.getMotherMyopia());
            detailVO.setMotherRefraction(archive.getMotherRefraction());
            detailVO.setVisitReason(archive.getVisitReason());
            detailVO.setVisitSource(archive.getVisitSource());
            detailVO.setPreviousCheckupDate(archive.getPreviousCheckupDate());
            detailVO.setGlassesWearingHabits(archive.getGlassesWearingHabits());
            detailVO.setLensType(archive.getLensType());
            detailVO.setComfortLevel(archive.getComfortLevel());
            detailVO.setOldGlassesDeformation(archive.getOldGlassesDeformation());
            detailVO.setReplacementCycle(archive.getReplacementCycle());
            detailVO.setEyeHabits(archive.getEyeHabits());
            detailVO.setDailyNearWorkHours(archive.getDailyNearWorkHours());
            detailVO.setReadingWritingHours(archive.getReadingWritingHours());
            detailVO.setBookDistance(archive.getBookDistance());
            detailVO.setScreenTimeHours(archive.getScreenTimeHours());
            detailVO.setScreenDistance(archive.getScreenDistance());
            detailVO.setScreenHeight(archive.getScreenHeight());
            detailVO.setPenHoldingStyle(archive.getPenHoldingStyle());
            detailVO.setDailyOutdoorHours(archive.getDailyOutdoorHours());
            detailVO.setSleepHours(archive.getSleepHours());
            detailVO.setFamilyHistory(archive.getFamilyHistory());
            detailVO.setMaternalIllnessDuringPregnancy(archive.getMaternalIllnessDuringPregnancy());
            detailVO.setMedicalHistory(archive.getMedicalHistory());
            detailVO.setEyeDiseaseHistory(archive.getEyeDiseaseHistory());
            detailVO.setIsPrematureBirth(archive.getIsPrematureBirth());
            detailVO.setBirthWeight(archive.getBirthWeight());
            detailVO.setEyeSurgeryHistory(archive.getEyeSurgeryHistory());
            detailVO.setRefractiveSurgeryHistory(archive.getRefractiveSurgeryHistory());
            detailVO.setAllergyHistory(archive.getAllergyHistory());
            
            if (archive.getCreatedAt() != null) {
                detailVO.setCreatedAt(archive.getCreatedAt().format(DATE_FORMATTER));
            }
            if (archive.getUpdatedAt() != null) {
                detailVO.setUpdatedAt(archive.getUpdatedAt().format(DATE_FORMATTER));
            }
            
            // 填充患者基本信息（姓名、性别、年龄等）
            fillPatientBasicInfo(detailVO, archive.getPatientId());
        } catch (Exception e) {
            log.warn("填充档案主表信息失败：{}", e.getMessage());
        }
    }

    /**
     * 计算年龄
     */
  private Integer calculateAge(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return java.time.Period.between(birthDate, java.time.LocalDate.now()).getYears();
    }

    /**
     * 同步更新患者表和眼轴变化表（视力检查数据）
     * @param patientId 患者 ID
     * @param visionExam 视力检查记录
     * @param checkupDate 检查日期
     */
    private void syncUpdatePatientAndGrowthRecord(String patientId, VisionExamination visionExam, LocalDate checkupDate) {
        try {
            // 1. 更新患者表的屈光度数据
            updatePatientRefractionFromVisionExam(patientId, visionExam);
            
            // 2. 创建或更新眼轴变化记录
            createOrUpdateGrowthRecordFromVisionExam(patientId, visionExam, checkupDate);
            
            log.info("同步更新患者表和眼轴变化表完成，患者 ID: {}", patientId);
        } catch (Exception e) {
            log.error("同步更新患者表和眼轴变化表失败：{}", e.getMessage(), e);
            // 不中断主流程，仅记录错误
        }
    }

    /**
     * 从视力检查记录更新患者表的屈光度数据
     * @param patientId 患者 ID
     * @param visionExam 视力检查记录
     */
    private void updatePatientRefractionFromVisionExam(String patientId, VisionExamination visionExam) {
        Patient patient = patientService.getById(patientId);
        if (patient == null) {
            log.warn("患者不存在，跳过更新：{}", patientId);
            return;
        }

        boolean needUpdate = false;

        // 从左眼电脑验光数据中提取球镜、柱镜、轴位
        if (visionExam.getLeftAutoRefractionS() != null || 
            visionExam.getLeftAutoRefractionC() != null || 
            visionExam.getLeftAutoRefractionA() != null) {
            
            BigDecimal leftSphere = parseRefractionValue(visionExam.getLeftAutoRefractionS());
            BigDecimal leftCylinder = parseRefractionValue(visionExam.getLeftAutoRefractionC());
            Integer leftAxis = parseAxisValue(visionExam.getLeftAutoRefractionA());
            
            if (!objectsEqual(patient.getLeftSphere(), leftSphere) ||
                !objectsEqual(patient.getLeftCylinder(), leftCylinder) ||
                !objectsEqual(patient.getLeftAxis(), leftAxis)) {
                patient.setLeftSphere(leftSphere);
                patient.setLeftCylinder(leftCylinder);
                patient.setLeftAxis(leftAxis);
                needUpdate = true;
            }
        }

        // 从右眼电脑验光数据中提取球镜、柱镜、轴位
        if (visionExam.getRightAutoRefractionS() != null || 
            visionExam.getRightAutoRefractionC() != null || 
            visionExam.getRightAutoRefractionA() != null) {
            
            BigDecimal rightSphere = parseRefractionValue(visionExam.getRightAutoRefractionS());
            BigDecimal rightCylinder = parseRefractionValue(visionExam.getRightAutoRefractionC());
            Integer rightAxis = parseAxisValue(visionExam.getRightAutoRefractionA());
            
            if (!objectsEqual(patient.getRightSphere(), rightSphere) ||
                !objectsEqual(patient.getRightCylinder(), rightCylinder) ||
                !objectsEqual(patient.getRightAxis(), rightAxis)) {
                patient.setRightSphere(rightSphere);
                patient.setRightCylinder(rightCylinder);
                patient.setRightAxis(rightAxis);
                needUpdate = true;
            }
        }

        if (needUpdate) {
            patient.setUpdatedAt(LocalDateTime.now());
            patientService.updateById(patient);
            log.info("患者屈光度数据更新成功，患者 ID: {}", patientId);
        }
    }

    /**
     * 从视力检查记录创建或更新眼轴变化记录
     * @param patientId 患者 ID
     * @param visionExam 视力检查记录
     * @param checkupDate 检查日期
     */
    private void createOrUpdateGrowthRecordFromVisionExam(String patientId, VisionExamination visionExam, LocalDate checkupDate) {
        // 如果没有眼轴数据，直接返回
        if (visionExam.getLeftAxialLength() == null && visionExam.getRightAxialLength() == null) {
            return;
        }

        // 检查是否已有当天的眼轴记录
        LambdaQueryWrapper<GrowthRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GrowthRecord::getPatientId, patientId)
                   .eq(GrowthRecord::getRecordDate, checkupDate)
                   .last("LIMIT 1");
        
        GrowthRecord existingRecord = growthRecordService.getOne(queryWrapper);
        
        if (existingRecord != null) {
            // 更新现有记录
            updateGrowthRecordFromVisionExam(existingRecord, visionExam, checkupDate);
        } else {
            // 创建新记录
            createGrowthRecordFromVisionExam(patientId, visionExam, checkupDate);
        }
    }

    /**
     * 从视力检查记录创建眼轴变化记录
     */
    private void createGrowthRecordFromVisionExam(String patientId, VisionExamination visionExam, LocalDate checkupDate) {
        GrowthRecord growthRecord = new GrowthRecord();
        growthRecord.setPatientId(patientId);
        growthRecord.setRecordDate(checkupDate);
        
        // 设置眼轴数据
        if (visionExam.getLeftAxialLength() != null) {
            growthRecord.setOsAxialLength(visionExam.getLeftAxialLength());
        }
        if (visionExam.getRightAxialLength() != null) {
            growthRecord.setOdAxialLength(visionExam.getRightAxialLength());
        }
        
        // 设置详情（可以从诊断建议中提取）
        if (visionExam.getDiagnosisSuggestions() != null) {
            growthRecord.setDetails(visionExam.getDiagnosisSuggestions());
        }
        
        growthRecordService.save(growthRecord);
        log.info("眼轴变化记录创建成功，患者 ID: {}, 记录日期：{}", patientId, checkupDate);
    }

    /**
     * 从视力检查记录更新眼轴变化记录
     */
    private void updateGrowthRecordFromVisionExam(GrowthRecord existingRecord, VisionExamination visionExam, LocalDate checkupDate) {
        boolean needUpdate = false;
        
        // 更新左眼眼轴
        if (visionExam.getLeftAxialLength() != null) {
            if (!objectsEqual(existingRecord.getOsAxialLength(), visionExam.getLeftAxialLength())) {
                existingRecord.setOsAxialLength(visionExam.getLeftAxialLength());
                needUpdate = true;
            }
        }
        
        // 更新右眼眼轴
        if (visionExam.getRightAxialLength() != null) {
            if (!objectsEqual(existingRecord.getOdAxialLength(), visionExam.getRightAxialLength())) {
                existingRecord.setOdAxialLength(visionExam.getRightAxialLength());
                needUpdate = true;
            }
        }
        
        // 更新详情
        if (visionExam.getDiagnosisSuggestions() != null) {
            if (!objectsEqual(existingRecord.getDetails(), visionExam.getDiagnosisSuggestions())) {
                existingRecord.setDetails(visionExam.getDiagnosisSuggestions());
                needUpdate = true;
            }
        }
        
        if (needUpdate) {
            existingRecord.setUpdatedAt(LocalDateTime.now());
            growthRecordService.updateById(existingRecord);
            log.info("眼轴变化记录更新成功，患者 ID: {}, 记录日期：{}", existingRecord.getPatientId(), checkupDate);
        }
    }

    /**
     * 从复诊记录同步更新患者表和眼轴变化表
     * @param patientId 患者 ID
     * @param followupRecord 复诊记录
     * @param recordDate 复诊日期
     */
    private void syncUpdatePatientAndGrowthRecordFromFollowup(String patientId, FollowupRecord followupRecord, LocalDate recordDate) {
        try {
            // 1. 更新患者表的屈光度数据
            updatePatientRefractionFromFollowupRecord(patientId, followupRecord);
            
            // 2. 创建或更新眼轴变化记录
            createOrUpdateGrowthRecordFromFollowupRecord(patientId, followupRecord, recordDate);
            
            log.info("同步更新患者表和眼轴变化表完成（复诊记录），患者 ID: {}", patientId);
        } catch (Exception e) {
            log.error("同步更新患者表和眼轴变化表失败（复诊记录）：{}", e.getMessage(), e);
            // 不中断主流程，仅记录错误
        }
    }

    /**
     * 从复诊记录更新患者表的屈光度数据
     * @param patientId 患者 ID
     * @param followupRecord 复诊记录
     */
    private void updatePatientRefractionFromFollowupRecord(String patientId, FollowupRecord followupRecord) {
        Patient patient = patientService.getById(patientId);
        if (patient == null) {
            log.warn("患者不存在，跳过更新：{}", patientId);
            return;
        }

        boolean needUpdate = false;

        // 从左眼电脑验光数据中提取球镜、柱镜、轴位
        if (followupRecord.getLeftAutoRefractionS() != null || 
            followupRecord.getLeftAutoRefractionC() != null || 
            followupRecord.getLeftAutoRefractionA() != null) {
            
            BigDecimal leftSphere = parseRefractionValue(followupRecord.getLeftAutoRefractionS());
            BigDecimal leftCylinder = parseRefractionValue(followupRecord.getLeftAutoRefractionC());
            Integer leftAxis = parseAxisValue(followupRecord.getLeftAutoRefractionA());
            
            if (!objectsEqual(patient.getLeftSphere(), leftSphere) ||
                !objectsEqual(patient.getLeftCylinder(), leftCylinder) ||
                !objectsEqual(patient.getLeftAxis(), leftAxis)) {
                patient.setLeftSphere(leftSphere);
                patient.setLeftCylinder(leftCylinder);
                patient.setLeftAxis(leftAxis);
                needUpdate = true;
            }
        }

        // 从右眼电脑验光数据中提取球镜、柱镜、轴位
        if (followupRecord.getRightAutoRefractionS() != null || 
            followupRecord.getRightAutoRefractionC() != null || 
            followupRecord.getRightAutoRefractionA() != null) {
            
            BigDecimal rightSphere = parseRefractionValue(followupRecord.getRightAutoRefractionS());
            BigDecimal rightCylinder = parseRefractionValue(followupRecord.getRightAutoRefractionC());
            Integer rightAxis = parseAxisValue(followupRecord.getRightAutoRefractionA());
            
            if (!objectsEqual(patient.getRightSphere(), rightSphere) ||
                !objectsEqual(patient.getRightCylinder(), rightCylinder) ||
                !objectsEqual(patient.getRightAxis(), rightAxis)) {
                patient.setRightSphere(rightSphere);
                patient.setRightCylinder(rightCylinder);
                patient.setRightAxis(rightAxis);
                needUpdate = true;
            }
        }

        if (needUpdate) {
            patient.setUpdatedAt(LocalDateTime.now());
            patientService.updateById(patient);
            log.info("患者屈光度数据更新成功（复诊记录），患者 ID: {}", patientId);
        }
    }

    /**
     * 从复诊记录创建或更新眼轴变化记录
     * @param patientId 患者 ID
     * @param followupRecord 复诊记录
     * @param recordDate 复诊日期
     */
    private void createOrUpdateGrowthRecordFromFollowupRecord(String patientId, FollowupRecord followupRecord, LocalDate recordDate) {
        // 如果没有眼轴数据，直接返回
        if (followupRecord.getLeftAxialLength() == null && followupRecord.getRightAxialLength() == null) {
            return;
        }

        // 检查是否已有当天的眼轴记录
        LambdaQueryWrapper<GrowthRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(GrowthRecord::getPatientId, patientId)
                   .eq(GrowthRecord::getRecordDate, recordDate)
                   .last("LIMIT 1");
        
        GrowthRecord existingRecord = growthRecordService.getOne(queryWrapper);
        
        if (existingRecord != null) {
            // 更新现有记录
            updateGrowthRecordFromFollowupRecord(existingRecord, followupRecord, recordDate);
        } else {
            // 创建新记录
            createGrowthRecordFromFollowupRecord(patientId, followupRecord, recordDate);
        }
    }

    /**
     * 从复诊记录创建眼轴变化记录
     */
    private void createGrowthRecordFromFollowupRecord(String patientId, FollowupRecord followupRecord, LocalDate recordDate) {
        GrowthRecord growthRecord = new GrowthRecord();
        growthRecord.setPatientId(patientId);
        growthRecord.setRecordDate(recordDate);
        
        // 设置眼轴数据
        if (followupRecord.getLeftAxialLength() != null) {
            growthRecord.setOsAxialLength(followupRecord.getLeftAxialLength());
        }
        if (followupRecord.getRightAxialLength() != null) {
            growthRecord.setOdAxialLength(followupRecord.getRightAxialLength());
        }
        
        // 设置详情（可以从诊断建议中提取）
        if (followupRecord.getDiagnosisSuggestions() != null) {
            growthRecord.setDetails(followupRecord.getDiagnosisSuggestions());
        }
        
        growthRecordService.save(growthRecord);
        log.info("眼轴变化记录创建成功（复诊记录），患者 ID: {}, 记录日期：{}", patientId, recordDate);
    }

    /**
     * 从复诊记录更新眼轴变化记录
     */
    private void updateGrowthRecordFromFollowupRecord(GrowthRecord existingRecord, FollowupRecord followupRecord, LocalDate recordDate) {
        boolean needUpdate = false;
        
        // 更新左眼眼轴
        if (followupRecord.getLeftAxialLength() != null) {
            if (!objectsEqual(existingRecord.getOsAxialLength(), followupRecord.getLeftAxialLength())) {
                existingRecord.setOsAxialLength(followupRecord.getLeftAxialLength());
                needUpdate = true;
            }
        }
        
        // 更新右眼眼轴
        if (followupRecord.getRightAxialLength() != null) {
            if (!objectsEqual(existingRecord.getOdAxialLength(), followupRecord.getRightAxialLength())) {
                existingRecord.setOdAxialLength(followupRecord.getRightAxialLength());
                needUpdate = true;
            }
        }
        
        // 更新详情
        if (followupRecord.getDiagnosisSuggestions() != null) {
            if (!objectsEqual(existingRecord.getDetails(), followupRecord.getDiagnosisSuggestions())) {
                existingRecord.setDetails(followupRecord.getDiagnosisSuggestions());
                needUpdate = true;
            }
        }
        
        if (needUpdate) {
            existingRecord.setUpdatedAt(LocalDateTime.now());
            growthRecordService.updateById(existingRecord);
            log.info("眼轴变化记录更新成功（复诊记录），患者 ID: {}, 记录日期：{}", existingRecord.getPatientId(), recordDate);
        }
    }

    /**
     * 解析屈光度值（处理带符号的字符串）
     * @param value 屈光度值字符串
     * @return BigDecimal 值
     */
    private BigDecimal parseRefractionValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            log.warn("屈光度值解析失败：{}", value);
            return null;
        }
    }

    /**
     * 解析轴位值
     * @param value 轴位字符串
     * @return Integer 值
     */
    private Integer parseAxisValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("轴位值解析失败：{}", value);
            return null;
        }
    }

    /**
     * 比较两个对象是否相等（处理 null 情况）
     */
    private boolean objectsEqual(Object obj1, Object obj2) {
        if (obj1 == null && obj2 == null) {
            return true;
        }
        if (obj1 == null || obj2 == null) {
            return false;
        }
        return obj1.equals(obj2);
    }
}