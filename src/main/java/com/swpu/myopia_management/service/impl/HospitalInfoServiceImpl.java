package com.swpu.myopia_management.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swpu.myopia_management.constant.SourceTypeEnum;
import com.swpu.myopia_management.constant.TimeSlotEnum;
import com.swpu.myopia_management.exception.BusinessException;
import com.swpu.myopia_management.mapper.AppointmentScheduleMapper;
import com.swpu.myopia_management.mapper.InstitutionMapper;
import com.swpu.myopia_management.mapper.PatientMapper;
import com.swpu.myopia_management.mapper.TreatmentPlanMapper;
import com.swpu.myopia_management.mapper.VisionArchiveMapper;
import com.swpu.myopia_management.model.dto.UpdateHospitalInfoDTO;
import com.swpu.myopia_management.model.entity.AppointmentSchedule;
import com.swpu.myopia_management.model.entity.Institution;
import com.swpu.myopia_management.model.entity.Patient;
import com.swpu.myopia_management.model.entity.TreatmentPlan;
import com.swpu.myopia_management.model.entity.VisionArchive;
import com.swpu.myopia_management.model.vo.*;
import com.swpu.myopia_management.redis.RedisService;
import com.swpu.myopia_management.redis.key.HospitalRecordPrefix;
import com.swpu.myopia_management.redis.key.InstitutionInfoPrefix;
import com.swpu.myopia_management.redis.key.InstitutionPagePrefix;
import com.swpu.myopia_management.redis.key.InstitutionPrefix;
import com.swpu.myopia_management.service.HospitalInfoService;
import com.swpu.myopia_management.util.ObjectConvertUtil;
import com.swpu.myopia_management.util.SessionUtil;
import com.swpu.myopia_management.util.TimeUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * HospitalInfoServiceImpl
 * 医院信息维护和数据统计
 *
 * @author russell
 * @date 2026/2/10
 */
@Service
@Slf4j
public class HospitalInfoServiceImpl extends ServiceImpl<InstitutionMapper, Institution> implements HospitalInfoService {
    @Resource
    private RedisService redisService;

    @Resource
    private FileStorageService fileStorageService;

    @Resource
    private AppointmentScheduleMapper appointmentScheduleMapper;

    @Resource
    private TreatmentPlanMapper treatmentPlanMapper;

    @Resource
    private VisionArchiveMapper visionArchiveMapper;

    @Resource
    private PatientMapper patientMapper;

    @Value("${dromara.x-file-storage.default-platform}")
    private String platform;

    private final static DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 根据医院ID和时间区间获取每日预约量
     *
     * @param hospitalId 医院ID
     * @param startDate  开始时间
     * @param endDate    结束时间
     * @return 每日预约量
     */
    @Override
    public List<AppointmentTrendVO> getAppointmentTrendByPeriod(String hospitalId, LocalDate startDate, LocalDate endDate) {
        LocalDate temp = startDate;
        List<AppointmentTrendVO> list = new ArrayList<>(Period.between(startDate, endDate).getDays());
        Long count;
        while (temp.isBefore(endDate.plusDays(1))) {
            if (temp.equals(LocalDate.now())) {
                count = redisService.get(HospitalRecordPrefix.appointmentScheduleCountToday, hospitalId, Long.class);
            } else {
                count = redisService.get(HospitalRecordPrefix.appointmentScheduleList, hospitalId + ":"+ temp, Long.class);
            }
            if (count == null) {
                count = appointmentScheduleMapper.selectCount(new LambdaQueryWrapper<AppointmentSchedule>()
                        .eq(AppointmentSchedule::getInstitutionId, hospitalId)
                        .between(AppointmentSchedule::getCreatedAt, LocalDateTime.of(temp, LocalTime.MIN).format(FORMATTER), LocalDateTime.of(temp, LocalTime.MAX).format(FORMATTER)));
                redisService.set(HospitalRecordPrefix.appointmentScheduleList, hospitalId + ":" + temp, count);
            }
            list.add(new AppointmentTrendVO(LocalDate.parse(temp.toString()), count));
            temp = temp.plusDays(1);
        }
        return list;
    }

    /**
     * 根据医院ID获取今日就诊人数
     *
     * @param hospitalId 医院ID
     * @return 今日就诊人数
     */
    @Override
    public Long getTodayVisitCount(String hospitalId) {
        return visionArchiveMapper.selectCount(new LambdaQueryWrapper<VisionArchive>()
                .between(VisionArchive::getCreatedAt, LocalDateTime.of(LocalDate.now(), LocalTime.MIN).format(FORMATTER), LocalDateTime.of(LocalDate.now(), LocalTime.MAX).format(FORMATTER)));
    }

    /**
     * 更新医院信息
     *
     * @param updateHospitalInfoDTO 更新医院信息DTO
     */
    @Override
    public HospitalInfoVO updateInfo(UpdateHospitalInfoDTO updateHospitalInfoDTO) {
        String id = updateHospitalInfoDTO.getId();
        Institution institution = this.getOne(new LambdaQueryWrapper<Institution>()
                .eq(Institution::getId, id)
                .eq(Institution::getStatus, "正常"));
        if (institution == null) {
            throw new BusinessException("医院不存在或停止合作");
        }
        BeanUtil.copyProperties(updateHospitalInfoDTO, institution);
        this.updateById(institution);
        // 清理所有机构相关缓存
        redisService.delete(InstitutionInfoPrefix.getHospitalById, id);
        redisService.delete(InstitutionPrefix.INSTITUTION_DETAIL, id);
        redisService.deleteByPattern(InstitutionPagePrefix.INSTITUTION_PAGE);
        redisService.deleteByPattern(InstitutionPrefix.INSTITUTION_ALL);
        HospitalInfoVO hospitalInfoVO = new HospitalInfoVO();
        BeanUtil.copyProperties(institution, hospitalInfoVO);
        return hospitalInfoVO;
    }

    /**
     * 上传logo
     *
     * @param file logo图片
     * @return logo地址
     */
    @Override
    public FileInfo uploadLogo(MultipartFile file) {
        return fileStorageService.of(file)
                .setPlatform(platform)
                .setPath("logo/")
                .upload();
    }


    /**
     * 根据医院ID获取今日预约量
     */
    @Override
    public Long getTodayAppointmentCount(String hospitalId) {
        Long cache = redisService.get(HospitalRecordPrefix.appointmentScheduleCountToday, hospitalId, Long.class);
        if (cache != null) {
            return cache;
        }
        Long count = appointmentScheduleMapper.selectCount(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getInstitutionId, hospitalId)
                .eq(AppointmentSchedule::getCreatedAt, LocalDate.now()));
        redisService.set(HospitalRecordPrefix.appointmentScheduleCountToday, hospitalId, count);
        return count;
    }

    /**
     * 根据医院ID和日期获取预约量
     * @param hospitalId 医院ID
     * @param date 日期
     * @return 预约量
     */
    @Override
    public Long getAppointmentCountByDate(String hospitalId, LocalDate date) {
        if (date.equals(LocalDate.now())) {
            return getTodayAppointmentCount(hospitalId);
        }
        Long count = redisService.get(HospitalRecordPrefix.appointmentScheduleList, hospitalId + ":" + date, Long.class);
        if (count == null) {
            count = appointmentScheduleMapper.selectCount(new LambdaQueryWrapper<AppointmentSchedule>()
                    .eq(AppointmentSchedule::getInstitutionId, hospitalId)
                    .between(AppointmentSchedule::getCreatedAt, LocalDateTime.of(date, LocalTime.MIN).format(FORMATTER), LocalDateTime.of(date, LocalTime.MAX).format(FORMATTER)));
            redisService.set(HospitalRecordPrefix.appointmentScheduleList, hospitalId + ":" + date, count);
        }
        return count;
    }

    /**
     * 根据医院ID获取月干预量
     */
    @Override
    public Long getMonthlyInterventionCountMonthly(String hospitalId) {
        Long cache = redisService.get(HospitalRecordPrefix.interventionCountMonthly, hospitalId, Long.class);
        if (cache != null) {
            return cache;
        }
        Long count = treatmentPlanMapper.countIntervention(hospitalId, TimeUtil.getFirstDayOfMonth(LocalDate.now()), LocalDate.now());
        redisService.set(HospitalRecordPrefix.interventionCountMonthly, hospitalId, count);
        return count;
    }

    /**
     * 根据医院ID和日期获取月干预方案数
     */
    @Override
    public Long getMonthlyInterventionCountDaily(String hospitalId, LocalDate date) {
        return treatmentPlanMapper.countIntervention(hospitalId, date, date);
    }

    /**
     * 根据医院ID获取医院信息
     *
     * @param hospitalId 医院ID
     * @return 医院信息
     */
    @Override
    public HospitalInfoVO getInfo(String hospitalId) {
        HospitalInfoVO hospitalInfoVO = redisService.get(InstitutionInfoPrefix.getHospitalById, hospitalId, HospitalInfoVO.class);
        if (hospitalInfoVO != null) {
            return hospitalInfoVO;
        }
        HospitalInfoVO vo = new HospitalInfoVO();
        Institution institution = this.getOne(new LambdaQueryWrapper<Institution>()
                .eq(Institution::getId, hospitalId)
                .eq(Institution::getStatus, "正常"));
        if (institution == null) {
            throw new BusinessException("医院不存在或停止合作");
        }
        BeanUtil.copyProperties(institution, vo);
        redisService.set(InstitutionInfoPrefix.getHospitalById, hospitalId, vo);
        return vo;
    }

    /**
     * 根据医院ID获取月干预详情
     * @param hospitalId 医院ID
     * @return 月干预详情
     */
    @Override
    public List<InterventionVO> getMonthlyInterventionDetail(String hospitalId) {
        List<InterventionVO> list = redisService.getList(HospitalRecordPrefix.interventionDetailMonthly, hospitalId, InterventionVO.class);
        if (list != null) {
            return list;
        }
        List<TreatmentPlan> treatmentPlans = treatmentPlanMapper.selectList(new LambdaQueryWrapper<TreatmentPlan>()
                .eq(TreatmentPlan::getInstitutionId, hospitalId)
                .between(TreatmentPlan::getPlanDate, LocalDate.now().withDayOfMonth(1), LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()))
                .orderByDesc(TreatmentPlan::getCreatedAt));
        list =  treatmentPlans.stream().map((treatmentPlan) -> ObjectConvertUtil.treatmentPlanToVO(treatmentPlan, this.getInfo(treatmentPlan.getInstitutionId()).getName())).collect(Collectors.toList());
        HospitalRecordPrefix prefix = HospitalRecordPrefix.interventionDetailMonthly;
        prefix.setExpireSeconds(TimeUtil.timeToEndMonth(LocalDate.now()));
        redisService.setList(prefix, hospitalId, list);
        return list;
    }

    /**
     * 根据医院ID获取今日预约详情
     * @param hospitalId 医院ID
     * @return 今日预约详情
     */
    @Override
    public List<AppointmentVO> getTodayAppointmentDetail(String hospitalId) {
        List<AppointmentVO> list = redisService.getList(HospitalRecordPrefix.appointmentScheduleDetailToday, hospitalId, AppointmentVO.class);
        if (list != null) {
            return list;
        }
        List<AppointmentSchedule> appointmentSchedules = appointmentScheduleMapper.selectList(new LambdaQueryWrapper<AppointmentSchedule>()
                .eq(AppointmentSchedule::getInstitutionId, hospitalId)
                .between(AppointmentSchedule::getCreatedAt, LocalDate.now().atStartOfDay(), LocalDate.now().atTime(LocalTime.MAX))
                .orderByDesc(AppointmentSchedule::getCreatedAt));

        // 批量获取患者名称，避免N+1查询
        List<String> patientIds = appointmentSchedules.stream()
                .map(AppointmentSchedule::getPatientId)
                .distinct()
                .collect(Collectors.toList());
        Map<String, String> patientNameMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(patientIds)) {
            List<Patient> patients = patientMapper.selectBatchIds(patientIds);
            patientNameMap = patients.stream()
                    .collect(Collectors.toMap(Patient::getId, Patient::getName, (v1, v2) -> v1));
        }

        Map<String, String> finalPatientNameMap = patientNameMap;
        list = appointmentSchedules.stream().map((a) -> {
            AppointmentVO vo = new AppointmentVO();
            BeanUtil.copyProperties(a, vo);
            vo.setTimeSlotDesc(TimeSlotEnum.fromCode(a.getTimeSlot()).getDescription());
            vo.setAppointmentTypeDesc(SourceTypeEnum.fromCode(a.getAppointmentType()).getDescription());
            vo.setInstitutionName(this.getInfo(a.getInstitutionId()).getName());
            // 设置患者名称
            vo.setPatientName(finalPatientNameMap.get(a.getPatientId()));
            return vo;
        }).collect(Collectors.toList());
        HospitalRecordPrefix pre = HospitalRecordPrefix.appointmentScheduleDetailToday;
        pre.setExpireSeconds(TimeUtil.timeToMidnight());
        redisService.setList(pre, hospitalId, list);
        return list;
    }

    /**
     * 获取优惠券使用统计（今日）
     */
    @Override
    public VoucherUsageCountVO getVoucherUsageCount() {
        return getVoucherUsageCountByType(VoucherUsageType.TODAY);
    }

    /**
     * 获取优惠券使用统计（本月）
     */
    @Override
    public VoucherUsageCountVO getVoucherUsageCountMonthly() {
        return getVoucherUsageCountByType(VoucherUsageType.MONTHLY);
    }

    /**
     * 获取优惠券使用统计（总计）
     */
    @Override
    public VoucherUsageCountVO getVoucherUsageCountTotal() {
        return getVoucherUsageCountByType(VoucherUsageType.TOTAL);
    }

    /**
     * 统计类型枚举
     */
    private enum VoucherUsageType {
        TODAY,      // 今日
        MONTHLY,    // 本月
        TOTAL       // 总计
    }

    /**
     * 统一的核心统计方法
     * @param type 统计类型
     * @return 优惠券使用统计
     */
    private VoucherUsageCountVO getVoucherUsageCountByType(VoucherUsageType type) {
        DoctorUserVO doctor = (DoctorUserVO) SessionUtil.getUserDetail();
        if (doctor == null) {
            throw new BusinessException("请先获取用户当前登录信息");
        }
        String hospitalId = doctor.getInstitutionId();
        log.info("查询优惠券使用统计，机构ID：{}，类型：{}", hospitalId, type);

        // 根据类型确定缓存键、时间范围、缓存过期时间
        HospitalRecordPrefix prefix;
        LocalDate startDate = null;
        LocalDate endDate = null;

        switch (type) {
            case TODAY -> {
                prefix = HospitalRecordPrefix.voucherUsageToday;
                startDate = LocalDate.now();
                endDate = LocalDate.now();
            }
            case MONTHLY -> {
                prefix = HospitalRecordPrefix.voucherUsageMonthly;
                startDate = TimeUtil.getFirstDayOfMonth(LocalDate.now());
                endDate = LocalDate.now();
            }
            case TOTAL -> // startDate 和 endDate 为 null，表示不限制时间范围
                    prefix = HospitalRecordPrefix.voucherUsageTotal;
            default -> throw new BusinessException("不支持的统计类型");
        }
        return null;

//        // 尝试从缓存获取
//        VoucherUsageCountVO result = redisService.get(prefix, hospitalId, VoucherUsageCountVO.class);
//        if (result != null) {
//            return result;
//        }
//
//        // 查询数据库
//        result = appointmentScheduleMapper.getVoucherUsageCountByDateRange(hospitalId, startDate, endDate);
//
//        // 设置缓存过期时间并写入缓存
//        if (result == null) {
//            result = new VoucherUsageCountVO(0, 0);
//        }
//        setCacheExpire(prefix, type);
//        redisService.set(prefix, hospitalId, result);
//
//        return result;
    }

    /**
     * 根据统计类型设置缓存过期时间
     */
    private void setCacheExpire(HospitalRecordPrefix prefix, VoucherUsageType type) {
        switch (type) {
            case TODAY -> prefix.setExpireSeconds(TimeUtil.timeToMidnight());
            case MONTHLY -> prefix.setExpireSeconds(TimeUtil.timeToEndMonth(LocalDate.now()));
            case TOTAL -> {
                // 总计缓存永不过期，无需设置
            }
        }
    }
}
